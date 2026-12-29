package com.crystalmc.carsclient;

import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.zip.InflaterInputStream;

/**
 * Zapis nowej gry (poziom 1, przed samouczkiem) dla Cheatow, gdy gra nie byla jeszcze uruchomiona (prosba uzytkownika 24.12.2026).
 * Plik wygenerowany: narzedzia/zrob_start_zapisy.py - nie edytowac recznie. To udsf.sav, ktory gra sama tworzy na ekranie wyboru jezyka
 * (nie ma w nim danych gracza ani telefonu); klucz szyfrowania losujemy na tym telefonie, reszte plikow gra dorabia sama.
 */
final class ZapisStartowy {
    private ZapisStartowy() {}

    /** wersja, miejsce czasu utworzenia (u32, -1 = brak), zlib + base64. */
    private static final String[][] DANE = {
            {"1.3.4d", "-1", "eNozYUACRlCaEYhZgZiJQQYqsvb6J2ZklQzB7FClTAw0AClIGOwaQhgE/AIiXEGuEeCCiHEyjGzANKpmVM2omlE1o2pG1YyqGVUzwtTAAHLDFdZeJEo/EwMvlLURvfkbo8YKMQ/c+PTxjIrydGUQnHDjkIICUOEB4z7FOVvtBGCq434Jg+UWGPUpasb0HwKxObgMBBcA6ZC7IoJkuk4YytqE03Vg0tc5MNTV1Y+Bzq7jIc51wY5B7q4M5LuOYt9RKXQIAUbSEy5O8B8IGHHKcuB1gghU/2AGsIDyTQ7NhOGXu2RWMzCAMCRq1tw6qHAHiFXuGQiiq/3h5r3R6hhMPSSK5nSxKNwBYgZkSxDgw35YwAIA2I1DvQ=="},
            {"1.3.0v", "-1", "eNozZEACFVCaEYhZgZgJzAIB1sN/mJFVJryCKWVioAFIQcJgNxDCIOAXEOEKco0AF0SMk2FkA6ZRNaNqRtWMqhlVM6pmVM2omhGmBgaQG66w9iJR+hGK0Ju/DDFqrBDzwI1PH8+oKE9Xhv0NObt3KAAVvrgYtSuEw3gfTPUFpYYbILkTF6J2acb0HwKxeaxY9k8AqZ/wch/NXAcmfZ0DQ11d/RgGp+uCHYPcXRnIdx3FvqNS6BACjKQnXJzgPxAw4pRlwesEEaj+wQxgAeWbHJoJw4QSG7FqGZAtAQADfUP0"},
            {"1.2.2b", "3521", "eNrTYoCCDmEGBiMomxGIWYGYCcwCgS1bfjMzIINgdqhSJgYagBQkDHYDIQwCfgERriDXCHBBxDgZRjZgGlUzqmZUzaiaUTWjakbVjKoZYWqQG6ywdiJRrVU8zd4YNVaIeWAVPp5RUZ6uDFtrBMJ3gdrDP8QF9z95ILnviY37VhYJwf0sQLEzQDkRL5H9DRN+btUQArLtbPehW0h114FJX+fAUFdXP4bB6bpgxyB3VwbyXUep70L8XVwYqBA6hAAj8QkWSRMjVuH/QIAuUzlTNxvCYsHrBBGofmoCmMd8k0MzYZhQriVWLQMA/LbQBg=="},
            {"1.1.0g", "3457", "eNpTYYCCDmEGBiMomxGIWYGYCcwCAbtLv5gZkEEwO1QpEwMNQAoSBruBEAYBv4AIV5BrBLggYpwMIxswjaoZVTOqZlTNqJpRNaNqRtWMMDXIDVZYO5Go1iqeZm+MGivEPLAKH8+oKE9Xhr1bPM9v27L9xD5Qm/jAy9P7LtzN2g+yycFIcyeD2M+9MN0vDDR3gsQVDIHisyW208x1YNLXOTDU1dWPYXC6LtgxyN2VgXzXUct3hAAj8QkOSRMjVuH/QIAuYz9TNxvCYsVpGgC0D2kv"},
            {"1.0.1g", "1921", "eNpTZIAC3sb1u3y/rd3F+2HtLl0gXgvE+aEHjEB8EGYgFaQgYQZGIjAI+AVEuDIBaQFWBgaQK3Q/QmwfxaN4FI/ikYaZkQpU5HKSgeHDfgZQ8QyTYPDxjIrydGXY18Cev4/Bsn5by6pnO9iB4mD+8oa9dzYabQKp+752osCC9zEHWi5sfMaQNXG3M1DslFjFM4K2gIGvc2Coq6sfA21tCXYMcndlIN8WarkSGSDXgTA2I666jxG7zH8gQJd5P0M3G8JiwmUaAPaGk1k="}
    };

    private static String losowe() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        return Base64.encodeToString(b, Base64.NO_WRAP);
    }

    // Oficjalna.kluczDla() przy imporcie dopisze formy dla pozostalych wersji gry
    private static byte[] sharing(String klucz, long teraz) throws Exception {
        String s = "{\"data\":\"" + klucz + "\",\"gen\":2,\"password\":\"" + losowe() + "\",\"pck_name\":\"ANMP.GloftCAHM\",\"time\":\"" + teraz + "\",\"ver\":2}\n";
        return new org.json.JSONObject().put("ANMP.GloftCAHM_GAIA_ENC_KEY_GLUID", s).toString().getBytes("UTF-8");
    }

    /** ZIP jak z eksportu gry albo null, gdy nie znamy tej wersji. */
    static byte[] zip(String wersja) {
        for (String[] w : DANE) {
            if (!w[0].equals(wersja)) continue;
            try {
                InflaterInputStream we = new InflaterInputStream(new java.io.ByteArrayInputStream(Base64.decode(w[2], Base64.DEFAULT)));
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                for (int n; (n = we.read(buf)) > 0; ) o.write(buf, 0, n);
                byte[] d = o.toByteArray();
                long teraz = System.currentTimeMillis() / 1000;
                int m = Integer.parseInt(w[1]);
                for (int i = 0; m >= 0 && i < 4; i++) d[m + i] = (byte) (teraz >>> (8 * i));

                String klucz = losowe();
                LinkedHashMap<String, byte[]> p = new LinkedHashMap<>();
                p.put("gameloft_sharing.json", sharing(klucz, teraz));
                p.put("udsf.sav", Statystyki.zaszyfruj(d, Base64.decode(klucz, Base64.DEFAULT), new byte[]{1, 0, 0, 0}));
                return ZapisDla130.spakujZip(p);
            } catch (Throwable e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Miasto zaraz po samouczku (res/raw/miasto_*.zip, narzedzia/zrob_miasto_zapisy.py). Uzywane, gdy ktos odblokowuje auta przed samouczkiem:
     * tam gra bierze "ostatnie auto" jako startowe i samouczek sie psuje (uwaga uzytkownika 25.12.2026). null = nieznana wersja.
     */
    static byte[] miasto(android.content.Context c, String wersja, byte[] zGry) throws Exception {
        int id = "1.3.4d".equals(wersja) ? R.raw.miasto_134 : "1.3.0v".equals(wersja) ? R.raw.miasto_130 : "1.2.2b".equals(wersja) ? R.raw.miasto_122
                : "1.1.0g".equals(wersja) ? R.raw.miasto_110 : "1.0.1g".equals(wersja) ? R.raw.miasto_101 : 0;
        if (id == 0) return null;
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        java.io.InputStream we = c.getResources().openRawResource(id);
        byte[] buf = new byte[4096];
        for (int n; (n = we.read(buf)) > 0; ) o.write(buf, 0, n);
        we.close();
        LinkedHashMap<String, byte[]> wzor = ZapisDla130.rozpakuj(o.toByteArray()), p = new LinkedHashMap<>();
        org.json.JSONObject nowe = new org.json.JSONObject(new String(wzor.get("UserDefaults.json"), "UTF-8")), ust = new org.json.JSONObject();
        int czas = nowe.optInt("czas", -1);
        nowe.remove("czas");
        // jezyk, wiek i inne ustawienia, ktore gracz juz podal, zostaja; sumy MD5 starych plikow nie
        if (zGry != null) for (java.util.Map.Entry<String, byte[]> e : ZapisDla130.rozpakuj(zGry).entrySet())
            if (ZapisDla130.nazwa(e.getKey()).equals("UserDefaults.json")) ust = new org.json.JSONObject(new String(e.getValue(), "UTF-8"));
        for (java.util.Iterator<String> it = ust.keys(); it.hasNext(); ) if (it.next().startsWith("MD5_")) it.remove();
        for (java.util.Iterator<String> it = nowe.keys(); it.hasNext(); ) {
            String k = it.next();
            if (!k.equals("first_launch_msgs_shown") || !ust.has(k)) ust.put(k, nowe.get(k));
        }
        long teraz = System.currentTimeMillis() / 1000;
        String klucz = losowe();
        p.put("gameloft_sharing.json", sharing(klucz, teraz));
        for (java.util.Map.Entry<String, byte[]> e : wzor.entrySet()) {
            byte[] d = e.getValue();
            if (!e.getKey().endsWith(".sav")) continue;
            if (e.getKey().equals("udsf.sav")) for (int i = 0; czas >= 0 && i < 4; i++) d[czas + i] = (byte) (teraz >>> (8 * i));
            p.put(e.getKey(), Statystyki.zaszyfruj(d, Base64.decode(klucz, Base64.DEFAULT), new byte[]{1, 0, 0, 0}));
        }
        p.put("UserDefaults.json", ust.toString().getBytes("UTF-8"));
        return ZapisDla130.spakujZip(p);
    }
}
