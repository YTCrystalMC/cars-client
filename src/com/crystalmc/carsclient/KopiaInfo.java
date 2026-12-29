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
    int pliki = -1, poziom = -1, monety = -1, diamenty = -1, wyscigi = -1, wygrane = -1, misje = -1, budynki = -1, paliwo = -1, minuty = -1;
    String gra, urzadzenie, android, data, nick;
    boolean oficjalna;
    boolean cheaty;          // zapis zmieniony cheatami (znak w udsf.sav)
    boolean czasDokladny;    // caly czas gry zmierzyl nasz licznik (cfal_czas.txt)
    private long licznik = -1, licznikOd = Long.MAX_VALUE;
    String nazwaUrz;         // zwykla nazwa telefonu (device_name) - nowsze kopie
    String odcisk;           // skrot klucza zapisu (rozpoznaje ten sam zapis po przenosinach) - patrz Pochodzenie
    String[] pochodzenie;    // {official/"", wersja, telefon, android, data} z cars_save_info.txt
    long rozmiar;
    long grane = -1;         // kiedy ostatnio grano tym zapisem (cfal_zegar.txt)
    // do raportu bledu (Raport.postep)
    final java.util.ArrayList<String> misjeGotowe = new java.util.ArrayList<>(), misjeWToku = new java.util.ArrayList<>();
    String drogi;            // stan drog w miescie (US_TOWN.sav, blok NPXE)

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
        byte[] opis = null, baza = null, udsf = null, qsf = null, miasto = null, ust = null, czas = null, zegar = null;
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
                else if (n.equals("UserDefaults.json")) ust = wpis(z);
                else if (n.equals("cfal_czas.txt")) czas = wpis(z);
                else if (n.equals("cfal_zegar.txt")) zegar = wpis(z);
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
        try {
            if (czas != null) w.licznikCzasu(new String(czas, "UTF-8"));
        } catch (Throwable ignored) {
        }
        try {
            if (zegar != null) for (String l : new String(zegar, "UTF-8").split("\n")) if (l.startsWith("date=")) w.grane = Long.parseLong(l.substring(5).trim());
        } catch (Throwable ignored) {
        }
        try {
            if (ust != null) w.czasGry(new String(ust, "UTF-8"));
        } catch (Throwable ignored) {
        }
        return w;
    }

    /**
     * Czas gry sprzed licznika (gry z CfalCzas mierza same; ich sesje w tej liscie pomijamy, zeby nie liczyc dwa razy).
     * Z UserDefaults.json: GameTimeStamps = "start,koniec,start,koniec,..." (sekundy). Sesje dluzsze niz 4 h pomijamy
     * (gra zostawiona w tle, zmieniony zegar telefonu); gra gubi tez czesc sesji (test 23.12) - dlatego wynik pokazujemy jako przyblizony.
     */
    private void czasGry(String json) throws Exception {
        String[] g = new org.json.JSONObject(json).optString("GameTimeStamps", "").split(",");
        long suma = 0;
        for (int i = 0; i + 1 < g.length; i += 2) {
            if (g[i].trim().length() == 0 || g[i + 1].trim().length() == 0) break;
            // para konczaca sie po starcie licznika: jego wlasna sesja albo sklejka (gra zgubila koniec starej sesji - 24.12: +1 h)
            if (Long.parseLong(g[i + 1].trim()) >= licznikOd - 30) continue;
            long s = Long.parseLong(g[i + 1].trim()) - Long.parseLong(g[i].trim());
            if (s > 0 && s <= 4 * 3600) suma += s;
        }
        if (g.length < 2 && licznik < 0) return;
        minuty = (int) ((suma + Math.max(licznik, 0)) / 60);
        czasDokladny = licznik >= 0 && suma == 0;
    }

    /** cfal_czas.txt z gry: "seconds=" (gra na ekranie) i "since=" (od kiedy liczy). */
    private void licznikCzasu(String t) {
        long s = -1, od = 0;
        for (String l : t.split("\n")) {
            if (l.startsWith("seconds=")) s = Long.parseLong(l.substring(8).trim());
            else if (l.startsWith("since=")) od = Long.parseLong(l.substring(6).trim());
        }
        if (s < 0 || od <= 0) return;
        licznik = s;
        licznikOd = od;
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
            else if (n.equals("device_name")) nazwaUrz = v;
            else if (n.equals("android")) android = v;
            else if (n.equals("date")) data = v;
            else if (n.equals("source")) oficjalna = true;
            else if (n.startsWith("origin_")) {
                if (pochodzenie == null) pochodzenie = new String[]{"", "", "", "", ""};
                if (n.equals("origin_type")) pochodzenie[0] = v.equals("official") ? v : "";
                else if (n.equals("origin_game")) pochodzenie[1] = v;
                else if (n.equals("origin_device")) pochodzenie[2] = v;
                else if (n.equals("origin_android")) pochodzenie[3] = v;
                else if (n.equals("origin_date")) pochodzenie[4] = v;
            }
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
                paliwo = Statystyki.paliwo(u);
                cheaty = Odblokuj.oznaczony(u);
                odcisk = Pochodzenie.odcisk(klucz);
                int wersja = Statystyki.le(u, 0);
                if (wersja >= 0x24 && wersja <= 0x34 && u.length > 114) {   // 1.1.0g (36), 1.2.2b (42), 1.3.0v (49), 1.3.4d (52); 1.0.1g (33) ma inny uklad
                    int a = Statystyki.le(u, 106), b = Statystyki.le(u, 110);
                    if (a >= 0 && a < 10000000 && b >= 0 && b <= a) {
                        wyscigi = a;
                        wygrane = b;
                    }
                }
                misje(qsf, klucz);
                budynki(miasto, klucz);
                drogi(miasto, klucz);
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
                String nazwa = new String(q, p + 2, dl, "UTF-8");
                if (Statystyki.le(q, p + 2 + dl) == 1) {
                    gotowe++;
                    misjeGotowe.add(nazwa);
                } else misjeWToku.add(nazwa);
                p += 18 + dl;
            }
            misje = gotowe;
        } catch (Throwable ignored) {
        }
    }

    /**
     * US_TOWN.sav: "NPXE"@4, rozmiar bloku@12, od 16 liczby u32: najpierw licznik drog, potem stany (9 = zbudowana, 1 = do kupienia, 0 = jeszcze niedostepna).
     * Sprawdzone 24.12: kupno jednej drogi zmienilo licznik 3 -> 4 i jeden stan 1 -> 9. 1.0.1g ma liczby zakodowane jak monety.
     */
    private void drogi(byte[] plik, byte[] klucz) {
        try {
            byte[] t = Statystyki.odszyfruj(plik, klucz);
            if (t[4] != 'N' || t[5] != 'P' || t[6] != 'X' || t[7] != 'E') return;
            int n = Math.min((Statystyki.le(t, 12) - 16) / 4, 63), ost = 0;
            int[] w = new int[n];
            boolean kod = (Statystyki.le(t, 16) & 0xFFFF0000) == 0xBAAD0000;
            for (int i = 0; i < n; i++) {
                w[i] = Statystyki.le(t, 16 + i * 4);
                if (kod) w[i] = Integer.rotateRight(w[i] ^ 0xBAADF00D, 5);
                if (w[i] != 0) ost = i;
            }
            StringBuilder s = new StringBuilder("count ").append(w[0]).append("  states:");
            for (int i = 1; i <= ost; i++) s.append(' ').append(w[i]);
            drogi = s.toString();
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
