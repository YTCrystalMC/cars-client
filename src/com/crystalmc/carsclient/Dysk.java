package com.crystalmc.carsclient;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AuthenticatorException;
import android.accounts.OperationCanceledException;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Zapisy na Dysku Google gracza (Drive API v3, dostep drive.file = tylko pliki zrobione przez Cars Client).
 * Folder "Cars Client" / folder na kazda wersje gry / ZIP na kazde wyslanie. Nic nie jest nadpisywane: nowszy zapis = nowy plik
 * z wyzszym numerem; ile starszych kopii zostaje, wybiera gracz (0-10, pole "keep" folderu wersji - wspolne dla jego telefonow).
 * Nadmiarowe i usuniete kopie ida do kosza Dysku (30 dni). Pliki i foldery znajdujemy po wlasnych polach (appProperties), nie po nazwie,
 * wiec gracz moze je przeniesc albo zmienic im nazwe. Wolac tylko w tle.
 */
final class Dysk {
    static final int MAX_KOPII = 10, DOMYSLNIE_KOPII = 5;
    private static final String GOOGLE = "https://www.googleapis.com", FOLDER = "application/vnd.google-apps.folder";
    private static final int MAX_ZIP = 2 * 1024 * 1024;

    private Dysk() {}

    /** Konto odlaczone albo Google odrzucil dostep (trzeba polaczyc jeszcze raz). */
    static final class Odlaczone extends IOException {
        Odlaczone(String s) {
            super(s);
        }
    }

    /** Na koncie Google nie ma juz miejsca. */
    static final class Pelno extends IOException {
        Pelno() {
            super("no space on the Google account");
        }
    }

    /** Wolne miejsce na koncie Google w bajtach, ostatnio sprawdzone; -1 = nie wiadomo albo bez limitu. */
    static long wolne(Context c) {
        return prefs(c).getLong("wolne", -1);
    }

    /** Pyta Google o wolne miejsce (najwyzej kilka razy na otwarcie aplikacji). Blad niczego nie zmienia. */
    static void sprawdzMiejsce(Context c) {
        if (prefs(c).getLong("udawane", -1) >= 0) {      // proba z menu Debug
            prefs(c).edit().putLong("wolne", prefs(c).getLong("udawane", -1)).commit();
            return;
        }
        try {
            JSONObject q = new JSONObject(new String(zadanie(c, "GET", "/drive/v3/about?fields=" + URLEncoder.encode("storageQuota(limit,usage)", "UTF-8"), null, null), "UTF-8")).getJSONObject("storageQuota");
            int przed = Miejsce.poziom(c);
            prefs(c).edit().putLong("wolne", q.has("limit") ? Math.max(0, q.getLong("limit") - q.optLong("usage", 0)) : -1).commit();
            int po = Miejsce.poziom(c);
            if (po != przed) DziennikChmury.dopisz(c, "space on the account: " + (po == Miejsce.PELNO ? "FULL" : po == Miejsce.MALO ? "low, " + (wolne(c) >> 20) + " MB" : "enough"));
        } catch (Exception ignored) {      // blad jest juz w dzienniku
        }
    }

    /** Jeden zapis w chmurze - liczby sa przy pliku, zeby pokazac je bez pobierania. */
    static final class Wpis {
        String id, odcisk, urz;
        long nr, czas;
        Wpis szybszy;       // po wyslaniu: zapis z innego urzadzenia z tym samym numerem, wyslany chwile wczesniej
        boolean naraz;      // zapis z urzadzenia, na ktorym grano w tym samym czasie (przegral z obecnym) - tylko kopia
        final KopiaInfo info = new KopiaInfo();
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("chmura", Context.MODE_PRIVATE);
    }

    /** Adres serwera probnego na komputerze (menu Debug) albo null. */
    static String probny(Context c) {
        return prefs(c).getString("probny", null);
    }

    /** Czy telefon ma teraz jakakolwiek siec (serwer probny jest na kablu USB). */
    @SuppressWarnings("deprecation")
    static boolean siec(Context c) {
        if (probny(c) != null) return true;
        try {
            android.net.NetworkInfo n = ((android.net.ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE)).getActiveNetworkInfo();
            return n != null && n.isConnected();
        } catch (Throwable e) {
            return false;
        }
    }

    static boolean polaczony(Context c) {
        return probny(c) != null || prefs(c).getString("konto", null) != null;
    }

    /** Do raportu: czy polaczone konto jest jeszcze w telefonie (bez podawania adresu). */
    static String kontoJest(Context c) {
        try {
            String k = prefs(c).getString("konto", "");
            for (Account a : AccountManager.get(c).getAccountsByType(TYP)) if (a.name.equalsIgnoreCase(k)) return "yes";
            return Build.VERSION.SDK_INT >= 26 ? "NO" : "?";
        } catch (Throwable e) {
            return "?";
        }
    }

    /** Google odebral dostep albo konto zniknelo z urzadzenia - az do ponownego polaczenia nic nie da sie wyslac. */
    static boolean rozlaczone(Context c) {
        return polaczony(c) && siec(c) && prefs(c).getBoolean("rozlaczone", false);
    }

    private static void rozlaczone(Context c, boolean tak) {
        if (prefs(c).getBoolean("rozlaczone", false) == tak) return;
        prefs(c).edit().putBoolean("rozlaczone", tak).commit();
        DziennikChmury.dopisz(c, tak ? "account lost: Google needs a new sign-in" : "account works again");
    }

    static String konto(Context c) {
        return probny(c) != null ? "Test (PC)" : prefs(c).getString("konto", "");
    }

    // ------------------------------------------------------------------ konto Google
    // Bez bibliotek Google: systemowy wybor konta (AccountManager), klucz dostepu wydaja Uslugi Google Play po podpisie aplikacji
    // (klient "Android" w Google Cloud: nazwa pakietu + SHA-1). Hasla ani klucza nie przechowujemy - tylko nazwe konta.

    private static final String TYP = "com.google", ZAKRES = "oauth2:https://www.googleapis.com/auth/drive.file";

    static boolean saUslugiGoogle(Context c) {
        try {
            return c.getPackageManager().getApplicationInfo("com.google.android.gms", 0).enabled;
        } catch (Throwable e) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    static Intent wyborKonta(Context c) {
        if (Build.VERSION.SDK_INT >= 23) return AccountManager.newChooseAccountIntent(null, null, new String[]{TYP}, null, null, null, null);
        return AccountManager.newChooseAccountIntent(null, null, new String[]{TYP}, true, null, null, null, null);
    }

    /**
     * Po wyborze konta (pierwszy raz albo zmiana): okno zgody Google i sprawdzenie dostepu. W tle; blad = zostaje poprzednie konto.
     * Zapis z chmury poprzedniego konta najpierw idzie na jego Dysk (Chmura.pozegnajKonto), zeby nie trafil na nowe.
     */
    static void polacz(Activity a, String konto) throws Exception {
        SharedPreferences p = prefs(a);
        String poprzednie = p.getString("konto_poprzednie", null), teraz = p.getString("konto", null);
        if (konto.equals(teraz) && !rozlaczone(a)) return;
        Bundle b;
        try {
            b = zgoda(a, konto);
        } catch (AuthenticatorException e) {      // swiezo dodane konto: Uslugi Google bywaja jeszcze niegotowe
            DziennikChmury.dopisz(a, "connect, trying again after: " + DziennikChmury.blad(e));
            Thread.sleep(4000);
            // drugi raz BEZ okna Google: inaczej gracz w kolko potwierdza konto i nigdy nie konczy
            b = AccountManager.get(a).getAuthToken(new Account(konto, TYP), ZAKRES, null, false, null, null).getResult(20, TimeUnit.SECONDS);
            if (b.getString(AccountManager.KEY_AUTHTOKEN) == null) throw e;
        }
        String klucz = b.getString(AccountManager.KEY_AUTHTOKEN);
        if (klucz == null) throw new Odlaczone("no token");
        try {
            zadanie(a, klucz, "GET", "/drive/v3/files?pageSize=1&fields=files(id)", null, null);
        } catch (Odlaczone e) {      // stary klucz z pamieci systemu
            AccountManager.get(a).invalidateAuthToken(TYP, klucz);
            b = zgoda(a, konto);
            zadanie(a, String.valueOf(b.getString(AccountManager.KEY_AUTHTOKEN)), "GET", "/drive/v3/files?pageSize=1&fields=files(id)", null, null);
        }
        if (poprzednie != null && !poprzednie.equals(konto)) Chmura.pozegnajKonto(a, Gra.P134);
        p.edit().putString("konto", konto).putString("konto_poprzednie", konto).remove("wolne").remove("rozlaczone").commit();
        DziennikChmury.dopisz(a, "account connected" + (poprzednie == null ? " (first time)" : poprzednie.equals(konto) ? " (same as before)" : " (another one than before)"));
    }

    /**
     * Klucz dostepu z oknem zgody Google. Na tablecie z Androidem 5 Google po weryfikacji konta wraca bez odpowiedzi i czekalismy bez konca:
     * gdy nasz ekran jest z powrotem na wierzchu 30 s, a odpowiedzi nie ma, przerywamy.
     */
    private static Bundle zgoda(Activity a, String konto) throws Exception {
        android.accounts.AccountManagerFuture<Bundle> f = AccountManager.get(a).getAuthToken(new Account(konto, TYP), ZAKRES, null, a, null, null);
        int cisza = 0;
        while (!f.isDone()) {
            Thread.sleep(500);
            cisza = ChmuraEkran.naWierzchu ? cisza + 1 : 0;
            if (cisza < 60) continue;
            f.cancel(true);
            throw new AuthenticatorException("no answer from Google");
        }
        return f.getResult();
    }

    static void odlacz(Context c) {
        SharedPreferences.Editor e = prefs(c).edit().remove("konto").remove("probny").remove("wolne").remove("rozlaczone");
        if (probny(c) != null) e.putString("konto_poprzednie", "test");      // zapis z serwera probnego nie przejdzie na prawdziwe konto
        e.commit();
        DziennikChmury.dopisz(c, "account disconnected");
    }

    /** Zwykla nazwa tego telefonu, np. "Nokia 8 Sirocco". */
    static String toUrzadzenie(Context c) {
        return Urzadzenie.nazwa(c, Build.MANUFACTURER + " " + Build.MODEL, null).replaceFirst("^HMD Global (?=Nokia)", "");
    }

    private static String token(Context c) throws IOException {
        try {
            return token0(c);
        } catch (IOException e) {
            DziennikChmury.dopisz(c, "Google access: " + DziennikChmury.blad(e));
            throw e;
        }
    }

    private static String token0(Context c) throws IOException {
        if (probny(c) != null) return "test";
        String konto = prefs(c).getString("konto", null);
        if (konto == null) throw new Odlaczone("no account");
        try {
            Bundle b = AccountManager.get(c).getAuthToken(new Account(konto, TYP), ZAKRES, null, false, null, null).getResult(20, TimeUnit.SECONDS);
            String t = b.getString(AccountManager.KEY_AUTHTOKEN);
            if (t == null) throw new Odlaczone("no token");      // KEY_INTENT: Google chce ponownej zgody
            return t;
        } catch (AuthenticatorException e) {                     // konto usuniete z telefonu albo odebrany dostep
            throw new Odlaczone(String.valueOf(e.getMessage()));
        } catch (SecurityException e) {
            throw new Odlaczone(String.valueOf(e.getMessage()));
        } catch (OperationCanceledException e) {                 // minal czas: zwykle brak internetu
            throw new IOException("timeout");
        }
    }

    // ------------------------------------------------------------------ zapisy

    private static final int CZEKAJ_S = 15;

    /**
     * Zapisy jednej wersji gry, najnowszy pierwszy. Od tego zaczyna sie kazda synchronizacja, wiec najwyzej 15 s: przy martwym Wi-Fi
     * telefon probuje po kolei wszystkich adresow Google (8 x 5 s). To samo pytanie, wiec spoznionej odpowiedzi nie trzeba przerywac.
     */
    static List<Wpis> lista(final Context c, final String wersja) throws Exception {
        java.util.concurrent.FutureTask<List<Wpis>> t = new java.util.concurrent.FutureTask<>(new java.util.concurrent.Callable<List<Wpis>>() {
            @Override
            public List<Wpis> call() throws Exception {
                return lista0(c, wersja);
            }
        });
        new Thread(t, "cfal-dysk-lista").start();
        try {
            return t.get(CZEKAJ_S, TimeUnit.SECONDS);
        } catch (java.util.concurrent.ExecutionException e) {
            throw e.getCause() instanceof Exception ? (Exception) e.getCause() : e;
        } catch (java.util.concurrent.TimeoutException e) {
            throw new java.net.SocketTimeoutException("no answer in " + CZEKAJ_S + " s");
        }
    }

    private static List<Wpis> lista0(Context c, String wersja) throws Exception {
        JSONArray f = szukaj(c, "appProperties has { key='cfal' and value='save' } and appProperties has { key='game' and value='" + wersja + "' }");
        ArrayList<Wpis> l = new ArrayList<>();
        for (int i = 0; i < f.length(); i++) {
            Wpis w = wpis(f.getJSONObject(i));
            if (w != null) l.add(w);
        }
        Collections.sort(l, new Comparator<Wpis>() {
            @Override
            public int compare(Wpis a, Wpis b) {
                return a.nr != b.nr ? (a.nr < b.nr ? 1 : -1) : a.czas != b.czas ? (a.czas < b.czas ? 1 : -1) : a.id.compareTo(b.id);
            }
        });
        for (int i = 1; i < l.size() && l.get(0).naraz; i++) if (!l.get(i).naraz) l.add(0, l.remove(i));      // pierwszy = obecny zapis
        return l;
    }

    static byte[] pobierz(Context c, String id) throws Exception {
        return zadanie(c, "GET", "/drive/v3/files/" + id + "?alt=media", null, null);
    }

    /** Nowy zapis z numerem nr; starsze kopie ponad wybrana liczbe znikaja. */
    static Wpis wyslij(Context c, String wersja, long nr, byte[] zip, String odcisk) throws Exception {
        return wyslij(c, wersja, nr, zip, odcisk, false);
    }

    static Wpis wyslij(Context c, String wersja, long nr, byte[] zip, String odcisk, boolean naraz) throws Exception {
        KopiaInfo k = KopiaInfo.odczytaj(zip);
        JSONObject p = new JSONObject();
        p.put("cfal", "save").put("game", wersja).put("nr", String.valueOf(nr)).put("hash", odcisk);
        p.put("level", String.valueOf(k.poziom)).put("coins", String.valueOf(k.monety)).put("gems", String.valueOf(k.diamenty)).put("minutes", String.valueOf(k.minuty));
        p.put("cheats", k.cheaty ? "1" : "0").put("exact", k.czasDokladny ? "1" : "0");
        p.put("device", krotko(toUrzadzenie(c), 100));
        if (naraz) p.put("parallel", "1");
        JSONObject o = new JSONObject();
        o.put("name", "Cars " + wersja + " - level " + Math.max(k.poziom, 1) + " - " + new SimpleDateFormat("yyyy-MM-dd HH.mm", Locale.US).format(new Date()) + (naraz ? " - played at the same time" : "") + ".zip");
        JSONObject folder = folder(c, wersja);
        o.put("mimeType", "application/zip").put("parents", new JSONArray().put(folder.getString("id"))).put("appProperties", p);

        String g = "cfal" + Long.toHexString(System.nanoTime());
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.write(("--" + g + "\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n" + o + "\r\n--" + g + "\r\nContent-Type: application/zip\r\n\r\n").getBytes("UTF-8"));
        b.write(zip);
        b.write(("\r\n--" + g + "--\r\n").getBytes("UTF-8"));
        byte[] r = zadanie(c, "POST", "/upload/drive/v3/files?uploadType=multipart&fields=" + POLA, "multipart/related; boundary=" + g, b.toByteArray());
        Wpis w = wpis(new JSONObject(new String(r, "UTF-8")));
        if (w == null) throw new IOException("bad answer");
        try {
            List<Wpis> l = lista(c, wersja);
            if (!naraz) for (Wpis x : l) if (!x.naraz && x.nr == w.nr && !x.id.equals(w.id) && (x.czas != w.czas ? x.czas < w.czas : x.id.compareTo(w.id) < 0)) w.szybszy = x;
            przytnij(c, l, ile(folder), w.id);
        } catch (Throwable ignored) {      // sprzatanie nie moze zepsuc udanego wyslania
        }
        return w;
    }

    /** Do kosza na Dysku (Google kasuje go po 30 dniach). */
    static void usun(Context c, String id) throws Exception {
        zmien(c, id, new JSONObject().put("trashed", true));
    }

    /** Zapis w chmurze zostaje tylko kopia: gracz wybral postep z innego urzadzenia. */
    static void oznaczNaraz(Context c, String id) throws Exception {
        zmien(c, id, new JSONObject().put("appProperties", new JSONObject().put("parallel", "1")));
    }

    private static void przytnij(Context c, List<Wpis> l, int zostaw, String nie) throws Exception {
        for (Wpis w : nadmiar(l, zostaw)) if (!w.id.equals(nie)) usun(c, w.id);
    }

    /** Kopie ponad limit. "Grano w tym samym czasie" liczone osobno (do 3), zeby zwykle kopie z kazdej gry ich nie wypchnely. */
    static List<Wpis> nadmiar(List<Wpis> l, int zostaw) {
        ArrayList<Wpis> r = new ArrayList<>();
        int zwykle = 0, naraz = 0;
        for (int i = 1; i < l.size(); i++) if (l.get(i).naraz ? ++naraz > Math.min(zostaw, 3) : ++zwykle > zostaw) r.add(l.get(i));
        return r;
    }

    /** Ile starszych kopii (oprocz obecnego zapisu) zostaje na Dysku. */
    static int ileKopii(Context c, String wersja) throws Exception {
        return ile(folder(c, wersja));
    }

    static void ustawIleKopii(Context c, String wersja, int ile) throws Exception {
        zmien(c, folder(c, wersja).getString("id"), new JSONObject().put("appProperties", new JSONObject().put("keep", String.valueOf(ile))));
        przytnij(c, lista(c, wersja), ile, null);
    }

    private static int ile(JSONObject folder) {
        JSONObject p = folder.optJSONObject("appProperties");
        return Math.max(0, Math.min(MAX_KOPII, p == null ? DOMYSLNIE_KOPII : p.optInt("keep", DOMYSLNIE_KOPII)));
    }

    private static void zmien(Context c, String id, JSONObject o) throws Exception {
        zadanie(c, "PATCH", "/drive/v3/files/" + id + "?fields=id", "application/json; charset=UTF-8", o.toString().getBytes("UTF-8"));
    }

    /** Glowny folder i po jednym na kazda wersje gry (takze te, ktore dostana chmure pozniej). */
    static void foldery(Context c) throws Exception {
        for (String p : Gra.naszePakiety()) folder(c, Gra.wersjaOsobna(p) != null ? Gra.wersjaOsobna(p) : Chmura.WERSJA);
    }

    private static final String POLA = "id,createdTime,appProperties";

    private static Wpis wpis(JSONObject o) {
        JSONObject p = o.optJSONObject("appProperties");
        if (p == null) return null;
        Wpis w = new Wpis();
        w.id = o.optString("id", null);
        w.nr = p.optLong("nr", 0);
        w.odcisk = p.optString("hash", "");
        w.urz = p.optString("device", "");
        w.naraz = "1".equals(p.optString("parallel"));
        w.info.poziom = p.optInt("level", -1);
        w.info.monety = p.optInt("coins", -1);
        w.info.diamenty = p.optInt("gems", -1);
        w.info.minuty = p.optInt("minutes", -1);
        w.info.cheaty = "1".equals(p.optString("cheats"));
        w.info.czasDokladny = "1".equals(p.optString("exact"));
        try {
            String s = o.optString("createdTime", "");      // 2026-12-26T16:31:45.123Z
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            w.czas = f.parse(s.substring(0, 19)).getTime();
            if (s.length() >= 23 && s.charAt(19) == '.') w.czas += Integer.parseInt(s.substring(20, 23));
        } catch (Throwable ignored) {
        }
        return w.id == null || w.nr <= 0 ? null : w;
    }

    private static String krotko(String s, int bajtow) throws Exception {       // Google: pole + wartosc do 124 bajtow
        while (s.getBytes("UTF-8").length > bajtow) s = s.substring(0, s.length() - 1);
        return s;
    }

    // ------------------------------------------------------------------ foldery

    /** Folder wersji gry (id, appProperties); gdy go nie ma - powstaje razem z glownym. */
    private static JSONObject folder(Context c, String co) throws Exception {
        JSONArray f = szukaj(c, "mimeType='" + FOLDER + "' and appProperties has { key='cfal' and value='folder' } and appProperties has { key='game' and value='" + co + "' }");
        if (f.length() > 0) return f.getJSONObject(0);
        boolean glowny = co.equals("main");
        String nazwa = glowny ? "Cars Client" : "Cars " + co, rodzic = glowny ? null : folder(c, "main").getString("id");
        JSONObject o = new JSONObject().put("name", nazwa).put("mimeType", FOLDER)
                .put("appProperties", new JSONObject().put("cfal", "folder").put("game", co));
        if (rodzic != null) o.put("parents", new JSONArray().put(rodzic));
        return new JSONObject(new String(zadanie(c, "POST", "/drive/v3/files?fields=id", "application/json; charset=UTF-8", o.toString().getBytes("UTF-8")), "UTF-8"));
    }

    // ------------------------------------------------------------------ siec

    private static JSONArray szukaj(Context c, String q) throws Exception {
        byte[] r = zadanie(c, "GET", "/drive/v3/files?spaces=drive&pageSize=100&orderBy=" + URLEncoder.encode("createdTime desc", "UTF-8")
                + "&fields=" + URLEncoder.encode("files(" + POLA + ")", "UTF-8") + "&q=" + URLEncoder.encode("trashed=false and " + q, "UTF-8"), null, null);
        return new JSONObject(new String(r, "UTF-8")).getJSONArray("files");
    }

    private static byte[] zadanie(Context c, String metoda, String sciezka, String typ, byte[] dane) throws Exception {
        try {
            if (!siec(c)) throw new IOException("offline");      // przed pytaniem o klucz: bez sieci Google tez umie odmowic
            byte[] w = zadanie1(c, metoda, sciezka, typ, dane);
            rozlaczone(c, false);
            return w;
        } catch (Odlaczone e) {
            if (prefs(c).getString("konto", null) != null) {
                if (!siec(c)) throw new IOException("offline");
                rozlaczone(c, true);
            }
            throw e;
        }
    }

    private static byte[] zadanie1(Context c, String metoda, String sciezka, String typ, byte[] dane) throws Exception {
        String t = token(c);
        try {
            try {
                return zadanie(c, t, metoda, sciezka, typ, dane);
            } catch (IOException e) {       // zerwane stare polaczenie: PATCH mozna powtorzyc bez szkody (POST z zapisem zrobilby dwie kopie)
                android.util.Log.w("Dysk", metoda + ": " + e);
                if (e instanceof Odlaczone || !metoda.equals("PATCH")) throw e;
                return zadanie(c, t, metoda, sciezka, typ, dane);
            }
        } catch (Odlaczone e) {
            if (probny(c) != null) throw e;
            AccountManager.get(c).invalidateAuthToken(TYP, t);      // klucz dziala godzine: raz bierzemy nowy
            return zadanie(c, token(c), metoda, sciezka, typ, dane);
        }
    }

    /** Kazde nieudane (i kazde powolne) zapytanie zostaje w dzienniku do raportu - bez adresow i identyfikatorow. */
    private static byte[] zadanie(Context c, String klucz, String metoda, String sciezka, String typ, byte[] dane) throws Exception {
        long od = android.os.SystemClock.elapsedRealtime();
        String co = metoda.equals("PATCH") ? "change file" : metoda.equals("POST") ? sciezka.startsWith("/upload") ? "send save" : "make folder" : sciezka.contains("alt=media") ? "get save" : sciezka.contains("/about") ? "space" : "list";
        try {
            byte[] w = zadanie0(c, klucz, metoda, sciezka, typ, dane);
            long ms = android.os.SystemClock.elapsedRealtime() - od;
            if (ms > 4000) DziennikChmury.dopisz(c, "Drive slow: " + co + ", " + ms + " ms");
            return w;
        } catch (Exception e) {
            DziennikChmury.dopisz(c, "Drive failed: " + co + ", " + (android.os.SystemClock.elapsedRealtime() - od) + " ms, " + DziennikChmury.blad(e));
            throw e;
        }
    }

    private static byte[] zadanie0(Context c, String klucz, String metoda, String sciezka, String typ, byte[] dane) throws Exception {
        String p = probny(c);
        if (sciezka.startsWith("/upload") && prefs(c).getLong("udawane", -1) == 0) throw new Pelno();
        HttpURLConnection h = (HttpURLConnection) new URL((p != null ? p : GOOGLE) + sciezka).openConnection();
        try {
            h.setConnectTimeout(5000);
            h.setReadTimeout(15000);
            h.setUseCaches(false);
            boolean patch = metoda.equals("PATCH");      // HttpURLConnection nie zna PATCH; Google przyjmuje go w naglowku
            h.setRequestMethod(patch ? "POST" : metoda);
            if (patch) h.setRequestProperty("X-HTTP-Method-Override", "PATCH");
            h.setRequestProperty("Authorization", "Bearer " + klucz);
            if (dane != null) {
                h.setDoOutput(true);
                h.setRequestProperty("Content-Type", typ);
                h.setFixedLengthStreamingMode(dane.length);
                OutputStream o = h.getOutputStream();
                o.write(dane);
                o.close();
            }
            int kod = h.getResponseCode();
            InputStream in = kod >= 400 ? h.getErrorStream() : h.getInputStream();
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            if (in != null) {
                byte[] t = new byte[16384];
                int n;
                while ((n = in.read(t)) > 0) {
                    b.write(t, 0, n);
                    if (b.size() > MAX_ZIP) throw new IOException("too big");
                }
                in.close();
            }
            if (kod == 401) throw new Odlaczone("HTTP 401");
            if (kod == 403 && b.toString("UTF-8").contains("storageQuotaExceeded")) {
                prefs(c).edit().putLong("wolne", 0).commit();
                throw new Pelno();
            }
            if (kod >= 400) throw new IOException("HTTP " + kod + " " + krotko(b.toString("UTF-8"), 300));
            return b.toByteArray();
        } finally {
            h.disconnect();
        }
    }
}
