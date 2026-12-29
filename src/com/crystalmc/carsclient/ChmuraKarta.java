package com.crystalmc.carsclient;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Zapis w chmurze na karcie "Twoj zapis" na Starcie: sama synchronizuje sie po otwarciu aplikacji (nowszy zapis od razu sie pobiera,
 * niewyslany od razu wysyla), pokazuje skad i z kiedy jest zapis, ma reczne odswiezanie i przelacznik Chmura | Urzadzenie.
 * Bez polaczenia z chmura karta pokazuje zapis z urzadzenia ("Lokalny zapis"), bo tylko nim da sie wtedy grac; wybor chmury zostaje zapamietany.
 */
final class ChmuraKarta {
    private static final int NIEZNANY = 0, DOBRZE = 1, NOWSZY = 2, BEZ_SIECI = 3, ODLACZONE = 4, ROZNE = 5;
    private static int stan = NIEZNANY;
    private static long sprawdzono;
    private static boolean pracuje, samo;       // samo = synchronizacja po otwarciu aplikacji (nie blokuje przelacznika)
    private static KopiaInfo lokalny;           // odlozony zapis urzadzenia, gdy wybrana jest chmura

    private ChmuraKarta() {}

    private static String t(String k) {
        return Teksty.t(Gra.jezyk, k);
    }

    static boolean widoczna(Context c) {
        return Chmura.wlaczona(c, Gra.PAKIET) && Gra.stan(c) == Gra.OK;
    }

    private static boolean bezChmury() {
        return stan == BEZ_SIECI || stan == ODLACZONE;
    }

    /** Czy ostatni zapis z chmury jest na urzadzeniu (mozna nim grac offline). */
    private static boolean maKopie(Context c) {
        return Chmura.odlozony(c, true) != null;
    }

    /** Bez chmury pokazujemy zapis urzadzenia - chyba ze go nie ma: wtedy gra sie ostatnia kopia z chmury i to ona zostaje na karcie. */
    private static boolean zamiast() {
        return false;      // 29.12: offline tez gra sie zapisem z chmury (ostatnia kopia na urzadzeniu)
    }

    /** Wybrana jest chmura, ale nie ma z nia polaczenia: pokazujemy zapis urzadzenia. */
    static boolean zastepczo(Context c) {
        return widoczna(c) && Chmura.aktywna(c, Gra.PAKIET) && zamiast();
    }

    /** Gramy chmura, a konto Google przestalo dzialac: czerwona ramka karty. */
    static boolean doNaprawy(Context c) {
        return widoczna(c) && Chmura.aktywna(c, Gra.PAKIET) && stan == ODLACZONE;
    }

    static KopiaInfo lokalny() {
        return lokalny;
    }

    static String tytul(Context c) {
        if (!widoczna(c)) return t("your_save");
        return t(Chmura.aktywna(c, Gra.PAKIET) && !zamiast() ? "cl_name" : "cl_local").toUpperCase(Locale.forLanguageTag(Gra.jezyk));
    }

    // ------------------------------------------------------------------ wyglad

    /** Kiedy byla synchronizacja (albo dlaczego jej nie ma) i male strzalki; caly wiersz = sprawdz teraz. null = gramy zapisem urzadzenia. */
    static View wierszSynchronizacji(final Activity a, final Runnable potem) {
        if (!widoczna(a) || !Chmura.aktywna(a, Gra.PAKIET)) return null;
        boolean bez = bezChmury();
        long o = Chmura.ostatnio(a, Gra.PAKIET);
        String s = pracuje ? t("cl_syncing") : stan == ODLACZONE ? t("cl_off") : bez ? (Dysk.siec(a) ? t("cl_offline") : TekstyGoogle.t(TekstyGoogle.OFFLINE)) : stan == ROZNE ? t("cl_conflict") : o > 0 ? String.format(t("cl_last"), kiedy(o)) : t("cl_on");
        final boolean roz = !pracuje && stan == ODLACZONE;
        if (roz) s = "⚠ " + TekstyGoogle.t(TekstyGoogle.NIE_SYNCH) + " · " + TekstyGoogle.t(TekstyGoogle.NAPRAW);
        int kolor = roz ? Ui.czerwonyTekst() : pracuje ? Ui.CIEMNOSZARY : bez || stan == ROZNE ? Ui.OSTRZ_TEKST : Ui.CIEMNOSZARY;
        final TextView n = Ui.tekst(a, s, roz ? 12.5f : 11, kolor, roz);
        LinearLayout w = mieszczacy(a, n, 21);        // strzalki sie nie utna
        w.setGravity(Gravity.CENTER_VERTICAL);
        w.setPadding(0, Ui.dp(a, 2), 0, Ui.dp(a, 4));
        w.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        w.addView(n, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageView i = ChmuraEkran.ikona(a, R.drawable.chm_odswiez, kolor, 15);
        ((LinearLayout.LayoutParams) i.getLayoutParams()).setMarginStart(Ui.dp(a, 5));
        w.addView(i);
        if (pracuje) krec(i);
        if (roz) i.setVisibility(View.GONE);
        String skad = bez ? null : zKad(a);
        View cale = w;
        final boolean miejsce = !bez && Miejsce.poziom(a) != Miejsce.DOBRZE;
        if (miejsce) skad = "⚠ " + Miejsce.tytul(a);           // wazniejsze niz to, skad jest zapis
        if (skad != null) {            // pod spodem: na jakim telefonie i kiedy powstal ten zapis
            w.setPadding(0, Ui.dp(a, 2), 0, 0);
            LinearLayout k = new LinearLayout(a);
            k.setOrientation(LinearLayout.VERTICAL);
            k.addView(w);
            TextView z = Ui.tekst(a, skad, 11, miejsce ? Miejsce.kolor(a) : Ui.CIEMNOSZARY, miejsce);
            LinearLayout m = mieszczacy(a, z, 2);
            m.setPadding(0, 0, 0, Ui.dp(a, 4));
            m.addView(z);
            k.addView(m);
            cale = k;
        }
        cale.setContentDescription(s + ". " + (skad == null ? "" : skad + ". ") + t("cl_refresh"));
        cale.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (roz) a.startActivity(new Intent(a, ChmuraActivity.class));
                else if (stan == ROZNE && !pracuje) Ui.info(a, t("cl_conflict") + "\n\n" + t("cl_conf_s"));
                else if (miejsce && !pracuje) Miejsce.okno(a, null);
                else odswiez(a, potem);
            }
        });
        return cale;
    }

    /** "Nokia 8 Sirocco · Dzis 20:15" - skad jest zapis z chmury, ktory tu jest; null = nie wiadomo. */
    private static String zKad(Context c) {
        String u = Chmura.urzadzenie(c, Gra.PAKIET);
        long k = Chmura.czas(c, Gra.PAKIET);
        if (u.length() == 0 || k <= 0) return null;
        return "ar".equals(Gra.jezyk) ? "\u200F" + u + "\u200F · " + kiedy(k) : u + " · " + kiedy(k);
    }

    /** Wiersz, w ktorym za dlugi napis sam sie zmniejsza (poziomo, dlugi jezyk). obok = miejsce w dp zajete za napisem. */
    private static LinearLayout mieszczacy(final Activity a, final TextView n, final int obok) {
        final float duze = n.getTextSize(), ile = n.getPaint().measureText(n.getText().toString());
        return new LinearLayout(a) {
            @Override
            protected void onMeasure(int sz, int wy) {
                float jest = MeasureSpec.getSize(sz) - Ui.dp(a, obok);
                boolean malo = MeasureSpec.getMode(sz) != MeasureSpec.UNSPECIFIED && jest > 0 && ile > jest;
                float r = malo ? duze * Math.max(0.78f, jest / ile * 0.98f) : duze;
                if (Math.abs(r - n.getTextSize()) > 0.2f) n.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, r);
                super.onMeasure(sz, wy);
            }
        };
    }

    /** Tytul karty, gdy chmura jest wlaczona: wiekszy niz zwykly. */
    static View duzyTytul(Activity a) {
        TextView n = Ui.tekst(a, tytul(a), 14, Ui.SZARY, true);
        n.setLetterSpacing(0.04f);
        LinearLayout w = mieszczacy(a, n, 2);
        w.addView(n);
        return w;
    }

    /** Dwa kolka pod "i" (same ikony): chmura, pod nia urzadzenie. Zielone = uzywany zapis. */
    static View przelacznik(final Activity a, final Runnable potem) {
        final boolean ch = Chmura.aktywna(a, Gra.PAKIET), bez = !ch && bezChmury() && !maKopie(a);
        LinearLayout p = new LinearLayout(a);
        p.setOrientation(LinearLayout.VERTICAL);
        kolko(a, p, R.drawable.chm_chmurka, 16, t("cl_c"), ch && !bez, bez, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ch) wybierz(a, Chmura.CHMURA, potem);
            }
        });
        kolko(a, p, R.drawable.chm_telefonik, 14, t("cl_dev"), !ch || bez, false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ch) wybierz(a, Chmura.TELEFON, potem);
            }
        });
        return p;
    }

    /** Kolko wielkosci "i" (26 dp); pole do stukania jest wieksze. Nazwa: po przytrzymaniu i dla czytnika ekranu. */
    private static void kolko(Activity a, LinearLayout p, int ikona, int dp, String s, boolean wybrana, boolean szara, View.OnClickListener klik) {
        LinearLayout w = new LinearLayout(a), o = new LinearLayout(a);
        w.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        o.setGravity(Gravity.CENTER);
        o.setBackground(Ui.klikalny(a, wybrana ? Ui.ksztalt(a, Ui.AKCENT, 13, 0, 0) : Ui.ksztalt(a, Ui.KARTA2, 13, Ui.OBRYS, 1.5f), 13));
        o.setDuplicateParentStateEnabled(true);
        o.addView(ChmuraEkran.ikona(a, ikona, wybrana ? Ui.NA_AKCENCIE : Ui.SZARY, dp));
        w.addView(o, new LinearLayout.LayoutParams(Ui.dp(a, 26), Ui.dp(a, 26)));
        if (szara) w.setAlpha(0.45f);
        w.setSelected(wybrana);
        w.setContentDescription(s);
        if (android.os.Build.VERSION.SDK_INT >= 26) w.setTooltipText(s);
        w.setOnClickListener(klik);
        p.addView(w, new LinearLayout.LayoutParams(Ui.dp(a, 48), Ui.dp(a, 34)));
    }

    private static void krec(View v) {
        ObjectAnimator o = ObjectAnimator.ofFloat(v, "rotation", 0, -360);      // w te strone, w ktora pokazuja strzalki
        o.setDuration(900);
        o.setInterpolator(new LinearInterpolator());
        o.setRepeatCount(ValueAnimator.INFINITE);
        o.start();
    }

    /** "Dzis 20:32", wczesniej data i godzina. */
    private static String kiedy(long ms) {
        Locale l = Locale.forLanguageTag(Gra.jezyk);
        Calendar x = Calendar.getInstance(), y = Calendar.getInstance();
        y.setTimeInMillis(ms);
        boolean dzis = x.get(Calendar.YEAR) == y.get(Calendar.YEAR) && x.get(Calendar.DAY_OF_YEAR) == y.get(Calendar.DAY_OF_YEAR);
        if (dzis) return String.format(t("cl_today"), DateFormat.getTimeInstance(DateFormat.SHORT, l).format(new Date(ms)));
        return Chmura.kiedy(ms);
    }

    // ------------------------------------------------------------------ czynnosci

    /**
     * Po wejsciu na Start. Gramy chmura: od razu pobiera nowszy zapis albo wysyla niewyslany (rozne zapisy = wybor przy starcie gry).
     * Gramy zapisem urzadzenia: tylko sprawdza polaczenie. Najwyzej raz na 15 sekund.
     */
    static void sprawdz(final Activity a, final Runnable potem) {
        if (pracuje || !widoczna(a)) return;
        final Context c = a.getApplicationContext();
        final String pakiet = Gra.PAKIET;
        final boolean chmura = Chmura.aktywna(c, pakiet), swieze = stan == DOBRZE && Miejsce.poziom(c) != Miejsce.PELNO && Math.abs(System.currentTimeMillis() - sprawdzono) < 15000;
        if (!Dysk.siec(c)) stan = BEZ_SIECI;       // od razu, bez czekania
        else if (Dysk.rozlaczone(c)) stan = ODLACZONE;
        else if (swieze && lokalny != null) return;
        final boolean synch = chmura && !swieze && Dysk.siec(c);
        final int przedtem = stan;
        final long od = System.currentTimeMillis();
        if (synch) {
            pracuje = samo = true;
            potem.run();
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                final KopiaInfo l = chmura ? Chmura.odlozony(c, false) : null;
                int s, co = Chmura.BEZ_ZMIAN;
                try {
                    if (!Dysk.polaczony(c)) s = ODLACZONE;
                    else if (!Dysk.siec(c)) s = BEZ_SIECI;
                    else if (synch) {
                        co = Chmura.synchronizuj(c, pakiet, Chmura.stopTla()).co;
                        s = co == Chmura.KONFLIKT ? ROZNE : DOBRZE;
                    } else s = swieze ? DOBRZE : Chmura.jestNowszy(c, pakiet) ? NOWSZY : DOBRZE;
                    if (s != ODLACZONE && s != BEZ_SIECI && !swieze) Dysk.sprawdzMiejsce(c);
                } catch (Chmura.NaEkranie e) {      // gra otwarta obok
                    s = przedtem == NIEZNANY ? DOBRZE : przedtem;
                } catch (Throwable e) {
                    s = blad(e);
                }
                try {                       // zeby napis nie mignal
                    if (synch) Thread.sleep(Math.max(0, 600 - (System.currentTimeMillis() - od)));
                } catch (InterruptedException ignored) {
                }
                final int ss = s, cc = co;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        stan = ss;
                        lokalny = l;
                        if (synch) pracuje = samo = false;
                        sprawdzono = System.currentTimeMillis();
                        if (a.isFinishing()) return;
                        potem.run();
                        if (cc != Chmura.POBRANO) return;
                        String k = zKad(a);
                        Ui.komunikat(a, t("cl_newgot") + (k == null ? "" : "\n" + k));
                        Statystyki.odswiez(a, potem);
                    }
                });
            }
        }, "cfal-chmura-start").start();
    }

    private static int blad(Throwable e) {
        return e instanceof Dysk.Pelno ? DOBRZE : e instanceof Dysk.Odlaczone ? ODLACZONE : BEZ_SIECI;
    }

    private static String powod(Context c) {
        return stan == ODLACZONE ? t("cl_off") + "\n\n" + TekstyGoogle.rozlaczone(false) + "\n\n" + t("cl_off_d") : t(Dysk.siec(c) ? "cl_offline" : "cl_nonet") + "\n\n" + t("cl_phone_off");
    }

    /** Strzalki: sprawdza chmure i od razu pobiera nowszy albo wysyla zmieniony zapis. */
    private static void odswiez(final Activity a, final Runnable potem) {
        if (pracuje) return;
        pracuje = true;
        potem.run();
        final Context c = a.getApplicationContext();
        final String pakiet = Gra.PAKIET;
        final long od = System.currentTimeMillis();
        new Thread(new Runnable() {
            @Override
            public void run() {
                int co = -1;
                Throwable b = null;
                try {
                    if (!Dysk.polaczony(c)) throw new Dysk.Odlaczone("no account");
                    if (!Dysk.siec(c)) throw new java.io.IOException("offline");
                    co = Chmura.synchronizuj(c, pakiet, null).co;
                    Dysk.sprawdzMiejsce(c);
                } catch (Throwable e) {
                    b = e;
                }
                try {                       // strzalki zdaza sie obrocic
                    Thread.sleep(Math.max(0, 700 - (System.currentTimeMillis() - od)));
                } catch (InterruptedException ignored) {
                }
                final int cc = co;
                final Throwable bb = b;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        pracuje = false;
                        sprawdzono = System.currentTimeMillis();
                        stan = bb != null ? blad(bb) : cc == Chmura.KONFLIKT ? ROZNE : DOBRZE;
                        if (a.isFinishing()) return;
                        potem.run();
                        if (bb instanceof Dysk.Odlaczone) Ui.info(a, powod(a));
                        else if (bb instanceof Dysk.Pelno) Miejsce.okno(a, null);
                        else if (bb != null) Ui.komunikat(a, (Dysk.siec(a) ? t("cl_offline") : TekstyGoogle.t(TekstyGoogle.OFFLINE)));
                        else if (cc == Chmura.KONFLIKT) Ui.info(a, t("cl_conflict") + "\n\n" + t("cl_conf_s"));
                        else Ui.komunikat(a, t(cc == Chmura.WYSLANO ? "cl_sent" : cc == Chmura.POBRANO ? "cl_newgot" : cc == Chmura.PUSTA ? "cl_empty" : "cl_fresh"));
                        if (cc == Chmura.POBRANO) Statystyki.odswiez(a, potem);
                    }
                });
            }
        }, "cfal-chmura-odswiez").start();
    }

    /** Przelacznik: nic nie ginie, drugi zapis czeka obok. */
    private static void wybierz(final Activity a, final int co, final Runnable potem) {
        if (pracuje && !samo) return;
        final Context c = a.getApplicationContext();
        final String pakiet = Gra.PAKIET;
        final AlertDialog czekaj = Ui.czekaj(a, null);
        new Thread(new Runnable() {
            @Override
            public void run() {
                int w = Chmura.BEZ_ZMIAN;
                Throwable b = null;
                try {
                    w = Chmura.uzyj(c, pakiet, co);
                } catch (Throwable e) {
                    b = e;
                }
                final int ww = w;
                final Throwable bb = b;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        boolean siec = bb == null || bb instanceof Dysk.Odlaczone || bb instanceof java.io.IOException;
                        if (co == Chmura.CHMURA && siec) stan = bb == null ? DOBRZE : blad(bb);
                        lokalny = null;
                        if (a.isFinishing()) return;
                        potem.run();
                        if (ww == Chmura.PUSTA && bb == null) pusta(a);
                        else if (bb instanceof Dysk.Pelno) Miejsce.okno(a, null);
                        else if (bb != null && siec) Ui.info(a, powod(a));
                        else if (bb != null) Ui.bladZRaportem(a, t("failed"), "cloud switch: " + bb);
                        else Ui.komunikat(a, t(co == Chmura.CHMURA ? "cl_now_c" : "cl_now_l"));
                        Statystyki.odswiez(a, potem);
                        sprawdz(a, potem);
                    }
                });
            }
        }, "cfal-chmura-wybor").start();
    }

    private static void pusta(final Activity a) {
        AlertDialog.Builder b = new AlertDialog.Builder(a, Ui.dialog()).setTitle(t("cl_empty")).setMessage(t("cl_empty_d")).setNegativeButton(t("cancel"), null);
        b.setPositiveButton(t("cl_name"), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int i) {
                a.startActivity(new Intent(a, ChmuraActivity.class));
            }
        });
        b.show();
    }
}
