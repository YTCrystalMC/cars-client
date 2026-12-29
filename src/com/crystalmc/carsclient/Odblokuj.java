package com.crystalmc.carsclient;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Wszystkie auta i lakiery w udsf.sav + trwaly znak "zapis z cheatami" (prosba uzytkownika 25.12.2026).
 * Uklad (sprawdzony na ponad 100 zapisach z 5 wersji): u32 liczba aut @1439 (format 33), @2779 (36, 42), @2787 (49, 52); potem dla kazdego auta
 * dane (38 albo 94 bajty) + nazwa (64 bajty), alfabetycznie. Za lista ostatnie auto (64 bajty; od formatu 42 jeszcze ostatni tor, razem 128),
 * u32 liczba naklejek i nazwy po 64 bajty. Lakier nr N jest odblokowany, gdy sa naklejki stck_car0N_auto01 ... 08.
 */
final class Odblokuj {
    private Odblokuj() {}

    /** Auto + liczba lakierow, z carsList.data / costumeList.data kazdej wersji. */
    private static final String A33 = "BOOST2 CAMINO2 CARLA2 CAROULE2 CHICKHICKS2 DJ2 FILLMORE2 FLO2 FRANCESCO2 GUIDO2 HOLLEY2 LIZZIE0 LUIGI2 MATER2 MCMISSILE2 MCQUEEN2 SARGE0 SHERIFF2 SNOTROD2 TODD2 TODOROKI2 WINGO2";
    private static final String A36 = "BOOST2 CAMINO2 CARLA2 CAROULE2 CHICKHICKS2 DJ2 FILLMORE3 FLO2 FRANCESCO2 GUIDO2 HOLLEY2 LIZZIE0 LUIGI2 MATER4 MAX2 MCMISSILE2 MCQUEEN4 SARGE0 SHERIFF2 SNOTROD2 TODD2 TODOROKI2 WINGO2";
    private static final String A42 = "BOOST2 CAMINO3 CARLA3 CAROULE3 CHICKHICKS2 DJ2 FILLMORE3 FLO2 FRANCESCO3 GUIDO3 HOLLEY2 LIZZIE0 LONG2 LUIGI3 MATER4 MAX3 MCMISSILE2 MCQUEEN6 PYOTR2 SARGE0 SHERIFF2 SNOTROD2 TODD2 TODOROKI3 WINGO2";
    private static final String A49 = "BOOST2 CAMINO4 CARLA4 CAROULE4 CHICKHICKS2 DJ2 FILLMORE3 FLO2 FRANCESCO4 GUIDO3 HOLLEY2 KOMODO2 LIZZIE0 LONG2 LUIGI3 MATER4 MAX4 MCMISSILE2 MCQUEEN7 PYOTR2 SARGE0 SHERIFF2 SNOTROD2 TODD2 TODOROKI5 WINGO2 YOKOZA2";
    private static final String A52 = A49 + " BLUEGRIT0 IDLETHREAT0 SANDY0 SIDEWINDER0";
    /** Auta z pozniejszych aktualizacji maja w rekordzie bajt 52 = 1 (reszta 0). */
    private static final String POZNIEJSZE = " MAX PYOTR LONG KOMODO YOKOZA BLUEGRIT IDLETHREAT SANDY SIDEWINDER ";

    private static final int NAKLEJEK = 8;
    static final int ZNAK = 0x20;      // bajt 7 = bit 29 liczby u32 @4 (samouczki uzywaja tylko 0-22)

    static boolean oznaczony(byte[] u) {
        return u != null && u.length > 8 && (u[7] & ZNAK) != 0;
    }

    private static TreeMap<String, Integer> katalog(int format) {
        String s = format == 33 ? A33 : format == 36 ? A36 : format == 42 ? A42 : format == 49 ? A49 : format == 52 ? A52 : null;
        if (s == null) return null;
        TreeMap<String, Integer> k = new TreeMap<>();
        for (String a : s.split(" ")) k.put(a.substring(0, a.length() - 1), a.charAt(a.length() - 1) - '0');
        return k;
    }

    /** Rozlozony udsf.sav; null, gdy uklad jest inny niz znany (wtedy niczego nie zmieniamy). */
    private static final class Uklad {
        int format, licznik, dane, naklejki, koniec;
        final TreeMap<String, byte[]> auta = new TreeMap<>();
        final TreeMap<String, byte[]> stck = new TreeMap<>();
        TreeMap<String, Integer> katalog;
    }

    private static String nazwa(byte[] u, int p) {
        int n = 0;
        while (n < 64 && u[p + n] != 0) n++;
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) s.append((char) (u[p + i] & 0xFF));
        return s.toString();
    }

    private static Uklad rozloz(byte[] u) {
        try {
            Uklad r = new Uklad();
            r.format = Statystyki.le(u, 0);
            r.katalog = katalog(r.format);
            if (r.katalog == null) return null;
            r.licznik = r.format == 33 ? 1439 : r.format <= 42 ? 2779 : 2787;
            r.dane = r.format == 33 ? 38 : 94;
            int n = Statystyki.le(u, r.licznik), p = r.licznik + 4;
            if (n < 1 || n > 60) return null;
            for (int i = 0; i < n; i++, p += r.dane + 64) {
                String a = nazwa(u, p + r.dane);
                if (!a.matches("[A-Z0-9_]{2,30}")) return null;
                r.auta.put(a, java.util.Arrays.copyOfRange(u, p, p + r.dane + 64));
            }
            if (r.auta.size() != n) return null;
            r.naklejki = p + (r.format <= 36 ? 64 : 128);
            n = Statystyki.le(u, r.naklejki);
            p = r.naklejki + 4;
            if (n < 0 || n > 5000) return null;
            for (int i = 0; i < n; i++, p += 64) {
                String a = nazwa(u, p);
                if (!a.startsWith("stck_")) return null;
                r.stck.put(a, java.util.Arrays.copyOfRange(u, p, p + 64));
            }
            r.koniec = p;
            return r.stck.size() == n && p <= u.length ? r : null;
        } catch (Throwable e) {
            return null;
        }
    }

    private static TreeSet<String> komplet(String auto, int nr) {
        TreeSet<String> s = new TreeSet<>();
        for (int i = 1; i <= NAKLEJEK; i++) s.add("stck_car0" + nr + "_" + auto.toLowerCase(java.util.Locale.US) + "0" + i);
        return s;
    }

    /** {auta w zapisie, wszystkie auta, odblokowane lakiery, wszystkie lakiery} albo null. */
    static int[] ile(byte[] u) {
        Uklad r = rozloz(u);
        if (r == null) return null;
        int[] w = new int[4];
        for (String a : r.katalog.keySet()) {
            w[1]++;
            if (r.auta.containsKey(a)) w[0]++;
            for (int n = 1; n <= r.katalog.get(a); n++) {
                w[3]++;
                if (r.stck.keySet().containsAll(komplet(a, n))) w[2]++;
            }
        }
        return w;
    }

    private static void u32(byte[] d, int p, int v) {
        for (int k = 0; k < 4; k++) d[p + k] = (byte) (v >>> (8 * k));
    }

    private static byte[] zNazwa(byte[] r, int p, String n) {
        for (int i = 0; i < 64; i++) r[p + i] = i < n.length() ? (byte) n.charAt(i) : 0;
        return r;
    }

    /** Dopisuje brakujace auta i / albo lakiery; to, co gracz juz ma, zostaje bez zmian. null = nieznany uklad. */
    static byte[] dodaj(byte[] u, boolean auta, boolean lakiery) {
        if (!auta && !lakiery) return u;
        Uklad r = rozloz(u);
        if (r == null) return null;
        byte[] wzor = r.auta.containsKey("LIZZIE") ? r.auta.get("LIZZIE") : r.auta.get(r.auta.firstKey());
        for (String a : r.katalog.keySet()) {
            if (auta && !r.auta.containsKey(a)) {
                byte[] n = zNazwa(wzor.clone(), r.dane, a);
                u32(n, 0, 0);       // zwykly lakier
                u32(n, 12, 1);      // poziom auta
                u32(n, r.dane - 4, 0);
                if (r.dane == 94) n[52] = (byte) (POZNIEJSZE.contains(" " + a + " ") ? 1 : 0);
                r.auta.put(a, n);
            }
            for (int nr = 1; lakiery && nr <= r.katalog.get(a); nr++)
                for (String s : komplet(a, nr)) if (!r.stck.containsKey(s)) r.stck.put(s, zNazwa(new byte[64], 0, s));
        }
        return zloz(u, r);
    }

    /** Zapis przenoszony do starszej gry: bez aut, ktorych ta wersja nie zna (1.3.4d ma 4 auta wiecej niz 1.3.0v). */
    static byte[] tylkoZnane(byte[] u) {
        Uklad r = rozloz(u);
        if (r == null || r.katalog.keySet().containsAll(r.auta.keySet())) return u;
        r.auta.keySet().retainAll(r.katalog.keySet());
        if (r.auta.isEmpty()) return u;
        byte[] d = u.clone();
        int ost = r.licznik + 4 + Statystyki.le(u, r.licznik) * (r.dane + 64);      // ostatnie auto gracza
        if (!r.katalog.containsKey(nazwa(d, ost))) zNazwa(d, ost, r.auta.containsKey("TODD") ? "TODD" : r.auta.firstKey());
        return zloz(d, r);
    }

    private static byte[] zloz(byte[] u, Uklad r) {
        ByteArrayOutputStream o = new ByteArrayOutputStream(u.length + 60000);
        byte[] l = new byte[4];
        int stareAuta = Statystyki.le(u, r.licznik), za = r.licznik + 4 + stareAuta * (r.dane + 64);
        o.write(u, 0, r.licznik);
        u32(l, 0, r.auta.size());
        o.write(l, 0, 4);
        for (byte[] b : new ArrayList<>(r.auta.values())) o.write(b, 0, b.length);
        o.write(u, za, r.naklejki - za);
        u32(l, 0, r.stck.size());
        o.write(l, 0, 4);
        for (byte[] b : new ArrayList<>(r.stck.values())) o.write(b, 0, b.length);
        o.write(u, r.koniec, u.length - r.koniec);
        return o.toByteArray();
    }
}
