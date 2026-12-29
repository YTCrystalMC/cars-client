package com.crystalmc.carsclient;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;

/**
 * Dane dla okienka "Select Save" rysowanego przez gre (CfalOkno): liczby obu zapisow i gotowe napisy w jezyku gry.
 * Odpowiada tylko aplikacjom z naszym podpisem. Metody call():
 *   stan {pakiet, jezyk, siec} -> wl, tryb, tel_*, chm_*, stan (0 jest, 1 bez internetu, 2 konto odlaczone, 3 pusta, 4 sprawdzam), t_* (napisy)
 *   wybierz {pakiet, co}       -> zapamietany wybor; gra otwiera zaraz ChmuraStartActivity, ktora go wykona
 */
public final class ChmuraDostawca extends ContentProvider {
    private static final String[] NAPISY = {"cl_select", "cl_restart", "cl_this", "cl_c", "cl_used", "cl_pick", "cl_unav", "cl_nonet", "cl_off", "cl_empty", "cl_empty_d",
            "cl_send", "cl_checking", "cl_isoff", "cl_isoff_d", "cl_open", "cl_back", "cl_never", "level", "ch_mark"};
    static final int NAPRAW = 4;                  // wybierz: otworz ekran chmury (konto Google wymaga zalogowania)
    static final int WYSLIJ = 3;                  // wybierz: wyslij zapis telefonu do pustej chmury i graj nim
    static final int JEST = 0, BEZ_SIECI = 1, ODLACZONE = 2, PUSTA = 3, SPRAWDZAM = 4;

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Bundle call(String metoda, String arg, Bundle d) {
        Bundle w = new Bundle();
        Context c = getContext();
        try {
            if (c.getPackageManager().checkSignatures(Binder.getCallingUid(), android.os.Process.myUid()) != PackageManager.SIGNATURE_MATCH) throw new SecurityException("signature");
            long id = Binder.clearCallingIdentity();
            try {
                if (Gra.jezyk == null) Gra.wczytaj(c);
                String p = d == null ? null : d.getString("pakiet");
                if (!Chmura.obsluguje(p)) throw new Exception("game");
                if ("wybierz".equals(metoda)) Chmura.zadaj(c, d.getInt("co"));
                else stan(c, p, d.getString("jezyk", "en"), d.getBoolean("siec"), w);
                w.putBoolean("ok", true);
            } finally {
                Binder.restoreCallingIdentity(id);
            }
        } catch (Throwable e) {
            w.putBoolean("ok", false);
            w.putString("blad", String.valueOf(e));
        }
        return w;
    }

    private static void stan(Context c, String p, String j, boolean siec, Bundle w) {
        for (String k : NAPISY) w.putString("t_" + k, Teksty.t(j, k.equals("cl_nonet") && Dysk.siec(c) ? "cl_offline" : k));
        w.putString("t_cl_fix", TekstyGoogle.t(j, TekstyGoogle.NAPRAW));
        w.putString("t_cl_nosync", TekstyGoogle.t(j, TekstyGoogle.NIE_SYNCH));
        w.putString("t_cl_anyway", TekstyGoogle.t(j, TekstyGoogle.MIMO_TO));
        if (!Dysk.siec(c)) w.putString("t_cl_nonet", TekstyGoogle.t(j, TekstyGoogle.OFFLINE));
        boolean wl = Chmura.wlaczona(c, p), ch = Chmura.aktywna(c, p);
        w.putBoolean("wl", wl);
        w.putInt("tryb", Chmura.tryb(c, p));
        KopiaInfo gra = Chmura.teraz(c, p), tel = ch ? Chmura.odlozony(c, false) : gra, chm = ch ? gra : wl ? Chmura.odlozony(c, true) : null;
        String skad = null;
        int st = !Dysk.polaczony(c) ? ODLACZONE : SPRAWDZAM;
        if (wl && siec && st == SPRAWDZAM) {
            try {
                Dysk.Wpis n = Chmura.najnowszy(c);
                st = n == null && chm == null ? PUSTA : JEST;
                if (n != null && !ch) {
                    chm = n.info;
                    skad = Chmura.skad(n, j);
                }
            } catch (Dysk.Odlaczone e) {
                st = ODLACZONE;
            } catch (Throwable e) {
                st = BEZ_SIECI;
            }
        }
        w.putInt("stan", st);
        zapis(w, "tel_", tel, null);
        zapis(w, "chm_", chm, skad);
    }

    private static void zapis(Bundle w, String co, KopiaInfo k, String skad) {
        w.putBoolean(co + "jest", k != null);
        if (skad != null) w.putString(co + "skad", skad);
        if (k == null) return;
        w.putInt(co + "poziom", k.poziom);
        w.putInt(co + "monety", k.monety);
        w.putInt(co + "diamenty", k.diamenty);
        w.putBoolean(co + "cheaty", k.cheaty);
    }

    @Override
    public Cursor query(Uri u, String[] a, String s, String[] sa, String o) { return null; }

    @Override
    public String getType(Uri u) { return null; }

    @Override
    public Uri insert(Uri u, ContentValues v) { return null; }

    @Override
    public int delete(Uri u, String s, String[] a) { return 0; }

    @Override
    public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
