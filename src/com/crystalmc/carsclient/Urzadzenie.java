package com.crystalmc.carsclient;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

import java.util.Locale;

/** Zwykla nazwa telefonu ("Samsung Galaxy S23") zamiast kodu ("samsung SM-S911B"). Nie da sie ustalic = zostaje kod. */
final class Urzadzenie {
    private Urzadzenie() {}

    private static String tu;

    /** Nazwa handlowa tego telefonu albo null. */
    static synchronized String nazwaTu(Context c) {
        if (tu == null) tu = szukaj(c);
        return tu.length() > 0 ? tu : null;
    }

    private static String szukaj(Context c) {
        for (String k : new String[]{"ro.product.marketname", "ro.product.odm.marketname", "ro.product.vendor.marketname",
                "ro.vendor.oplus.market.enname", "ro.vendor.oplus.market.name", "ro.config.marketing_name", "ro.vivo.market.name"}) {
            String v = wlasciwosc(k);
            if (dobra(v)) return zMarka(v);
        }
        String v = tabela(Build.MANUFACTURER + " " + Build.MODEL);
        if (v != null) return v;
        for (String k : new String[]{"default_device_name", "device_name"}) {
            try {
                v = Settings.Global.getString(c.getContentResolver(), k);
            } catch (Throwable e) {
                v = null;
            }
            // nazwa wpisana przez uzytkownika ("Jan's S23") moglaby zdradzic imie w udostepnionym ZIP-ie
            if (dobra(v) && !v.contains("'") && !v.contains("’") && !v.contains("(")) return zMarka(v);
        }
        return "";
    }

    private static boolean dobra(String v) {
        return v != null && v.trim().length() > 2 && v.length() < 60 && !v.trim().equalsIgnoreCase(Build.MODEL);
    }

    private static String zMarka(String v) {
        v = v.trim();
        String m = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.trim();
        if (m.length() == 0 || v.toLowerCase(Locale.ROOT).contains(m.toLowerCase(Locale.ROOT))) return v;
        return Character.toUpperCase(m.charAt(0)) + m.substring(1) + " " + v;
    }

    private static String wlasciwosc(String k) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, k);
        } catch (Throwable e) {
            return null;
        }
    }

    /** kod = "producent model" z ZIP-a; nazwa = device_name z ZIP-a (nowsze kopie) albo null. */
    static String nazwa(Context c, String kod, String nazwa) {
        if (nazwa != null && nazwa.length() > 0) return nazwa;
        if (kod == null) return null;
        if (kod.equalsIgnoreCase(Build.MANUFACTURER + " " + Build.MODEL)) {
            String n = nazwaTu(c);
            if (n != null) return n;
        }
        String n = tabela(kod);
        return n != null ? n : kod;
    }

    /** Popularne modele - dla kopii z innych telefonow, w ktorych jest tylko kod. */
    private static final String[] MODELE = {
            "SM-G930", "S7", "SM-G935", "S7 edge", "SM-G950", "S8", "SM-G955", "S8+", "SM-G960", "S9", "SM-G965", "S9+",
            "SM-G970", "S10e", "SM-G973", "S10", "SM-G975", "S10+", "SM-G980", "S20", "SM-G981", "S20", "SM-G985", "S20+", "SM-G986", "S20+",
            "SM-G988", "S20 Ultra", "SM-G780", "S20 FE", "SM-G781", "S20 FE", "SM-G990", "S21 FE", "SM-G991", "S21", "SM-G996", "S21+", "SM-G998", "S21 Ultra",
            "SM-S901", "S22", "SM-S906", "S22+", "SM-S908", "S22 Ultra", "SM-S711", "S23 FE", "SM-S911", "S23", "SM-S916", "S23+", "SM-S918", "S23 Ultra",
            "SM-S721", "S24 FE", "SM-S921", "S24", "SM-S926", "S24+", "SM-S928", "S24 Ultra", "SM-S931", "S25", "SM-S936", "S25+", "SM-S937", "S25 Edge", "SM-S938", "S25 Ultra",
            "SM-N960", "Note9", "SM-N970", "Note10", "SM-N975", "Note10+", "SM-N980", "Note20", "SM-N981", "Note20", "SM-N985", "Note20 Ultra", "SM-N986", "Note20 Ultra",
            "SM-A520", "A5 (2017)", "SM-A125", "A12", "SM-A127", "A12", "SM-A135", "A13", "SM-A136", "A13 5G", "SM-A145", "A14", "SM-A146", "A14 5G",
            "SM-A155", "A15", "SM-A156", "A15 5G", "SM-A165", "A16", "SM-A166", "A16 5G", "SM-A225", "A22", "SM-A226", "A22 5G", "SM-A245", "A24", "SM-A256", "A25 5G",
            "SM-A325", "A32", "SM-A326", "A32 5G", "SM-A336", "A33 5G", "SM-A346", "A34 5G", "SM-A356", "A35 5G", "SM-A366", "A36 5G",
            "SM-A505", "A50", "SM-A515", "A51", "SM-A525", "A52", "SM-A526", "A52 5G", "SM-A528", "A52s 5G", "SM-A536", "A53 5G", "SM-A546", "A54 5G", "SM-A556", "A55 5G", "SM-A566", "A56 5G",
            "SM-A715", "A71", "SM-A725", "A72", "SM-F711", "Z Flip3", "SM-F721", "Z Flip4", "SM-F731", "Z Flip5", "SM-F741", "Z Flip6",
            "SM-F926", "Z Fold3", "SM-F936", "Z Fold4", "SM-F946", "Z Fold5", "SM-F956", "Z Fold6", "SM-X900", "Tab S8 Ultra", "SM-X906", "Tab S8 Ultra"};

    private static String tabela(String kod) {
        if (kod == null) return null;
        String k = kod.toUpperCase(Locale.ROOT);
        if (k.equals("NOTHING A001")) return "CMF by Nothing Phone 2 Pro";
        if (k.equals("REALME RMX3630")) return "realme 10";
        if (k.startsWith("LENOVO TAB2A7-10")) return "Lenovo TAB 2 A7-10";
        int i = k.indexOf("SM-");
        if (i < 0) return null;
        for (int j = 0; j < MODELE.length; j += 2) if (k.startsWith(MODELE[j], i)) return "Samsung Galaxy " + MODELE[j + 1];
        return null;
    }
}
