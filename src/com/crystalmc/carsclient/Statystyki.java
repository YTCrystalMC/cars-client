package com.crystalmc.carsclient;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.util.zip.Inflater;

/**
 * Poziom, monety i diamenty z zapisu gry (udsf.sav).
 * Gra (LATKA 12b, dostawca wersja 4, metoda "statystyki") podaje zaszyfrowany udsf.sav i klucz z bazy gameloft_sharing
 * (ANMP.GloftCAHM_GAIA_ENC_KEY_GLUID = JSON, pole "data" = base64 z 16 bajtami klucza).
 * Plik: naglowek 3 x u32 (u32@8 = dlugosc), od bajtu 12 dane XXTEA (delta 0x9e3779b9, klucz 4 x u32 LE), potem zlib.
 * Po rozpakowaniu: u32@0 wersja (52), u32@4 stala (nie monety!), u32@9 monety, u32@13 diamenty, u32@21 poziom.
 * Sprawdzone na 3 zapisach (moto g32, CMF, tablet) - zgodne z gra.
 */
final class Statystyki {
    static int poziom = -1, monety = -1, diamenty = -1;
    static long czas = 0;
    static boolean cheaty = false;      // zapis zmieniony cheatami

    private static SharedPreferences prefs(Context c) {
        return Gra.ustawieniaAplikacji(c);
    }

    static void wczytaj(Context c) {
        SharedPreferences p = prefs(c);
        poziom = p.getInt(Gra.klucz("stat_poziom"), -1);
        monety = p.getInt(Gra.klucz("stat_monety"), -1);
        diamenty = p.getInt(Gra.klucz("stat_diamenty"), -1);
        czas = p.getLong(Gra.klucz("stat_czas"), 0);
        cheaty = p.getBoolean(Gra.klucz("stat_cheaty"), false);
    }

    static boolean sa() {
        return poziom > 0;
    }

    /** Pobiera swieze dane z gry w tle (bez budzenia gry). Gdy cos sie zmienilo - potem.run() w watku UI. */
    static void odswiez(final Activity a, final Runnable potem) {
        final Context c = a.getApplicationContext();
        if (Gra.stan(c) != Gra.OK) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean zmiana = false;
                try {
                    final String pakiet = Gra.PAKIET;
                    Bundle b = Gra.wywolaj(c, "statystyki", null);
                    if (!pakiet.equals(Gra.PAKIET)) return;   // w miedzyczasie wybrano inna wersje gry
                    if (b != null && b.getBoolean("ok")) {
                        int latka = b.getInt("latka", 0);
                        if (latka != prefs(c).getInt(Gra.klucz("latka"), 0)) {
                            prefs(c).edit().putInt(Gra.klucz("latka"), latka).apply();
                            zmiana = true;
                        }
                        byte[] u = b.getByteArray("udsf");
                        String k = b.getString("klucz");
                        int[] w = null;
                        boolean ch = false;
                        try {
                            if (u != null && k != null) {
                                byte[] d = odszyfruj(u, klucz(k));
                                w = liczby(d);
                                ch = Odblokuj.oznaczony(d);
                            }
                        } catch (Throwable ignored) {
                        }
                        if (w == null && b.containsKey("latka") && poziom > 0) {
                            // zapisu nie da sie odczytac - nie pokazuj starych, nieaktualnych liczb
                            poziom = monety = diamenty = -1;
                            prefs(c).edit().remove(Gra.klucz("stat_poziom")).remove(Gra.klucz("stat_monety")).remove(Gra.klucz("stat_diamenty")).apply();
                            zmiana = true;
                        }
                        if (w != null) {
                            if (w[0] != poziom || w[1] != monety || w[2] != diamenty || ch != cheaty) {
                                cheaty = ch;
                                poziom = w[0];
                                monety = w[1];
                                diamenty = w[2];
                                czas = System.currentTimeMillis();
                                prefs(c).edit().putInt(Gra.klucz("stat_poziom"), poziom).putInt(Gra.klucz("stat_monety"), monety)
                                        .putInt(Gra.klucz("stat_diamenty"), diamenty).putBoolean(Gra.klucz("stat_cheaty"), ch).putLong(Gra.klucz("stat_czas"), czas).apply();
                                zmiana = true;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                if (zmiana && potem != null) {
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!a.isFinishing()) potem.run();
                        }
                    });
                }
            }
        }, "cfal-statystyki").start();
    }

    /** Numery latek pozostalych zainstalowanych gier (wgrane z pliku pokazywaly stary "Ver."). Pyta tylko po zmianie gry. */
    static void odswiezNumery(final Activity a, final Runnable potem) {
        final Context c = a.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean zmiana = false;
                for (String p : new String[]{Gra.P134, Gra.P101, Gra.P110, Gra.P122, Gra.P130}) {
                    try {
                        long czas = c.getPackageManager().getPackageInfo(p, 0).lastUpdateTime;
                        if (czas == prefs(c).getLong(Gra.klucz("latka_czas", p), 0)) continue;
                        Bundle b = Gra.zapytaj(c, p, "info", null);
                        if (b == null || !b.getBoolean("ok")) continue;
                        int latka = b.getInt("latka", 0);
                        zmiana |= latka != prefs(c).getInt(Gra.klucz("latka", p), 0);
                        prefs(c).edit().putInt(Gra.klucz("latka", p), latka).putLong(Gra.klucz("latka_czas", p), czas).apply();
                    } catch (Throwable ignored) {      // nie ma tej gry albo oficjalna
                    }
                }
                if (!zmiana) return;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!a.isFinishing()) potem.run();
                    }
                });
            }
        }, "cfal-numery").start();
    }

    /** {poziom, monety, diamenty} albo null. */
    static int[] odczytaj(byte[] plik, String kluczJson) throws Exception {
        return liczby(odszyfruj(plik, klucz(kluczJson)));
    }

    /** 16 bajtow klucza z wartosci GAIA_ENC_KEY_GLUID (JSON, pole "data"). */
    static byte[] klucz(String kluczJson) throws Exception {
        return Base64.decode(new org.json.JSONObject(kluczJson).getString("data"), Base64.DEFAULT);
    }

    /** Odszyfrowany i rozpakowany plik zapisu albo null (zly klucz = wyjatek z Inflatera). */
    static byte[] odszyfruj(byte[] plik, byte[] kb) throws Exception {
        if (plik == null || kb.length < 16 || plik.length < 20) return null;
        int[] k = new int[4];
        for (int i = 0; i < 4; i++) k[i] = le(kb, i * 4);
        int n = le(plik, 8) / 4 * 4;
        if (n < 8 || 12 + n > plik.length) return null;
        int[] v = new int[n / 4];
        for (int i = 0; i < v.length; i++) v[i] = le(plik, 12 + i * 4);
        xxtea(v, k);
        byte[] d = new byte[n];
        for (int i = 0; i < v.length; i++) {
            d[i * 4] = (byte) v[i];
            d[i * 4 + 1] = (byte) (v[i] >>> 8);
            d[i * 4 + 2] = (byte) (v[i] >>> 16);
            d[i * 4 + 3] = (byte) (v[i] >>> 24);
        }
        Inflater inf = new Inflater();
        inf.setInput(d);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        try {
            while (!inf.finished() && o.size() < 2 * 1024 * 1024) {
                int r = inf.inflate(buf);
                if (r == 0 && (inf.needsInput() || inf.needsDictionary())) break;
                o.write(buf, 0, r);
            }
        } finally {
            inf.end();
        }
        return o.toByteArray();
    }

    /** {poziom, monety, diamenty} z odszyfrowanego udsf.sav albo null. */
    static int[] liczby(byte[] u) {
        if (u == null || u.length < 25) return null;
        int monety = le(u, 9), diamenty = le(u, 13), poziom = le(u, 21);
        if (le(u, 0) <= 33) {     // 1.0.1g: liczby zapisane jako rotl(v, 5) ^ 0xBAADF00D
            monety = Integer.rotateRight(monety ^ 0xBAADF00D, 5);
            diamenty = Integer.rotateRight(diamenty ^ 0xBAADF00D, 5);
            poziom = Integer.rotateRight(poziom ^ 0xBAADF00D, 5);
        }
        if (poziom < 1 || poziom > 1000 || monety < 0 || diamenty < 0) return null;
        return new int[]{poziom, monety, diamenty};
    }

    /** Paliwo (udsf.sav u32@25; 1.0.1g zakodowane jak monety) albo -1. */
    static int paliwo(byte[] u) {
        if (u == null || u.length < 29) return -1;
        int p = le(u, 25);
        if (le(u, 0) <= 33) p = Integer.rotateRight(p ^ 0xBAADF00D, 5);
        return p >= 0 && p < 1000000000 ? p : -1;
    }

    static int le(byte[] b, int o) {
        return (b[o] & 0xFF) | (b[o + 1] & 0xFF) << 8 | (b[o + 2] & 0xFF) << 16 | (b[o + 3] & 0xFF) << 24;
    }

    /** XXTEA - odszyfrowanie w miejscu. */
    private static void xxtea(int[] v, int[] k) {
        final int delta = 0x9e3779b9;
        int n = v.length;
        int rundy = 6 + 52 / n;
        int suma = rundy * delta;
        int y = v[0], z;
        while (suma != 0) {
            int e = (suma >>> 2) & 3;
            for (int p = n - 1; p >= 0; p--) {
                z = v[p > 0 ? p - 1 : n - 1];
                int mx = (((z >>> 5) ^ (y << 2)) + ((y >>> 3) ^ (z << 4))) ^ ((suma ^ y) + (k[(p & 3) ^ e] ^ z));
                v[p] -= mx;
                y = v[p];
            }
            suma -= delta;
        }
    }

    /** Odwrotnosc odszyfruj(): naglowek 3 x u32 (dane, zlib z CRC32, dopelnione do 4) + XXTEA + koncowka pliku. */
    static byte[] zaszyfruj(byte[] dane, byte[] kb, byte[] koniec) {
        byte[] c = ZapisDla130.spakuj(dane);
        int w = (c.length + 3) / 4;
        int[] k = new int[4], v = new int[w];
        for (int i = 0; i < 4; i++) k[i] = le(kb, i * 4);
        byte[] d = java.util.Arrays.copyOf(c, w * 4);
        for (int i = 0; i < w; i++) v[i] = le(d, i * 4);
        int suma = 0, z = v[w - 1];
        for (int r = 6 + 52 / w; r > 0; r--) {
            suma += 0x9e3779b9;
            int e = (suma >>> 2) & 3;
            for (int p = 0; p < w; p++) {
                int y = v[p + 1 < w ? p + 1 : 0];
                v[p] += (((z >>> 5) ^ (y << 2)) + ((y >>> 3) ^ (z << 4))) ^ ((suma ^ y) + (k[(p & 3) ^ e] ^ z));
                z = v[p];
            }
        }
        java.nio.ByteBuffer b = java.nio.ByteBuffer.allocate(12 + w * 4 + koniec.length).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        b.putInt(dane.length).putInt(c.length).putInt(w * 4);
        for (int x : v) b.putInt(x);
        return b.put(koniec).array();
    }
}
