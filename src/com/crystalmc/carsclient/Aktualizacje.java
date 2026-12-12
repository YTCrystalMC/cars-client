package com.crystalmc.carsclient;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Aktualizacje Cars Client. Zrodla (kolejno): GitHub -> MediaFire -> MEGA. Linki beda dodane po wydaniu aplikacji -
 * do tego czasu "Sprawdz teraz" tylko o tym informuje. Okno aktualizacji (styl Orion) mozna obejrzec w menu debug.
 */
final class Aktualizacje {
    static final String[] ZRODLA = {"GitHub", "MediaFire", "MEGA"};
    /** Linki do pliku z informacja o najnowszej wersji (puste = jeszcze nieustawione). */
    static final String[] LINKI = {"", "", ""};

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

    /** "Sprawdz teraz". */
    static void sprawdz(Activity a) {
        Gra.ustawieniaAplikacji(a).edit().putLong("akt_czas", System.currentTimeMillis()).apply();
        if (!zrodlaUstawione()) {
            Ui.info(a, Teksty.t(Gra.jezyk, "sources_soon"));
            return;
        }
        Ui.komunikat(a, Teksty.t(Gra.jezyk, "up_to_date"));
    }

    /**
     * Okno "Dostepna aktualizacja". test = true: przykladowe dane, pobieranie tylko udawane (menu debug).
     */
    static void okno(final Activity a, String nowa, String[] zmiany, String rozmiar, String zrodlo, String data, final boolean test) {
        final String j = Gra.jezyk;
        final Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout k = new LinearLayout(a);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(Ui.dp(a, 20), Ui.dp(a, 18), Ui.dp(a, 20), Ui.dp(a, 16));
        k.setBackground(Ui.ksztalt(a, Ui.KARTA, 20, Ui.OBRYS, 1));
        k.setLayoutDirection(Teksty.rtl(j) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        LinearLayout gora = new LinearLayout(a);
        gora.setGravity(Gravity.CENTER_VERTICAL);
        ImageView ik = new ImageView(a);
        ik.setImageResource(R.drawable.logo_k);
        gora.addView(ik, new LinearLayout.LayoutParams(Ui.dp(a, 52), Ui.dp(a, 52)));
        LinearLayout kol = new LinearLayout(a);
        kol.setOrientation(LinearLayout.VERTICAL);
        kol.setPaddingRelative(Ui.dp(a, 14), 0, 0, 0);
        kol.addView(Ui.tekst(a, Teksty.t(j, "update_title"), 19, Ui.BIALY, true));
        SpannableStringBuilder w = new SpannableStringBuilder("Cars Client " + wersjaAplikacji(a) + "  →  ");
        int s = w.length();
        w.append(nowa);
        w.setSpan(new ForegroundColorSpan(Ui.AKCENT), s, w.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        w.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), s, w.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView wt = Ui.tekst(a, "", 14, Ui.SZARY, false);
        wt.setText(w);
        kol.addView(wt);
        gora.addView(kol);
        k.addView(gora);

        StringBuilder lista = new StringBuilder();
        for (String z : zmiany) lista.append(lista.length() > 0 ? "\n" : "").append("•  ").append(z);
        TextView lt = Ui.tekst(a, lista.toString(), 14, Ui.BIALY, false);
        lt.setLineSpacing(Ui.dp(a, 3), 1f);
        lt.setPadding(Ui.dp(a, 2), Ui.dp(a, 14), 0, Ui.dp(a, 12));
        k.addView(lt);

        LinearLayout info = new LinearLayout(a);
        info.addView(Ui.chip(a, Teksty.t(j, "size") + ": " + rozmiar, false));
        View o1 = new View(a);
        info.addView(o1, new LinearLayout.LayoutParams(Ui.dp(a, 6), 1));
        info.addView(Ui.chip(a, Teksty.t(j, "source") + ": " + zrodlo, false));
        View o2 = new View(a);
        info.addView(o2, new LinearLayout.LayoutParams(Ui.dp(a, 6), 1));
        info.addView(Ui.chip(a, data, false));
        k.addView(info);

        final FrameLayout pasek = new FrameLayout(a);
        pasek.setBackground(Ui.ksztalt(a, Ui.TLO2, 3, 0, 0));
        final View wypelnienie = new View(a);
        wypelnienie.setBackground(Ui.ksztalt(a, Ui.AKCENT, 3, 0, 0));
        pasek.addView(wypelnienie, new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(a, 6));
        pp.topMargin = Ui.dp(a, 14);
        pasek.setVisibility(View.GONE);
        k.addView(pasek, pp);

        LinearLayout dol = new LinearLayout(a);
        dol.setGravity(Gravity.END);
        dol.setPadding(0, Ui.dp(a, 16), 0, 0);
        TextView pozniej = Ui.przycisk(a, Teksty.t(j, "later"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                d.dismiss();
            }
        });
        dol.addView(pozniej);
        View o3 = new View(a);
        dol.addView(o3, new LinearLayout.LayoutParams(Ui.dp(a, 8), 1));
        final TextView pobierz = Ui.przycisk(a, Teksty.t(j, "update_install"), true, null);
        pobierz.setOnClickListener(new View.OnClickListener() {
            boolean pobrano = false;

            @Override
            public void onClick(View v) {
                if (pobrano) {
                    d.dismiss();
                    if (test) Ui.komunikat(a, "Test – nothing was installed");
                    return;
                }
                if (!test) {
                    Ui.info(a, Teksty.t(j, "sources_soon"));
                    return;
                }
                pobierz.setEnabled(false);
                pasek.setVisibility(View.VISIBLE);
                ValueAnimator an = ValueAnimator.ofFloat(0f, 1f);
                an.setDuration(2400);
                an.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator x) {
                        float f = (Float) x.getAnimatedValue();
                        ViewGroup.LayoutParams lp = wypelnienie.getLayoutParams();
                        lp.width = Math.round(pasek.getWidth() * f);
                        wypelnienie.setLayoutParams(lp);
                        pobierz.setText(Math.round(f * 100) + " %");
                        if (f >= 1f) {
                            pobrano = true;
                            pobierz.setEnabled(true);
                            pobierz.setText(Teksty.t(j, "install"));
                        }
                    }
                });
                an.start();
            }
        });
        dol.addView(pobierz);
        k.addView(dol);

        d.setContentView(k);
        Window okno = d.getWindow();
        if (okno != null) {
            okno.setBackgroundDrawable(new ColorDrawable(0));
            int sz = Math.min(a.getResources().getDisplayMetrics().widthPixels - Ui.dp(a, 32), Ui.dp(a, 440));
            okno.setLayout(sz, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
        if (okno != null) {
            int sz = Math.min(a.getResources().getDisplayMetrics().widthPixels - Ui.dp(a, 32), Ui.dp(a, 440));
            okno.setLayout(sz, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    static String wersjaAplikacji(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Throwable e) {
            return "1.0";
        }
    }
}
