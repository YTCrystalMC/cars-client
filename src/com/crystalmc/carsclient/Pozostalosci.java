package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 19.12.2026: usuwanie pozostalosci po oryginalnej grze Gameloftu (pakiet GloftCAHM z innym podpisem), ktore blokuja
 * instalacje naszej 1.3.4d - takze u innego uzytkownika telefonu (klon, profil sluzbowy, Bezpieczny folder).
 * Wejscia: po skopiowaniu zapisu (ta sama metoda co kopia), Zapisy, okno bledu instalacji.
 * Nigdy nie rusza gry z naszym podpisem; usuniecie zawsze po potwierdzeniu.
 */
final class Pozostalosci {
    static final int PYTAJ = 0, ROOT = 1, SHIZUKU = 2, KOMPUTER = 3;
    private static final String P = Gra.P134;
    private static final String POLECENIE = "adb uninstall " + P;

    private Pozostalosci() {}

    private static String t(String k) {
        return Teksty.t(Gra.jezyk, k);
    }

    /** Gra z naszym podpisem (ten pakiet) - nie ma czego usuwac. */
    private static boolean nasza(Activity a) {
        int s = Gra.stan(a, P);
        return s != Gra.BRAK_GRY && s != Gra.OFICJALNA;
    }

    static void start(final Activity a, int metoda) {
        if (nasza(a)) {
            Ui.info(a, t("left_ours"));
            return;
        }
        if (metoda == ROOT) szukaj(a, ROOT);
        else if (metoda == SHIZUKU) shizuku(a);
        else if (metoda == KOMPUTER) komputer(a);
        else wybierz(a);
    }

    private static void wybierz(final Activity a) {
        List<String> l = new ArrayList<>();
        l.add("🔐  Root");
        l.add(Ui.emoji("🧩", "🔌") + "  Shizuku" + (Build.VERSION.SDK_INT < 24 ? "  (Android 7+)" : ""));
        l.add("💻  " + t("method_pc"));
        if (Gra.stan(a, P) == Gra.OFICJALNA) l.add(Ui.emoji("🗑", "🚮") + "  " + t("uninstall"));   // widoczna gra: zwykle okno systemu, bez roota
        new AlertDialog.Builder(a, Ui.dialog())
                .setTitle(t("left_title"))
                .setItems(l.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        if (i == 0) szukaj(a, ROOT);
                        else if (i == 1) shizuku(a);
                        else if (i == 2) komputer(a);
                        else potwierdz(a, PYTAJ, "");
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    private static void shizuku(final Activity a) {
        if (Build.VERSION.SDK_INT < 24) {
            Ui.info(a, t("shizuku_old"));
            return;
        }
        if (!ShizukuPomoc.dziala()) {
            Ui.info(a, t("shizuku_missing"));
            return;
        }
        ShizukuPomoc.popros(new ShizukuPomoc.Zgoda() {      // zgoda z kopii wystarcza - wtedy bez pytania
            @Override
            public void wynik(boolean ok) {
                if (ok) szukaj(a, SHIZUKU);
                else Ui.info(a, t("shizuku_denied"));
            }
        });
    }

    // ------------------------------------------------------------ polecenia powloki

    private static final String SZUKAJ = "P=" + P + "\n"
            + "echo CFAL_START\n"
            + "for U in $(pm list users 2>/dev/null | sed -n 's/.*UserInfo{\\([0-9]*\\):.*/\\1/p'); do\n"
            + "  case \"$(pm path --user $U $P 2>/dev/null)\" in package:*) echo \"CFAL_U $U\";; esac\n"
            + "done\n"
            + "case \"$(pm path $P 2>/dev/null)\" in package:*) echo CFAL_JEST;; esac\n"
            + "for X in $(pm list packages -u $P 2>/dev/null); do [ \"$X\" = \"package:$P\" ] && echo CFAL_JEST; done\n"
            + "echo CFAL_KONIEC\n"
            + "exit 0\n";

    /** Wynik polecen (stdout + stderr); null = brak roota. */
    private static String powloka(int metoda, String skrypt) throws Exception {
        Process p;
        if (metoda == SHIZUKU) {
            Method m = Class.forName("rikka.shizuku.Shizuku").getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
            m.setAccessible(true);
            p = (Process) m.invoke(null, new String[]{"sh"}, null, null);
        } else {
            try {
                p = Runtime.getRuntime().exec(new String[]{"su"});
            } catch (Throwable e) {
                return null;
            }
        }
        try {
            OutputStream o = p.getOutputStream();
            try {
                o.write(("exec 2>&1\n" + skrypt).getBytes("UTF-8"));
                o.close();
            } catch (java.io.IOException ignored) {     // odmowa roota: su konczy sie od razu (EPIPE)
            }
            StringBuilder s = new StringBuilder();
            InputStream in = p.getInputStream();
            String l;
            while ((l = Oficjalna.linia(in)) != null && s.length() < 16384) s.append(l).append('\n');
            return s.toString();
        } finally {
            p.destroy();
        }
    }

    /** null = nic nie ma; "" = jest, ale nie wiadomo u kogo; inaczej numery uzytkownikow po spacji. */
    private static String uzytkownicy(String wynik) {
        StringBuilder s = new StringBuilder();
        boolean jest = false;
        for (String l : wynik.split("\n")) {
            if (l.startsWith("CFAL_U ")) s.append(s.length() > 0 ? " " : "").append(l.substring(7).trim());
            else if (l.equals("CFAL_JEST")) jest = true;
        }
        return s.length() > 0 ? s.toString() : jest ? "" : null;
    }

    private static void szukaj(final Activity a, final int metoda) {
        final AlertDialog czekaj = Ui.czekaj(a, null);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String w = null, b = null;
                try {
                    w = powloka(metoda, SZUKAJ);
                } catch (Throwable e) {
                    b = String.valueOf(e);
                }
                final String wynik = w, blad = b;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        if (a.isFinishing()) return;
                        if (blad == null && wynik != null && wynik.contains("CFAL_KONIEC")) {
                            String u = uzytkownicy(wynik);
                            if (u == null) Ui.info(a, t("left_none"));
                            else potwierdz(a, metoda, u);
                        } else if (blad == null && metoda == ROOT) {
                            Ui.info(a, t("root_denied"));
                        } else {
                            Ui.bladZRaportem(a, t("failed"), "leftovers search: " + (blad != null ? blad : wynik));
                        }
                    }
                });
            }
        }, "pozostalosci").start();
    }

    private static void potwierdz(final Activity a, final int metoda, final String uzytk) {
        StringBuilder s = new StringBuilder(t("left_found"));
        if (uzytk.length() > 0 && !uzytk.equals("0")) s.append("\n\n").append(String.format(t("left_where"), uzytk.replace(" ", ", ")));
        File kopia = Oficjalna.plik(a);
        s.append("\n\n").append(kopia.exists() ? String.format(t("left_copy_yes"), Raport.czas(kopia.lastModified())) : "⚠  " + t("left_copy_no"));
        new AlertDialog.Builder(a, Ui.dialog())
                .setTitle(t("left_title"))
                .setMessage(s)
                .setPositiveButton(t("uninstall"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        if (nasza(a)) return;
                        if (metoda != PYTAJ) {
                            usun(a, metoda, uzytk);
                            return;
                        }
                        try {
                            a.startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + P)));
                        } catch (Throwable e) {
                            Ui.komunikat(a, String.valueOf(e));
                        }
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    private static void usun(final Activity a, final int metoda, String uzytk) {
        final AlertDialog czekaj = Ui.czekaj(a, null);
        // najpierw u wszystkich naraz; gdy telefon tego odmowi (np. profil bez dostepu) - po kolei
        final StringBuilder s = new StringBuilder("W=\"$(pm uninstall " + P + ")\"; echo \"$W\"\n");
        if (uzytk.length() > 0) {
            s.append("case \"$W\" in *Success*) ;; *)\n");
            for (String u : uzytk.split(" ")) {
                if (u.matches("[0-9]+")) s.append("pm uninstall --user ").append(u).append(' ').append(P).append('\n');
            }
            s.append(";; esac\n");
        }
        s.append(SZUKAJ);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String w;
                try {
                    w = String.valueOf(powloka(metoda, s.toString()));
                } catch (Throwable e) {
                    w = String.valueOf(e);
                }
                final String wynik = w;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        if (a.isFinishing()) return;
                        if (wynik.contains("CFAL_KONIEC") && uzytkownicy(wynik) == null) gotowe(a);
                        else Ui.bladZRaportem(a, t("failed"), "leftovers uninstall: " + wynik);
                    }
                });
            }
        }, "pozostalosci").start();
    }

    private static void gotowe(final Activity a) {
        new AlertDialog.Builder(a, Ui.dialog())
                .setTitle(t("left_title"))
                .setMessage("✓  " + t("left_done"))
                .setPositiveButton(t("nav_versions"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        Baza.idz(a, Baza.WERSJE);
                    }
                })
                .setNegativeButton(t("close"), null)
                .show();
    }

    // ------------------------------------------------------------ komputer (ADB)

    private static void komputer(final Activity a) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(a, 22);
        l.setPadding(p, Ui.dp(a, 10), p, 0);
        l.addView(Ui.tekst(a, t("left_pc"), 14.5f, Ui.BIALY, false));
        TextView pol = Ui.tekst(a, POLECENIE, 13.5f, 0xFF9CFFB0, false);
        pol.setTypeface(android.graphics.Typeface.MONOSPACE);
        pol.setTextIsSelectable(true);
        pol.setPadding(Ui.dp(a, 10), Ui.dp(a, 8), Ui.dp(a, 10), Ui.dp(a, 8));
        pol.setBackground(Ui.ksztalt(a, 0xFF101114, 8, Ui.OBRYS, 1));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.setMargins(0, Ui.dp(a, 10), 0, Ui.dp(a, 10));
        l.addView(pol, pp);
        if (!Oficjalna.plik(a).exists()) l.addView(Ui.tekst(a, "⚠  " + t("left_copy_no"), 14, Ui.ZLOTY, false));
        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(l);
        AlertDialog d = new AlertDialog.Builder(a, Ui.dialog())
                .setTitle("💻  " + t("left_title"))
                .setView(sv)
                .setNeutralButton(t("pc_copy"), null)
                .setNegativeButton(t("close"), null)
                .show();
        // "Kopiuj polecenie" nie zamyka okna
        d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    android.content.ClipboardManager cm = (android.content.ClipboardManager) a.getSystemService(Activity.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("adb", POLECENIE));
                    Ui.komunikat(a, t("pc_copied"));
                } catch (Throwable ignored) {
                }
            }
        });
    }
}
