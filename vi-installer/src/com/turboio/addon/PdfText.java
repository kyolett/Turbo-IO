package com.turboio.addon;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.Inflater;

/** PDF -> plain text, pure JDK (java.util.zip only), best-effort and bounded.
 *
 * Handles the common case: text-based PDFs whose content streams are raw or
 * FlateDecode-compressed, with text shown via Tj / TJ / ' / " and standard
 * single-byte encodings (WinAnsi/Latin-1). Positioning operators (Td, TD, T*,
 * Tm) become line/paragraph breaks heuristically. It does NOT OCR scanned pages
 * and will produce poor text for subset CID fonts with custom CMaps; those cases
 * yield little text and the caller falls back to "no readable text". No network,
 * no object execution, no external library. */
final class PdfText {
    private PdfText(){}

    static final int MAX_PDF    = 16 * 1024 * 1024;
    static final int MAX_STREAM = 8  * 1024 * 1024;
    static final int MAX_TEXT   = 4  * 1024 * 1024;

    static byte[] extract(byte[] pdf) throws IOException {
        if (pdf == null || pdf.length < 5 || pdf.length > MAX_PDF
            || pdf[0]!='%'||pdf[1]!='P'||pdf[2]!='D'||pdf[3]!='F') throw new IOException("not a PDF");
        StringBuilder out = new StringBuilder();
        int i = 0, n = pdf.length;
        /* Walk every "stream ... endstream". Decode Flate when the preceding dict
         * says FlateDecode; otherwise treat as raw. Pull text from each. */
        while (i < n && out.length() < MAX_TEXT) {
            int s = indexOf(pdf, "stream", i);
            if (s < 0) break;
            int dictStart = Math.max(0, lastIndexOf(pdf, "<<", s));
            String dict = new String(pdf, dictStart, s - dictStart, StandardCharsets.ISO_8859_1);
            int data = s + 6;
            if (data < n && pdf[data]=='\r') data++;
            if (data < n && pdf[data]=='\n') data++;
            int end = indexOf(pdf, "endstream", data);
            if (end < 0) break;
            int len = end - data;
            if (len > 0 && len <= MAX_STREAM) {
                byte[] raw = Arrays.copyOfRange(pdf, data, data + len);
                byte[] content = dict.contains("FlateDecode") ? inflate(raw) : raw;
                if (content != null) extractContent(content, out);
            }
            i = end + 9;
        }
        String text = collapse(out.toString());
        if (text.isEmpty()) throw new IOException("no extractable text (scanned or CID-font PDF?)");
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] inflate(byte[] in) {
        try {
            Inflater inf = new Inflater();
            inf.setInput(in);
            ByteArrayOutputStream o = new ByteArrayOutputStream(Math.min(in.length*4, MAX_STREAM));
            byte[] buf = new byte[16384];
            while (!inf.finished()) {
                int r = inf.inflate(buf);
                if (r == 0) { if (inf.needsInput() || inf.needsDictionary()) break; }
                if (o.size()+r > MAX_STREAM) break;
                o.write(buf, 0, r);
            }
            inf.end();
            return o.size() > 0 ? o.toByteArray() : null;
        } catch (Exception e) { return null; }
    }

    /* Pull strings from text-showing operators and turn positioning ops into breaks. */
    private static void extractContent(byte[] c, StringBuilder out) {
        int i = 0, n = c.length;
        boolean inText = false;
        while (i < n && out.length() < MAX_TEXT) {
            char ch = (char)(c[i] & 0xff);
            if (ch == '(') {                       /* literal string */
                i = literal(c, i+1, out);
            } else if (ch == '<' && i+1 < n && c[i+1] != '<') {
                i = hex(c, i+1, out);               /* hex string */
            } else if (ch == 'B' && match(c,i,"BT")) { inText = true; i += 2; }
            else if (ch == 'E' && match(c,i,"ET")) { inText = true; nl(out); i += 2; }
            else if (inText && (match(c,i,"Td")||match(c,i,"TD")||match(c,i,"T*")||match(c,i,"'" )||match(c,i,"\""))) {
                nl(out); i += 2;
            } else i++;
        }
        nl(out);
    }

    /* Parse a PDF literal string starting after '('; append decoded text. */
    private static int literal(byte[] c, int i, StringBuilder out) {
        int n = c.length, depth = 1;
        StringBuilder s = new StringBuilder();
        while (i < n) {
            int b = c[i++] & 0xff;
            if (b == '\\') {
                if (i >= n) break;
                int e = c[i++] & 0xff;
                switch (e) {
                    case 'n': s.append('\n'); break; case 'r': s.append('\r'); break;
                    case 't': s.append('\t'); break; case 'b': break; case 'f': break;
                    case '(': s.append('('); break; case ')': s.append(')'); break;
                    case '\\': s.append('\\'); break;
                    case '\r': if (i<n && c[i]=='\n') i++; break; case '\n': break;
                    default:
                        if (e >= '0' && e <= '7') { int v = e-'0';
                            for (int k=0;k<2 && i<n && c[i]>='0' && c[i]<='7';k++) v = v*8 + (c[i++]-'0');
                            s.append(winAnsi(v & 0xff)); }
                        else s.append(winAnsi(e));
                }
            } else if (b == '(') { depth++; s.append('('); }
            else if (b == ')') { if (--depth == 0) break; s.append(')'); }
            else s.append(winAnsi(b));
        }
        out.append(s);
        return i;
    }

    private static int hex(byte[] c, int i, StringBuilder out) {
        int n = c.length, hi = -1;
        while (i < n) {
            int b = c[i++] & 0xff;
            if (b == '>') break;
            int v = hexVal(b);
            if (v < 0) continue;
            if (hi < 0) hi = v; else { out.append(winAnsi(hi*16+v)); hi = -1; }
        }
        if (hi >= 0) out.append(winAnsi(hi*16));
        return i;
    }

    /* Map a single byte to Unicode via WinAnsi (Latin-1 plus the 0x80-0x9F block). */
    private static char winAnsi(int b) {
        switch (b) {
            case 0x91: return '‘'; case 0x92: return '’';
            case 0x93: return '“'; case 0x94: return '”';
            case 0x95: return '•'; case 0x96: return '–'; case 0x97: return '—';
            case 0x85: return '…'; case 0x99: return '™';
            case 0xA0: return ' ';
            default: return (char)(b & 0xff);
        }
    }

    private static void nl(StringBuilder out) {
        int len = out.length();
        if (len > 0 && out.charAt(len-1) != '\n') out.append('\n');
    }

    private static String collapse(String s) {
        StringBuilder b = new StringBuilder(s.length());
        boolean lastNl = false; int blanks = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\r') continue;
            if (ch == '\n') { if (lastNl) { if (++blanks > 1) continue; } else blanks = 0; b.append('\n'); lastNl = true; }
            else { if (ch < 0x20 && ch != '\t') ch = ' '; b.append(ch); lastNl = false; }
        }
        return b.toString().strip();
    }

    // ---- byte helpers ----
    private static boolean match(byte[] c, int i, String op) {
        if (i + op.length() > c.length) return false;
        for (int k = 0; k < op.length(); k++) if ((c[i+k]&0xff) != op.charAt(k)) return false;
        /* operator must be delimited (not part of a longer token) */
        int after = i + op.length();
        if (after < c.length) { int d = c[after]&0xff; if (!(d<=' '||d=='/'||d=='['||d=='('||d=='<'||d==']')) return false; }
        return true;
    }
    private static int hexVal(int b){ if(b>='0'&&b<='9')return b-'0'; if(b>='a'&&b<='f')return b-'a'+10; if(b>='A'&&b<='F')return b-'A'+10; return -1; }
    private static int indexOf(byte[] h, String n, int from){ byte[] nb=n.getBytes(StandardCharsets.ISO_8859_1);
        outer: for(int i=Math.max(0,from); i<=h.length-nb.length; i++){ for(int j=0;j<nb.length;j++) if(h[i+j]!=nb[j]) continue outer; return i; } return -1; }
    private static int lastIndexOf(byte[] h, String n, int before){ byte[] nb=n.getBytes(StandardCharsets.ISO_8859_1);
        for(int i=Math.min(before,h.length-nb.length); i>=0; i--){ boolean ok=true; for(int j=0;j<nb.length;j++) if(h[i+j]!=nb[j]){ok=false;break;} if(ok) return i; } return -1; }
}
