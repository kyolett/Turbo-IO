package com.turboio.addon;
import java.nio.file.*;
/** Prints SHA-256 of BoundedJson.canonical(OtaFileInfo.json), exactly as OtaPackage.verify computes it. */
public final class CanonicalManifest {
    public static void main(String[] a) throws Exception {
        byte[] raw=Files.readAllBytes(Paths.get(a[0]));
        System.out.println(OtaPackage.hash("SHA-256",BoundedJson.canonical(BoundedJson.read(raw))));
    }
}
