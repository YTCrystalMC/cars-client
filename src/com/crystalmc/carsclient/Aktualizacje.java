package com.crystalmc.carsclient;

import android.app.Activity;
import android.content.Context;

/**
 * Aktualizacje Cars Client z GitHub Releases (repozytorium YTCrystalMC/cars-client, 14.12.2026).
 * Wydanie: tag = wersja (np. "1.0.1" albo "v1.0.1"), opis = lista zmian (linie zaczynajace sie od "-", "*" lub "•"),
 * zalacznik = plik .apk podpisany kluczem CrystalMC (inny podpis - Android odmowi aktualizacji).
 * Pliki gier sa osobno, na Cloudflare R2 (Pobieranie.R2).
 */
final class Aktualizacje {
    static final String REPO = "YTCrystalMC/cars-client";
    static final String API = "https://api.github.com/repos/" + REPO + "/releases/latest";
    static final String[] ZRODLA = {"GitHub · Cars Client", "Cloudflare R2 · Cars"};
    static final String[] LINKI = {API, Pobieranie.R2};

    static boolean czeka(Context c) {
        return Gra.ustawieniaAplikacji(c).getBoolean("akt_czeka", false);
    }

    static long ostatnieSprawdzenie(Context c) {
        return Gra.ustawieniaAplikacji(c).getLong("akt_czas", 0);
    }

    static boolean zrodlaUstawione() {
        for (String l : LINKI) if (l.length() > 0) return true;
        return false;
    }

    /** Wynik zapytania do GitHuba: null = brak nowszej wersji. */
    static final class Wydanie {
        String wersja, data, adres, sha256 = "";
        long rozmiar;
        String[] zmiany;
    }

    /** Porownanie wersji "1.0.2" > "1.0" (litery i "v" pomijane). */
    static int porownaj(String x, String y) {
        String[] a = x.replaceAll("[^0-9.]", "").split("\\."), b = y.replaceAll("[^0-9.]", "").split("\\.");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int p = i < a.length && a[i].length() > 0 ? Integer.parseInt(a[i]) : 0;
            int q = i < b.length && b[i].length() > 0 ? Integer.parseInt(b[i]) : 0;
            if (p != q) return p < q ? -1 : 1;
        }
        return 0;
    }

    /** Zapytanie do GitHuba (poza watkiem UI). */
    static Wydanie nowsze(Context c) throws Exception {
        String s = Pobieranie.tekst(API);
        if (s == null) return null;                     // brak wydan
        org.json.JSONObject o = new org.json.JSONObject(s);
        String tag = o.optString("tag_name");
        if (tag.length() == 0 || porownaj(tag, wersjaAplikacji(c)) <= 0) return null;
        org.json.JSONArray z = o.optJSONArray("assets");
        Wydanie w = new Wydanie();
        for (int i = 0; z != null && i < z.length(); i++) {
            org.json.JSONObject x = z.getJSONObject(i);
            if (!x.optString("name").toLowerCase(java.util.Locale.ROOT).endsWith(".apk")) continue;
            w.adres = x.optString("browser_download_url");
            w.rozmiar = x.optLong("size");
            String d = x.optString("digest");               // GitHub: "sha256:..."
            if (d.startsWith("sha256:")) w.sha256 = d.substring(7);
            break;
        }
        if (w.adres == null) return null;
        w.wersja = tag.startsWith("v") ? tag.substring(1) : tag;
        String data = o.optString("published_at");
        w.data = data.length() >= 10 ? data.substring(0, 10) : data;
        java.util.ArrayList<String> zm = new java.util.ArrayList<>();
        for (String l : o.optString("body").split("\\r?\\n")) {
            String t = l.trim();
            if (t.startsWith("-") || t.startsWith("*") || t.startsWith("•")) zm.add(t.substring(1).trim());
        }
        if (zm.isEmpty()) zm.add(o.optString("name", w.wersja));
        w.zmiany = zm.toArray(new String[0]);
        return w;
    }

    /** "Sprawdz teraz" (pokazuje tez wersje oznaczona "Ignoruj"). */
    static void sprawdz(final Activity a) {
        Gra.ustawieniaAplikacji(a).edit().putLong("akt_czas", System.currentTimeMillis()).apply();
        final android.app.AlertDialog czekaj = Ui.czekaj(a, null);
        new Thread(new Runnable() {
            @Override
            public void run() {
                Wydanie w = null;
                String blad = null;
                try {
                    w = nowsze(a);
                } catch (Throwable e) {
                    blad = String.valueOf(e.getMessage());
                }
                final Wydanie ww = w;
                final String b = blad;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        Gra.ustawieniaAplikacji(a).edit().putBoolean("akt_czeka", ww != null).apply();
                        if (b != null) Ui.info(a, String.format(Teksty.t(Gra.jezyk, "dl_error"), b));
                        else if (ww == null) Ui.komunikat(a, Teksty.t(Gra.jezyk, "up_to_date"));
                        else pokaz(a, ww);
                    }
                });
            }
        }).start();
    }

    /** Przy uruchomieniu Clienta (ustawienie "akt_auto"): nowa wersja -> od razu okno (chyba ze "Ignoruj te wersje"). */
    static void przyStarcie(final Activity a) {
        if (!Gra.ustawieniaAplikacji(a).getBoolean("akt_auto", true)) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final Wydanie w;
                try {
                    w = nowsze(a);
                } catch (Throwable e) {
                    return;     // bez internetu - cicho
                }
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        android.content.SharedPreferences p = Gra.ustawieniaAplikacji(a);
                        p.edit().putLong("akt_czas", System.currentTimeMillis()).putBoolean("akt_czeka", w != null).apply();
                        if (w == null || a.isFinishing() || w.wersja.equals(p.getString("akt_ignoruj", ""))) return;
                        pokaz(a, w);
                    }
                });
            }
        }).start();
    }

    static void pokaz(final Activity a, final Wydanie w) {
        OknoPobierania o = new OknoPobierania();
        o.tytul = Teksty.t(Gra.jezyk, "update_title");
        o.stara = "Cars Client " + wersjaAplikacji(a);
        o.nowa = w.wersja;
        o.zmiany = w.zmiany;
        o.rozmiar = String.format(java.util.Locale.ROOT, "%.1f MB", w.rozmiar / 1048576.0);
        o.data = w.data;
        Pobieranie.Zadanie z = new Pobieranie.Zadanie();
        z.adres = w.adres;
        z.nazwa = "Cars_Client_" + w.wersja + ".apk";
        z.rozmiar = w.rozmiar;
        z.sha256 = w.sha256;
        z.pakiet = a.getPackageName();
        o.zadanie = z;
        o.ignoruj = new Runnable() {
            @Override
            public void run() {
                Gra.ustawieniaAplikacji(a).edit().putString("akt_ignoruj", w.wersja).apply();
            }
        };
        o.pokaz(a);
    }

    static String wersjaAplikacji(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Throwable e) {
            return "1.0";
        }
    }
}
