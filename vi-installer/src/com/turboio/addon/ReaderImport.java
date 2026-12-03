package com.turboio.addon;

import java.io.*;
import java.nio.charset.*;
import java.util.*;
import java.util.zip.*;

/** Turns an imported file into plain UTF-8 text for the reader (ReaderCodec.wrap then
 * ReaderLibrary.importText). Pure Java — no Android, no network. TXT and EPUB are handled
 * here with the JDK only; PDF is routed to a pluggable extractor because PDF text
 * extraction needs a real parser (see PdfText). Everything is bounded. */
final class ReaderImport {
    private ReaderImport(){}

    static final int MAX_INPUT   = 16 * 1024 * 1024; /* 16 MiB source file     */
    static final int MAX_TEXT    =  4 * 1024 * 1024; /* 4 MiB extracted text   */
    static final int MAX_ENTRIES = 4096;             /* zip bomb guard         */

    enum Kind { TXT, EPUB, PDF, UNKNOWN }

    /** A human title from a file name: drop the path and extension, trim. */
    static String titleOf(String name) {
        if (name == null || name.isBlank()) return "Imported book";
        String n = name;
        int slash = Math.max(n.lastIndexOf('/'), n.lastIndexOf('\\'));
        if (slash >= 0) n = n.substring(slash+1);
        int dot = n.lastIndexOf('.');
        if (dot > 0) n = n.substring(0, dot);
        n = n.replace('_',' ').strip();
        if (n.isEmpty()) return "Imported book";
        return n.length() > 80 ? n.substring(0, 80) : n;
    }

    static Kind sniff(String name, byte[] data) {
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        if (data != null && data.length >= 4 && data[0]=='%' && data[1]=='P' && data[2]=='D' && data[3]=='F') return Kind.PDF;
        if (data != null && data.length >= 4 && data[0]=='P' && data[1]=='K' && (n.endsWith(".epub") || looksEpub(data))) return Kind.EPUB;
        if (n.endsWith(".pdf")) return Kind.PDF;
        if (n.endsWith(".epub")) return Kind.EPUB;
        if (n.endsWith(".txt") || n.endsWith(".text") || n.endsWith(".md")) return Kind.TXT;
        return Kind.UNKNOWN;
    }

    /** Returns UTF-8 plain text ready for ReaderCodec.wrap. Throws on anything malformed. */
    static byte[] extract(String name, byte[] data) throws IOException {
        if (data == null || data.length == 0) throw new IOException("empty file");
        if (data.length > MAX_INPUT) throw new IOException("file too large");
        switch (sniff(name, data)) {
            case EPUB: return epub(data);
            case PDF:  return PdfText.extract(data);
            case TXT:  return asUtf8(data);
            default:
                /* No extension and no PDF/EPUB signature: treat as plain text if it
                 * decodes as UTF-8, otherwise report an unsupported file. */
                try { return asUtf8(data); }
                catch (IOException e) { throw new IOException("unsupported file (use TXT, EPUB or PDF)"); }
        }
    }

    // ---- TXT ----
    private static byte[] asUtf8(byte[] data) throws IOException {
        /* strip a UTF-8 BOM if present; validate it decodes as UTF-8 */
        int off = (data.length>=3 && (data[0]&0xff)==0xEF && (data[1]&0xff)==0xBB && (data[2]&0xff)==0xBF) ? 3 : 0;
        byte[] body = off==0 ? data : Arrays.copyOfRange(data, off, data.length);
        try { StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(java.nio.ByteBuffer.wrap(body)); }
        catch (CharacterCodingException e) { throw new IOException("not valid UTF-8 text"); }
        return body;
    }

    // ---- EPUB (zip of XHTML, read in spine order) ----
    private static boolean looksEpub(byte[] data) {
        /* EPUB OCF: first entry is an uncompressed "mimetype" = application/epub+zip */
        try (ZipInputStream z = new ZipInputStream(new ByteArrayInputStream(data))) {
            ZipEntry e = z.getNextEntry();
            if (e == null || !"mimetype".equals(e.getName())) return false;
            byte[] b = readEntry(z, 64);
            return new String(b, StandardCharsets.US_ASCII).trim().equals("application/epub+zip");
        } catch (IOException e) { return false; }
    }

    private static byte[] epub(byte[] data) throws IOException {
        Map<String,byte[]> files = unzip(data);
        /* 1. find the OPF via META-INF/container.xml */
        byte[] container = files.get("META-INF/container.xml");
        if (container == null) throw new IOException("not an EPUB (no container.xml)");
        String opfPath = attr(new String(container, StandardCharsets.UTF_8), "rootfile", "full-path");
        if (opfPath == null || !files.containsKey(opfPath)) throw new IOException("EPUB package missing");
        String base = opfPath.contains("/") ? opfPath.substring(0, opfPath.lastIndexOf('/')+1) : "";
        String opf = new String(files.get(opfPath), StandardCharsets.UTF_8);

        /* 2. manifest: id -> href ; 3. spine: ordered idrefs */
        Map<String,String> manifest = manifest(opf);
        List<String> spine = spine(opf);
        if (spine.isEmpty()) spine = new ArrayList<>(manifest.keySet()); /* fallback: all docs */

        StringBuilder out = new StringBuilder();
        for (String idref : spine) {
            String href = manifest.get(idref);
            if (href == null) continue;
            String path = normalize(base + href);
            byte[] doc = files.get(path);
            if (doc == null) continue;
            String name = path.toLowerCase(Locale.ROOT);
            if (!(name.endsWith(".xhtml") || name.endsWith(".html") || name.endsWith(".htm") || name.endsWith(".xml"))) continue;
            htmlToText(new String(doc, StandardCharsets.UTF_8), out);
            if (out.length() > MAX_TEXT) { out.setLength(MAX_TEXT); break; }
            out.append('\n');
        }
        String text = out.toString().strip();
        if (text.isEmpty()) throw new IOException("no readable text in EPUB");
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static Map<String,byte[]> unzip(byte[] data) throws IOException {
        Map<String,byte[]> files = new LinkedHashMap<>();
        try (ZipInputStream z = new ZipInputStream(new ByteArrayInputStream(data))) {
            ZipEntry e; int n = 0;
            while ((e = z.getNextEntry()) != null) {
                if (++n > MAX_ENTRIES) throw new IOException("too many entries");
                if (e.isDirectory()) continue;
                String name = e.getName();
                if (name.contains("..")) continue; /* path traversal guard */
                files.put(name, readEntry(z, MAX_INPUT));
            }
        }
        return files;
    }

    private static byte[] readEntry(ZipInputStream z, int cap) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[8192]; int r;
        while ((r = z.read(buf)) != -1) { if (o.size()+r > cap) throw new IOException("entry too large"); o.write(buf,0,r); }
        return o.toByteArray();
    }

    // ---- tiny, dependency-free XML/HTML helpers (not a full parser; bounded best-effort) ----
    private static String attr(String xml, String tag, String name) {
        int t = xml.indexOf("<"+tag);
        while (t >= 0) {
            int end = xml.indexOf('>', t);
            if (end < 0) return null;
            String open = xml.substring(t, end);
            int a = open.indexOf(name+"=");
            if (a >= 0) {
                int q1 = open.indexOf('"', a); int q1b = open.indexOf('\'', a);
                char q = (q1b >= 0 && (q1 < 0 || q1b < q1)) ? '\'' : '"';
                int s = open.indexOf(q, a); int e = s>=0 ? open.indexOf(q, s+1) : -1;
                if (s >= 0 && e > s) return open.substring(s+1, e);
            }
            t = xml.indexOf("<"+tag, end);
        }
        return null;
    }

    private static Map<String,String> manifest(String opf) {
        Map<String,String> m = new HashMap<>();
        int i = opf.indexOf("<item ");
        while (i >= 0) {
            int end = opf.indexOf('>', i); if (end < 0) break;
            String item = opf.substring(i, end);
            String id = oneAttr(item, "id"), href = oneAttr(item, "href");
            if (id != null && href != null) m.put(id, decode(href));
            i = opf.indexOf("<item ", end);
        }
        return m;
    }

    private static List<String> spine(String opf) {
        List<String> order = new ArrayList<>();
        int s = opf.indexOf("<spine"); if (s < 0) return order;
        int e = opf.indexOf("</spine", s); if (e < 0) e = opf.length();
        String spine = opf.substring(s, e);
        int i = spine.indexOf("<itemref");
        while (i >= 0) {
            int end = spine.indexOf('>', i); if (end < 0) break;
            String ref = oneAttr(spine.substring(i, end), "idref");
            if (ref != null) order.add(ref);
            i = spine.indexOf("<itemref", end);
        }
        return order;
    }

    private static String oneAttr(String tag, String name) {
        int a = tag.indexOf(name+"=");
        while (a >= 0) {
            /* ensure it's a whole attribute name, not a suffix */
            if (a == 0 || tag.charAt(a-1) == ' ' || tag.charAt(a-1) == '\t') {
                char q = tag.indexOf('"', a) >= 0 ? '"' : '\'';
                int s = tag.indexOf(q, a); int e = s>=0 ? tag.indexOf(q, s+1) : -1;
                if (s >= 0 && e > s) return tag.substring(s+1, e);
            }
            a = tag.indexOf(name+"=", a+1);
        }
        return null;
    }

    private static String normalize(String path) {
        Deque<String> parts = new ArrayDeque<>();
        for (String p : path.split("/")) {
            if (p.isEmpty() || p.equals(".")) continue;
            if (p.equals("..")) { if (!parts.isEmpty()) parts.removeLast(); }
            else parts.addLast(p);
        }
        return String.join("/", parts);
    }

    /** Strip tags, turn block elements into line breaks, decode common entities. */
    private static void htmlToText(String html, StringBuilder out) {
        /* drop script/style blocks */
        html = html.replaceAll("(?is)<(script|style)[^>]*>.*?</\\1>", " ");
        StringBuilder cur = new StringBuilder();
        int i = 0, n = html.length();
        while (i < n) {
            char c = html.charAt(i);
            if (c == '<') {
                int gt = html.indexOf('>', i);
                if (gt < 0) break;
                String tag = html.substring(i+1, gt).trim().toLowerCase(Locale.ROOT);
                String base = tag.startsWith("/") ? tag.substring(1) : tag;
                int sp = base.indexOf(' '); if (sp > 0) base = base.substring(0, sp);
                if (base.equals("p")||base.equals("br")||base.equals("div")||base.equals("h1")||base.equals("h2")
                    ||base.equals("h3")||base.equals("h4")||base.equals("li")||base.equals("tr")||base.equals("section")) {
                    flushLine(cur, out);
                }
                i = gt + 1;
            } else { cur.append(c); i++; }
        }
        flushLine(cur, out);
    }

    private static void flushLine(StringBuilder cur, StringBuilder out) {
        String line = decode(cur.toString()).replaceAll("[ \t ]+", " ").strip();
        cur.setLength(0);
        if (!line.isEmpty()) { out.append(line); out.append('\n'); }
    }

    private static String decode(String s) {
        if (s.indexOf('&') < 0) return s;
        s = s.replace("&amp;","&").replace("&lt;","<").replace("&gt;",">")
             .replace("&quot;","\"").replace("&apos;","'").replace("&nbsp;"," ")
             .replace("&#39;","'").replace("&mdash;","—").replace("&ndash;","–")
             .replace("&hellip;","…").replace("&ldquo;","“").replace("&rdquo;","”")
             .replace("&rsquo;","’").replace("&lsquo;","‘");
        /* numeric entities */
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("&#(\\d{1,7});").matcher(s);
        StringBuilder b = new StringBuilder();
        while (m.find()) { int cp = Integer.parseInt(m.group(1)); m.appendReplacement(b, cp>=0&&cp<=0x10FFFF ? java.util.regex.Matcher.quoteReplacement(new String(Character.toChars(cp))) : ""); }
        m.appendTail(b);
        return b.toString();
    }
}
