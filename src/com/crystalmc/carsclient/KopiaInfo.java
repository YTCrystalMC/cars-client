package com.crystalmc.carsclient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.HashSet;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Co jest w kopii zapisu (ZIP): wersja gry, telefon i data z cars_save_info.txt, a z samego zapisu poziom, monety, diamenty,
 * wyscigi, misje i budynki. Klucz do odszyfrowania jest w kopii (gameloft_sharing.json). Nieznane = -1 / null.
 * Liczniki wyscigow (udsf.sav: u32@106 wyscigi, u32@110 wygrane) sprawdzone na 1.1.0g i 1.3.4d:
 * 2 przegrane = +2/+0, 1 wygrana = +1/+1.
 */
final class KopiaInfo {
    int pliki = -1, poziom = -1, monety = -1, diamenty = -1, wyscigi = -1, wygrane = -1, misje = -1, budynki = -1;
    String gra, urzadzenie, android, data, nick;
    boolean oficjalna;
    long rozmiar;

    /** "1.3.4d (13423)" -> "1.3.4d" */
    String wersjaGry() {
        if (gra == null) return null;
        int k = gra.indexOf(' ');
        return k > 0 ? gra.substring(0, k) : gra;
    }

    static KopiaInfo odczytaj(byte[] zip) {
        KopiaInfo w = new KopiaInfo();
        w.rozmiar = zip.length;
        w.pliki = Oficjalna.sprawdzZip(zip);
        byte[] opis = null, baza = null, udsf = null, qsf = null, miasto = null;
        try {
            ZipInputStream z = new ZipInputStream(new ByteArrayInputStream(zip));
            ZipEntry e;
            while ((e = z.getNextEntry()) != null) {
                String n = e.getName();
                n = n.substring(Math.max(n.lastIndexOf('/'), n.lastIndexOf('\\')) + 1);
                if (n.equals("cars_save_info.txt")) opis = wpis(z);
                else if (n.equals(Oficjalna.GLSHARE_JSON)) baza = wpis(z);
                else if (n.equals("udsf.sav")) udsf = wpis(z);
                else if (n.equals("qsf.sav")) qsf = wpis(z);
                else if (n.equals("US_TOWN.sav")) miasto = wpis(z);
            }
            z.close();
        } catch (Throwable ignored) {
        }
        try {
            if (opis != null) w.opis(new String(opis, "UTF-8"));
        } catch (Throwable ignored) {
        }
        try {
            if (baza != null) w.zapis(new org.json.JSONObject(new String(baza, "UTF-8")), udsf, qsf, miasto);
        } catch (Throwable ignored) {
        }
        return w;
    }

    private static byte[] wpis(ZipInputStream z) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int n;
        while ((n = z.read(b)) > 0 && o.size() < 1024 * 1024) o.write(b, 0, n);
        return o.toByteArray();
    }

    private void opis(String s) {
        for (String l : s.split("\n")) {
            int k = l.indexOf('=');
            if (k < 1) continue;
            String n = l.substring(0, k).trim(), v = l.substring(k + 1).trim();
            if (v.length() == 0) continue;
            if (n.equals("game")) gra = v;
            else if (n.equals("device")) urzadzenie = v;
            else if (n.equals("android")) android = v;
            else if (n.equals("date")) data = v;
            else if (n.equals("source")) oficjalna = true;
        }
    }

    private void zapis(org.json.JSONObject baza, byte[] udsf, byte[] qsf, byte[] miasto) {
        // bywaja dwa klucze (blad sprzed latki 12c: drugi bez nazwy gry) - dobry jest ten, ktorym udsf.sav sie otwiera
        for (Iterator<String> i = baza.keys(); i.hasNext(); ) {
            String k = i.next();
            if (k.startsWith("UserNickname")) {
                String v = baza.optString(k, "").trim();
                if (v.length() > 0) nick = v;
            }
            if (poziom > 0 || udsf == null || !k.endsWith("GAIA_ENC_KEY_GLUID")) continue;
            try {
                byte[] klucz = Statystyki.klucz(baza.getString(k));
                byte[] u = Statystyki.odszyfruj(udsf, klucz);
                int[] s = Statystyki.liczby(u);
                if (s == null) continue;
                poziom = s[0];
                monety = s[1];
                diamenty = s[2];
                int wersja = Statystyki.le(u, 0);
                if ((wersja == 0x24 || wersja == 0x34) && u.length > 114) {   // sprawdzone tylko formaty 1.1.0g i 1.3.4d
                    int a = Statystyki.le(u, 106), b = Statystyki.le(u, 110);
                    if (a >= 0 && a < 10000000 && b >= 0 && b <= a) {
                        wyscigi = a;
                        wygrane = b;
                    }
                }
                misje(qsf, klucz);
                budynki(miasto, klucz);
            } catch (Throwable ignored) {
            }
        }
    }

    /** qsf.sav: u32 wersja, u32 liczba, potem [u16 dlugosc, nazwa, u32 x 4]; pierwsza z czterech liczb = ukonczona. */
    private void misje(byte[] plik, byte[] klucz) {
        try {
            byte[] q = Statystyki.odszyfruj(plik, klucz);
            int ile = Statystyki.le(q, 4), p = 8, gotowe = 0;
            if (ile < 0 || ile > 5000) return;
            for (int i = 0; i < ile; i++) {
                int dl = (q[p] & 0xFF) | (q[p + 1] & 0xFF) << 8;
                if (dl > 200) return;
                if (Statystyki.le(q, p + 2 + dl) == 1) gotowe++;
                p += 18 + dl;
            }
            misje = gotowe;
        } catch (Throwable ignored) {
        }
    }

    private void budynki(byte[] plik, byte[] klucz) {
        try {
            String t = new String(Statystyki.odszyfruj(plik, klucz), "ISO-8859-1");
            HashSet<String> b = new HashSet<>();
            Matcher m = Pattern.compile("BDG_US_[A-Z0-9_]+").matcher(t);
            while (m.find()) b.add(m.group());
            budynki = b.size();
        } catch (Throwable ignored) {
        }
    }
}
