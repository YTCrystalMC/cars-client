package com.crystalmc.carsclient;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Skad pierwotnie jest zapis (telefon + wersja gry, oficjalna albo nasza). Sam zapis tego nie pamieta, wiec Client zapisuje to
 * przy imporcie / kopiowaniu z oficjalnej gry (rozpoznaje zapis po skrocie jego klucza - klucz idzie razem z zapisem)
 * i dopisuje do kazdego eksportowanego ZIP-a (cars_save_info.txt: origin_*). Nieznane pochodzenie = nic nie pokazujemy.
 */
final class Pochodzenie {
    private Pochodzenie() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("pochodzenie", Context.MODE_PRIVATE);
    }

    static String odcisk(byte[] klucz) {
        try {
            byte[] h = java.security.MessageDigest.getInstance("SHA-256").digest(klucz);
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < 8; i++) s.append(String.format("%02x", h[i] & 0xFF));
            return s.toString();
        } catch (Throwable e) {
            return null;
        }
    }

    /** {"official" albo "", wersja gry, telefon, android, data} albo null. */
    static String[] daj(Context c, KopiaInfo k) {
        return lepsze(lepsze(k.pochodzenie, k.oficjalna ? zKopii(k) : null), znane(c, k));
    }

    private static String[] znane(Context c, KopiaInfo k) {
        String s = k.odcisk == null ? null : prefs(c).getString(k.odcisk, null);
        if (s == null) return null;
        String[] w = s.split("\t", -1);
        return w.length == 5 ? w : null;
    }

    /** Oficjalna gra wygrywa z nasza (od niej zapis sie zaczal), a przy tym samym rodzaju - starszy slad. */
    private static String[] lepsze(String[] a, String[] b) {
        if (a == null) return b;
        if (b == null) return a;
        boolean oa = "official".equals(a[0]), ob = "official".equals(b[0]);
        if (oa != ob) return oa ? a : b;
        if (b[4] == null || b[4].length() == 0) return a;
        if (a[4] == null || a[4].length() == 0) return b;
        return b[4].compareTo(a[4]) < 0 ? b : a;
    }

    private static String[] zKopii(KopiaInfo k) {
        return new String[]{k.oficjalna ? "official" : "", czysty(k.wersjaGry()), czysty(k.nazwaUrz != null ? k.nazwaUrz : k.urzadzenie), czysty(k.android), czysty(k.data)};
    }

    private static String czysty(String s) {
        return s == null ? "" : s.replace('\t', ' ').replace('\n', ' ').trim();
    }

    /** Po udanym imporcie: zostaje najlepsze znane pochodzenie (patrz lepsze). */
    static void zapamietaj(Context c, KopiaInfo k) {
        if (k.odcisk == null) return;
        String[] p = k.pochodzenie != null ? k.pochodzenie : k.gra != null || k.oficjalna ? zKopii(k) : null;
        p = lepsze(p, znane(c, k));
        if (p == null || (p[1].length() == 0 && p[2].length() == 0)) return;
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < 5; i++) s.append(i > 0 ? "\t" : "").append(p[i]);
        prefs(c).edit().putString(k.odcisk, s.toString()).apply();
    }

    /** Eksportowany ZIP: dopisuje do cars_save_info.txt pochodzenie i dane zapisu (czytelne takze bez aplikacji). */
    static byte[] dopisz(Context c, byte[] zip) {
        try {
            KopiaInfo k = KopiaInfo.odczytaj(zip);
            StringBuilder s = new StringBuilder();
            String[] p = k.pochodzenie == null ? daj(c, k) : null;
            if (k.nazwaUrz == null && Awaria.urzadzenie().equalsIgnoreCase(k.urzadzenie)) linia(s, "device_name", Urzadzenie.nazwaTu(c));
            if (p != null) {
                linia(s, "origin_type", p[0].length() > 0 ? p[0] : "patched");
                linia(s, "origin_game", p[1]);
                linia(s, "origin_device", Urzadzenie.nazwa(c, p[2], null));
                linia(s, "origin_android", p[3]);
                linia(s, "origin_date", p[4]);
            }
            liczba(s, "level", k.poziom);
            liczba(s, "coins", k.monety);
            liczba(s, "gems", k.diamenty);
            liczba(s, "fuel", k.paliwo);
            liczba(s, "play_time_minutes", k.minuty);
            liczba(s, "races", k.wyscigi);
            liczba(s, "races_won", k.wygrane);
            liczba(s, "missions", k.misje);
            liczba(s, "buildings", k.budynki);
            if (s.length() == 0) return zip;
            ZipInputStream we = new ZipInputStream(new ByteArrayInputStream(zip));
            ByteArrayOutputStream bo = new ByteArrayOutputStream(zip.length + 1024);
            ZipOutputStream wy = new ZipOutputStream(bo);
            byte[] buf = new byte[16384];
            boolean byl = false;
            for (ZipEntry e; (e = we.getNextEntry()) != null; ) {
                ByteArrayOutputStream d = new ByteArrayOutputStream();
                for (int n; (n = we.read(buf)) > 0; ) d.write(buf, 0, n);
                byte[] b = d.toByteArray();
                if (e.getName().equals("cars_save_info.txt") && !byl) {
                    String t = new String(b, "UTF-8");
                    b = ((t.endsWith("\n") ? t : t + "\n") + s).getBytes("UTF-8");
                    byl = true;
                }
                ZipEntry ne = new ZipEntry(e.getName());
                if (e.getTime() > 0) ne.setTime(e.getTime());
                wy.putNextEntry(ne);
                wy.write(b);
                wy.closeEntry();
            }
            wy.close();
            return byl && Oficjalna.sprawdzZip(bo.toByteArray()) == k.pliki ? bo.toByteArray() : zip;
        } catch (Throwable e) {
            return zip;     // dopisek to dodatek - kopia jest wazniejsza
        }
    }

    private static void linia(StringBuilder s, String n, String v) {
        if (v != null && v.length() > 0) s.append(n).append('=').append(v).append('\n');
    }

    private static void liczba(StringBuilder s, String n, int v) {
        if (v >= 0) s.append(n).append('=').append(v).append('\n');
    }
}
