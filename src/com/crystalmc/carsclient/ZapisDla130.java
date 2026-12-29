package com.crystalmc.carsclient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Zapis z 1.3.4d -> 1.3.0v. 1.3.0 odrzuca udsf.sav w formacie > 49 (okno "You must now update..."). Format 1.3.4d (52) ma tylko jeden
 * dodatkowy blok na samym koncu (u32 n, n*8 B, 8 B, 4 B, 4 B) - wycinamy go i wpisujemy format 49. To samo w drugiej kopii zapisu
 * (ogsf.sav, GameSave.dat = JSON z udsf.sav w base64). Lista dodatkow: 1.3.0 ma ich 4 (tyle sama zapisuje).
 * Odpowiednik na PC: narzedzia/zapis_134_do_130.py. Gdy cokolwiek sie nie zgadza - ZIP bez zmian.
 */
final class ZapisDla130 {
    private ZapisDla130() {}

    private static final int STARY = 52, NOWY = 49;

    static byte[] popraw(byte[] zip) {
        try {
            LinkedHashMap<String, byte[]> p = rozpakuj(zip);
            List<byte[]> klucze = klucze(p);

            boolean zmiana = false;
            for (Map.Entry<String, byte[]> e : p.entrySet()) {
                if (!nazwa(e.getKey()).equals("udsf.sav")) continue;
                byte[][] r = odszyfruj(e.getValue(), klucze);
                if (r == null) return zip;
                byte[] n = bezBloku(r[0]);
                if (n == null) return zip;              // nie 1.3.4d albo nieznany uklad
                e.setValue(Statystyki.zaszyfruj(n, r[1], koniec(e.getValue())));
                zmiana = true;
            }
            if (!zmiana) return zip;

            for (Map.Entry<String, byte[]> e : p.entrySet()) {
                String n = nazwa(e.getKey());
                if (n.equals("ogsf.sav") || n.equals("GameSave.dat")) {
                    byte[][] r = odszyfruj(e.getValue(), klucze);
                    byte[] j = r == null ? null : drugaKopia(r[0]);
                    if (j != null) e.setValue(Statystyki.zaszyfruj(j, r[1], koniec(e.getValue())));
                } else if (n.equals("UserDefaults.json")) {
                    String s = new String(e.getValue(), "UTF-8");
                    e.setValue(s.replaceAll("(\"DLCRequirement\"\\s*:\\s*\")[0-9,]*(\")", "$14,3,2,1,$2").getBytes("UTF-8"));
                }
            }

            return spakujZip(p);
        } catch (Throwable t) {
            return zip;
        }
    }

    // te cztery wspolne z Cheaty.java

    static LinkedHashMap<String, byte[]> rozpakuj(byte[] zip) throws Exception {
        LinkedHashMap<String, byte[]> p = new LinkedHashMap<>();
        ZipInputStream we = new ZipInputStream(new ByteArrayInputStream(zip));
        byte[] buf = new byte[16384];
        for (ZipEntry e; (e = we.getNextEntry()) != null; ) {
            ByteArrayOutputStream d = new ByteArrayOutputStream();
            for (int n; (n = we.read(buf)) > 0; ) d.write(buf, 0, n);
            p.put(e.getName(), d.toByteArray());
        }
        we.close();
        return p;
    }

    static byte[] spakujZip(Map<String, byte[]> p) throws Exception {
        ByteArrayOutputStream bo = new ByteArrayOutputStream(256 * 1024);
        ZipOutputStream wy = new ZipOutputStream(bo);
        for (Map.Entry<String, byte[]> e : p.entrySet()) {
            wy.putNextEntry(new ZipEntry(e.getKey()));
            wy.write(e.getValue());
            wy.closeEntry();
        }
        wy.close();
        return bo.toByteArray();
    }

    /** Klucze zapisu z gameloft_sharing.json (bywaja dwa). */
    static List<byte[]> klucze(Map<String, byte[]> p) throws Exception {
        List<byte[]> klucze = new ArrayList<>();
        for (Map.Entry<String, byte[]> e : p.entrySet()) {
            if (!nazwa(e.getKey()).equals("gameloft_sharing.json")) continue;
            org.json.JSONObject o = new org.json.JSONObject(new String(e.getValue(), "UTF-8"));
            for (Iterator<String> it = o.keys(); it.hasNext(); ) {
                String k = it.next();
                if (!k.endsWith("_GAIA_ENC_KEY_GLUID")) continue;
                try {
                    klucze.add(Statystyki.klucz(o.getString(k)));
                } catch (Throwable ignored) {
                }
            }
        }
        return klucze;
    }

    static String nazwa(String n) {
        return n.substring(Math.max(n.lastIndexOf('/'), n.lastIndexOf('\\')) + 1);
    }

    /** {dane, klucz} albo null. */
    static byte[][] odszyfruj(byte[] plik, List<byte[]> klucze) {
        for (byte[] k : klucze) {
            try {
                byte[] d = Statystyki.odszyfruj(plik, k);
                if (d != null && d.length > 0 && d.length == Statystyki.le(plik, 0)) return new byte[][]{d, k};
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** Bajty za zaszyfrowana czescia (zwykle 01 00 00 00) - przepisujemy bez zmian. */
    static byte[] koniec(byte[] plik) {
        int o = 12 + Statystyki.le(plik, 8);
        return java.util.Arrays.copyOfRange(plik, o, plik.length);
    }

    /** udsf.sav: format 52 -> 49 bez ostatniego bloku; null = inny format / uklad. */
    static byte[] bezBloku(byte[] d) {
        if (d.length < 100 || Statystyki.le(d, 0) != STARY) return null;
        // szukamy od konca: u32 cnt, cnt * 64 B nazw, potem blok konczacy sie dokladnie z plikiem
        for (int o = d.length - 80; o > 0; o--) {
            int c = Statystyki.le(d, o);
            if (c < 1 || c > 400) continue;
            int e = o + 4 + 64 * c;
            if (e + 4 > d.length) continue;
            long n = Statystyki.le(d, e) & 0xFFFFFFFFL;
            if (e + 4 + 8 * n + 16 != d.length) continue;
            boolean ok = true;
            for (int i = 0; ok && i < c; i++) ok = nazwaOk(d, o + 4 + 64 * i);
            if (!ok) continue;
            byte[] w = java.util.Arrays.copyOf(d, e);
            w[0] = NOWY;
            poziomMcQueena(w);
            return Odblokuj.tylkoZnane(w);
        }
        return null;
    }

    /**
     * 1.3.4d ma McQueena z ulepszeniem 11 (MCQUEEN_11), w 1.3.0 najwyzsze to 10 - z 11 moc wychodzi -155 i wyscig jest czarny.
     * Inne auta maja te same limity. Rekord auta: ... u32 1, u32 poziom, 78 B, nazwa[64].
     */
    private static void poziomMcQueena(byte[] d) {
        byte[] n = {'M', 'C', 'Q', 'U', 'E', 'E', 'N', 0};
        for (int o = 94; o + 64 <= d.length; o++) {
            int i = 0;
            while (i < n.length && d[o + i] == n[i]) i++;
            if (i == n.length && Statystyki.le(d, o - 86) == 1 && Statystyki.le(d, o - 82) == 11) d[o - 82] = 10;
        }
    }

    private static boolean nazwaOk(byte[] d, int o) {
        int n = 0;
        while (n < 64 && d[o + n] != 0) {
            int z = d[o + n];
            if (!(z >= 'A' && z <= 'Z' || z >= 'a' && z <= 'z' || z >= '0' && z <= '9' || z == '_' || z == ' ' || z == '.' || z == '-')) return false;
            n++;
        }
        return n >= 3 && n < 64;
    }

    /** JSON z druga kopia zapisu: podmiana "udsf.sav" (base64) i listy dodatkow. null = bez zmian. */
    private static byte[] drugaKopia(byte[] d) throws Exception {
        String s = new String(d, "ISO-8859-1");
        int a = s.indexOf("\"udsf.sav\"");
        if (a < 0) return null;
        a = s.indexOf('"', s.indexOf(':', a + 10)) + 1;
        int b = s.indexOf('"', a);
        byte[] n = bezBloku(android.util.Base64.decode(s.substring(a, b).replace("\\/", "/"), android.util.Base64.DEFAULT));
        if (n == null) return null;
        s = s.substring(0, a) + android.util.Base64.encodeToString(n, android.util.Base64.NO_WRAP) + s.substring(b);
        int x = s.indexOf("\"PLAYER_DLCS_DOWNLOADED\"");
        if (x >= 0) {
            int p = s.indexOf('[', x), q = s.indexOf(']', x);
            if (p > 0 && q > p) s = s.substring(0, p) + "[4,3,2,1]" + s.substring(q + 1);
        }
        return s.getBytes("ISO-8859-1");
    }

    /** zlib + CRC32 danych (bez CRC gra uznaje plik za uszkodzony i zaczyna od nowa). */
    static byte[] spakuj(byte[] d) {
        Deflater f = new Deflater();
        f.setInput(d);
        f.finish();
        ByteArrayOutputStream o = new ByteArrayOutputStream(d.length / 2 + 64);
        byte[] buf = new byte[16384];
        while (!f.finished()) o.write(buf, 0, f.deflate(buf));
        f.end();
        CRC32 c = new CRC32();
        c.update(d);
        long v = c.getValue();
        for (int i = 0; i < 4; i++) o.write((int) (v >>> (8 * i)) & 0xFF);
        return o.toByteArray();
    }
}
