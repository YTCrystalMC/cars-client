package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Okno aktualizacji / pobierania (14.12.2026): ikona, tytul, "stara -> nowa", "Co nowego", rozmiar i data,
 * przyciski Ignoruj / Pozniej / Aktualizuj. Po stuknieciu - w tym samym oknie etap (POBIERANIE / SPRAWDZANIE /
 * INSTALOWANIE / GOTOWE), procent i plynacy pasek (PasekFali), jak w Orionie.
 */
final class OknoPobierania {
    Drawable ikona;
    String tytul, stara, nowa, glowny, rozmiar, data;
    String[] zmiany = new String[0];
    Pobieranie.Zadanie zadanie;
    /** "Ignoruj te wersje" (null = bez tego przycisku). */
    Runnable ignoruj;
    /** Po udanej instalacji (np. odswiezenie ekranu). */
    Runnable poInstalacji;
    /** Menu debug: pobieranie udawane. */
    boolean test;

    private Dialog d;
    private LinearLayout dol;

    private ScrollView calosc;

    void pokaz(final Activity a) {
        final String j = Gra.jezyk;
        d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout k = new LinearLayout(a);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(Ui.dp(a, 22), Ui.dp(a, 20), Ui.dp(a, 22), Ui.dp(a, 16));
        k.setBackground(Ui.ksztalt(a, Ui.KARTA, 24, Ui.OBRYS, 1));
        k.setLayoutDirection(Teksty.rtl(j) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        // --- naglowek: ikona + tytul + "stara -> nowa"
        LinearLayout gora = new LinearLayout(a);
        gora.setGravity(Gravity.CENTER_VERTICAL);
        ImageView ik = new ImageView(a);
        if (ikona != null) ik.setImageDrawable(ikona);
        else ik.setImageResource(R.drawable.logo_k);
        ik.setBackground(Ui.ksztalt(a, 0x00000000, 14, 0, 0));
        ik.setClipToOutline(true);
        gora.addView(ik, new LinearLayout.LayoutParams(Ui.dp(a, 54), Ui.dp(a, 54)));
        LinearLayout kol = new LinearLayout(a);
        kol.setOrientation(LinearLayout.VERTICAL);
        kol.setPaddingRelative(Ui.dp(a, 14), 0, 0, 0);
        kol.addView(Ui.tekst(a, tytul, 19, Ui.BIALY, true));
        if (nowa != null) {
            SpannableStringBuilder w = new SpannableStringBuilder(stara == null ? "" : stara + "  →  ");
            int s = w.length();
            w.append(nowa);
            w.setSpan(new ForegroundColorSpan(Ui.AKCENT), s, w.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            w.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), s, w.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            TextView wt = Ui.tekst(a, "", 13.5f, Ui.SZARY, false);
            wt.setText(w);
            wt.setPadding(Ui.dp(a, 10), Ui.dp(a, 3), Ui.dp(a, 10), Ui.dp(a, 3));
            wt.setBackground(Ui.ksztalt(a, Ui.TLO2, 20, 0, 0));
            LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wp.topMargin = Ui.dp(a, 5);
            kol.addView(wt, wp);
        }
        gora.addView(kol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        k.addView(gora);

        // --- co nowego (przewijane)
        if (zmiany.length > 0) {
            TextView cn = Ui.tekst(a, Teksty.t(j, "whats_new").toUpperCase(java.util.Locale.ROOT), 11.5f, Ui.AKCENT, true);
            cn.setLetterSpacing(0.08f);
            cn.setPadding(0, Ui.dp(a, 16), 0, Ui.dp(a, 6));
            k.addView(cn);
            StringBuilder lista = new StringBuilder();
            for (String z : zmiany) lista.append(lista.length() > 0 ? "\n" : "").append("•  ").append(z);
            TextView lt = Ui.tekst(a, lista.toString(), 14, Ui.BIALY, false);
            lt.setLineSpacing(Ui.dp(a, 3), 1f);
            if (Ui.zegarek) {
                k.addView(lt);       // zegarek: cale okno sie przewija - bez drugiego przewijania w srodku
            } else {
                ScrollView sv = new ScrollView(a);
                sv.setVerticalScrollBarEnabled(false);
                sv.addView(lt);
                int maks = Math.max(Ui.dp(a, 70), a.getResources().getDisplayMetrics().heightPixels / 4);
                k.addView(new Ograniczony(a, sv, maks));
            }
        }

        // --- rozmiar / data
        LinearLayout info = new LinearLayout(a);
        info.setPadding(0, Ui.dp(a, 12), 0, 0);
        if (rozmiar != null) info.addView(Ui.chip(a, Teksty.t(j, "size") + ": " + rozmiar, false));
        if (data != null && data.length() > 0) {
            View o = new View(a);
            info.addView(o, new LinearLayout.LayoutParams(Ui.dp(a, 6), 1));
            info.addView(Ui.chip(a, data, false));
        }
        if (info.getChildCount() > 0) k.addView(info);

        dol = new LinearLayout(a);
        dol.setOrientation(LinearLayout.VERTICAL);
        dol.setPadding(0, Ui.dp(a, 16), 0, 0);
        k.addView(dol);
        przyciski(a);

        if (Ui.zegarek) {
            // zegarek: cale okno przewijane (przyciski zawsze da sie dosiegnac), odsuniete od okraglej krawedzi
            ScrollView sw = new ScrollView(a);
            sw.setVerticalScrollBarEnabled(false);
            sw.setClipToPadding(false);
            int bok = Math.round(a.getResources().getDisplayMetrics().widthPixels * (Ui.okragly ? 0.07f : 0.02f));
            sw.setPadding(bok, bok * 2, bok, bok * 3);
            sw.addView(k);
            d.setContentView(sw);
        } else {
            // poziomo / dluzszy blad: cale okno sie przewija - wczesniej dolne przyciski byly uciete
            ScrollView sw = new ScrollView(a);
            sw.setVerticalScrollBarEnabled(false);
            sw.setBackground(k.getBackground());
            sw.setClipToOutline(true);
            k.setBackground(null);
            sw.addView(k);
            calosc = sw;
            d.setContentView(sw);
        }
        d.setCanceledOnTouchOutside(false);
        Window okno = d.getWindow();
        if (okno != null) okno.setBackgroundDrawable(new ColorDrawable(0));
        d.show();
        if (okno != null && Ui.zegarek) {
            okno.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        } else if (okno != null) {
            int sz = Math.min(a.getResources().getDisplayMetrics().widthPixels - Ui.dp(a, 32), Ui.dp(a, 500));
            okno.setLayout(sz, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    /** Stan poczatkowy: [Ignoruj]  ...  [Pozniej] [Aktualizuj]. */
    private void przyciski(final Activity a) {
        final String j = Gra.jezyk;
        dol.removeAllViews();
        d.setCancelable(true);
        LinearLayout r = new LinearLayout(a);
        r.setGravity(Gravity.CENTER_VERTICAL);
        if (Ui.zegarek) r.setOrientation(LinearLayout.VERTICAL);    // zegarek: przyciski jeden pod drugim, na cala szerokosc
        TextView igDol = null;
        if (ignoruj != null) {
            TextView ig = Ui.tekst(a, Teksty.t(j, "ignore_ver"), 13.5f, Ui.SZARY, true);
            ig.setPadding(Ui.dp(a, 4), Ui.dp(a, 10), Ui.dp(a, 10), Ui.dp(a, 10));
            ig.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ignoruj.run();
                    d.dismiss();
                }
            });
            igDol = ig;
        }
        if (!Ui.zegarek) r.addView(new View(a), new LinearLayout.LayoutParams(0, 1, 1));
        TextView pozniej = Ui.przycisk(a, Teksty.t(j, "later"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        if (!Ui.zegarek) {
            r.addView(pozniej);
            r.addView(new View(a), new LinearLayout.LayoutParams(Ui.dp(a, 8), 1));
        }
        TextView glownyPrz = Ui.przycisk(a, glowny != null ? glowny : Teksty.t(j, "update_btn"), true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (test) {
                    postep(a, new boolean[1]);
                    return;
                }
                Pobieranie.przygotuj(a, zadanie, new Runnable() {
                    @Override
                    public void run() {
                        postep(a, new boolean[1]);
                    }
                });
            }
        });
        if (Ui.zegarek) {
            r.addView(glownyPrz, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pp.topMargin = Ui.dp(a, 8);
            r.addView(pozniej, pp);
        } else {
            r.addView(glownyPrz);
        }
        dol.addView(r);
        if (igDol != null) {
            igDol.setGravity(Gravity.CENTER);
            dol.addView(igDol, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    /** Etap pobierania/instalacji w tym samym oknie. */
    private void postep(final Activity a, final boolean[] przerwij) {
        final String j = Gra.jezyk;
        dol.removeAllViews();
        d.setCancelable(false);
        final TextView etap = Ui.tekst(a, Teksty.t(j, "st_downloading"), 12, Ui.AKCENT, true);
        etap.setLetterSpacing(0.1f);
        dol.addView(etap);
        LinearLayout r = new LinearLayout(a);
        r.setPadding(0, Ui.dp(a, 6), 0, 0);
        final TextView opis = Ui.tekst(a, Teksty.t(j, "in_progress"), 14, Ui.BIALY, false);
        r.addView(opis, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final TextView proc = Ui.tekst(a, "", 14, Ui.BIALY, true);
        r.addView(proc);
        dol.addView(r);
        final PasekFali pasek = new PasekFali(a);
        pasek.ustaw(-1);
        dol.addView(pasek, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(a, 18)));
        final TextView mb = Ui.tekst(a, " ", 12, Ui.SZARY, false);
        dol.addView(mb);
        LinearLayout pr = new LinearLayout(a);
        pr.setGravity(Gravity.END);
        pr.setPadding(0, Ui.dp(a, 10), 0, 0);
        final TextView anuluj = Ui.przycisk(a, Teksty.t(j, "cancel"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                przerwij[0] = true;
            }
        });
        pr.addView(anuluj);
        dol.addView(pr);

        if (zadanie != null && zadanie.gra) {
            // gra: mozna wyjsc z Clienta - pobieranie idzie dalej, postep w powiadomieniu
            final TextView ukryj = Ui.przycisk(a, Teksty.t(j, "hide"), false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    d.dismiss();
                }
            });
            pr.addView(ukryj, 0);
            pr.addView(new View(a), 1, new LinearLayout.LayoutParams(Ui.dp(a, 8), 1));
            if (!Pobieranie.mamPowiadomienia(a) && (zadanie.metoda == Pobieranie.ROOT || zadanie.metoda == Pobieranie.SHIZUKU)) {
                Pobieranie.dajSobiePowiadomienia(a, zadanie.metoda);     // root/Shizuku: bez pytania
            } else if (!Pobieranie.mamPowiadomienia(a) && !Gra.ustawieniaAplikacji(a).getBoolean("pyt_powiad", false)) {
                Gra.ustawieniaAplikacji(a).edit().putBoolean("pyt_powiad", true).apply();
                a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 78);
            }
        }
        final Pobieranie.Postep p0 = new Pobieranie.Postep() {
            @Override
            public void etap(int e) {
                String[] k = {"st_downloading", "st_verifying", "st_installing", "st_installing"};
                etap.setText(Teksty.t(j, k[e]));
                if (e == POTWIERDZ) opis.setText(Teksty.t(j, "st_confirm"));
                else opis.setText(Teksty.t(j, "in_progress"));
                if (e != POBIERANIE) {
                    anuluj.setVisibility(View.INVISIBLE);    // instalacji nie da sie przerwac w polowie
                    proc.setText("");
                    mb.setText(" ");
                }
            }

            @Override
            public void pasek(float f, long zr, long cal) {
                pasek.ustaw(f);
                proc.setText(f < 0 ? "" : Math.round(f * 100) + "%");
                if (cal > 0) mb.setText(String.format(java.util.Locale.ROOT, "%.1f / %.1f MB", zr / 1048576.0, cal / 1048576.0));
            }

            @Override
            public void koniec(boolean ok, String blad, boolean anulowano) {
                if (!d.isShowing()) return;
                if (anulowano) {
                    przerwij[0] = false;
                    przyciski(a);
                    return;
                }
                if (ok && !test) Pobieranie.zapamietajLatke(a, zadanie);
                wynik(a, ok, blad);
            }
        };
        final Pobieranie.Postep p = zadanie != null && zadanie.gra ? UslugaPobierania.owin(a, zadanie, ikona, przerwij, test, p0) : p0;
        if (test) {
            udawaj(p, przerwij);
            return;
        }
        Pobieranie.start(a, zadanie, p, przerwij);
    }

    private void wynik(final Activity a, boolean ok, String blad) {
        final String j = Gra.jezyk;
        dol.removeAllViews();
        d.setCancelable(true);
        TextView e = Ui.tekst(a, Teksty.t(j, ok ? "st_done" : "st_error"), 12, ok ? 0xFF2ECC71 : 0xFFE74C3C, true);
        e.setLetterSpacing(0.1f);
        dol.addView(e);
        TextView o = Ui.tekst(a, ok ? "✓  " + Teksty.t(j, "dl_done") : blad, 14, Ui.BIALY, false);
        o.setPadding(0, Ui.dp(a, 6), 0, 0);
        dol.addView(o);
        if (!ok && blad != null && zadanie != null && Gra.P134.equals(zadanie.pakiet) && blad.startsWith(Teksty.t(j, "dl_official"))) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Ui.dp(a, 12);
            dol.addView(Ui.przycisk(a, Teksty.t(j, "left_btn"), true, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    d.dismiss();
                    Pozostalosci.start(a, Pozostalosci.PYTAJ);
                }
            }), lp);
        }
        LinearLayout r = new LinearLayout(a);
        r.setGravity(Gravity.END);
        r.setPadding(0, Ui.dp(a, 12), 0, 0);
        if (!ok) {
            r.addView(Ui.przycisk(a, Teksty.t(j, "retry"), false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    przyciski(a);
                }
            }));
            r.addView(new View(a), new LinearLayout.LayoutParams(Ui.dp(a, 8), 1));
        }
        r.addView(Ui.przycisk(a, Teksty.t(j, "close"), ok, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        }));
        dol.addView(r);
        if (calosc != null) calosc.post(new Runnable() {
            @Override
            public void run() {
                calosc.fullScroll(View.FOCUS_DOWN);     // wynik i przyciski od razu widoczne
            }
        });
        if (ok && poInstalacji != null) poInstalacji.run();
    }

    /** Menu debug: animacja bez pobierania. */
    private void udawaj(final Pobieranie.Postep p, final boolean[] przerwij) {
        final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        final long start = System.currentTimeMillis();
        h.post(new Runnable() {
            @Override
            public void run() {
                if (przerwij[0]) {
                    p.koniec(false, null, true);
                    return;
                }
                float f = (System.currentTimeMillis() - start) / 40000f;   // 40 s - zeby zdazyc wyjsc z Clienta
                if (f < 1f) {
                    p.pasek(f, (long) (f * 380e6), (long) 380e6);
                    h.postDelayed(this, 100);
                } else if (f < 1.25f) {
                    p.etap(Pobieranie.Postep.INSTALOWANIE);
                    p.pasek(-1, 0, 0);
                    h.postDelayed(this, 300);
                } else {
                    p.koniec(true, null, false);
                }
            }
        });
    }

    /** Opakowanie ograniczajace wysokosc (lista zmian nie wypycha przyciskow poza ekran). */
    private static final class Ograniczony extends android.widget.FrameLayout {
        private final int maks;

        Ograniczony(android.content.Context c, View v, int maks) {
            super(c);
            this.maks = maks;
            addView(v);
        }

        @Override
        protected void onMeasure(int w, int h) {
            super.onMeasure(w, MeasureSpec.makeMeasureSpec(maks, MeasureSpec.AT_MOST));
        }
    }
}
