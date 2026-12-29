package com.crystalmc.carsclient;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Okno przed startem gry (gra otwiera je sama, takze z ikony; "Graj" w aplikacji - od razu). Zwykle tylko "Synchronizuje..." i gra;
 * pyta, gdy: jeszcze nie wybrano zapisu, nie ma internetu / konto odlaczone (chmura szara), albo zapisy sie roznia.
 */
public final class ChmuraStartActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private String pakiet;
    private Chmura.Stop stop = new Chmura.Stop();
    private int proba;                    // odpowiedzi starszych prob sa ignorowane
    private boolean zmiana;               // otwarte z opcji gry ("Zmien zapis"): zawsze pytamy

    private static String t(String k) {
        return Teksty.t(Gra.jezyk, k);
    }

    static Intent intent(Context c, String pakiet, boolean zmiana) {
        return new Intent(c, ChmuraStartActivity.class).putExtra("pakiet", pakiet).putExtra("zmiana", zmiana)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Gra.wczytaj(this);
        Ui.zastosuj(this);
        getWindow().getDecorView().setBackgroundColor(0xFF0D1017);
        String p = getIntent().getStringExtra("pakiet");
        pakiet = Chmura.obsluguje(p) ? p : Gra.P134;
        zmiana = getIntent().getBooleanExtra("zmiana", false);
        if (Gra.stan(this) == Gra.BRAK_GRY) {
            finish();
            return;
        }
        zacznij();
    }

    @Override
    public void onWindowFocusChanged(boolean f) {
        super.onWindowFocusChanged(f);
        if (f) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }

    @Override
    public void onBackPressed() {
        anuluj();
        super.onBackPressed();
    }

    private void anuluj() {
        proba++;
        Chmura.wolnoZamknac = false;
        synchronized (stop) {
            stop.stop = true;
        }
    }

    // ------------------------------------------------------------------ przebieg

    private interface Zadanie {
        Object zrob(Context c) throws Exception;
    }

    private interface Potem {
        void gotowe(Object w, Throwable blad);
    }

    private void wTle(final Zadanie z, final Potem p) {
        final int moja = ++proba;
        final Context c = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                Object w = null;
                Throwable b = null;
                try {
                    w = z.zrob(c);
                } catch (Throwable e) {
                    b = e;
                }
                final Object ww = w;
                final Throwable bb = b;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (moja == proba && !isFinishing()) p.gotowe(ww, bb);
                    }
                });
            }
        }, "cfal-chmura-start").start();
    }

    private void zacznij() {
        int tr = Chmura.tryb(this, pakiet), co = zmiana ? Chmura.zadany(this) : 0;
        if (co == ChmuraDostawca.NAPRAW) {       // "Napraw" w okienku w grze
            otworzChmure();
            return;
        }
        if (co == Chmura.TELEFON || co == Chmura.CHMURA) wybierz(co);          // wybrane w okienku w grze
        else if (co == ChmuraDostawca.WYSLIJ) wyslijIGraj();
        else if (zmiana && !Chmura.wlaczona(this, pakiet)) {
            startActivity(new Intent(this, ChmuraActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
        } else if (zmiana || tr == Chmura.BRAK) wybor(null);
        else if (tr == Chmura.CHMURA) synchronizuj();
        else if (Chmura.wroci(this, pakiet) && Dysk.siec(this)) wybor(null);   // ostatnio chmura byla niedostepna
        else graj();
    }

    /** Ekran chmury w Cars Client (tam jest czerwona karta "Zaloguj sie ponownie"). */
    private void otworzChmure() {
        startActivity(new Intent(this, ChmuraActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }

    /** Okno z opcji gry: gra czeka pod spodem. */
    private View.OnClickListener wroc() {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                anuluj();
                finish();
            }
        };
    }

    private void synchronizuj() {
        final Chmura.Stop s = stop = new Chmura.Stop();
        czekaj(t("cl_syncing"), true);
        wTle(new Zadanie() {
            @Override
            public Object zrob(Context c) throws Exception {
                return Chmura.synchronizuj(c, pakiet, s);
            }
        }, new Potem() {
            @Override
            public void gotowe(Object o, Throwable e) {
                if (e instanceof Dysk.Pelno) pelno();
                else if (e != null) wybor(e);
                else if (((Chmura.Wynik) o).co == Chmura.KONFLIKT) konflikt((Chmura.Wynik) o);
                else graj();
            }
        });
    }

    /**
     * Ktorym zapisem grac: telefon albo chmura. Bez internetu / z odlaczonym kontem karta chmury jest szara i nie da sie jej wybrac
     * (wyjatek: telefon nie ma swojego zapisu - wtedy zostaje ostatnia kopia z chmury).
     * znany = blad z nieudanej synchronizacji (nie sprawdzamy drugi raz).
     */
    private void wybor(Throwable znany) {
        wybor(znany, false);
    }

    /** wraca = internet wlasnie sie wlacza ("Sprobuj ponownie", siecWraca): chwile czekamy na polaczenie, zanim powiemy, ze go nie ma. */
    private void wybor(final Throwable znany, final boolean wraca) {
        czekaj(t("cl_checking"), false);
        wTle(new Zadanie() {
            @Override
            public Object zrob(Context c) throws Exception {
                byte[] tel = Chmura.zapisTelefonu(c, pakiet), ch = Chmura.zapisChmury(c, pakiet);
                Object[] w = {tel == null ? null : KopiaInfo.odczytaj(tel), ch == null ? null : KopiaInfo.odczytaj(ch), null, znany};
                try {
                    if (!Dysk.polaczony(c)) throw new Dysk.Odlaczone("no account");
                    for (int i = 0; wraca && i < 16 && !Dysk.siec(c); i++) Thread.sleep(250);
                    for (int i = 0; znany == null; i++) {
                        try {
                            w[2] = Chmura.najnowszy(c);
                            break;
                        } catch (java.io.IOException e) {      // siec juz jest, ale dopiero sie rozkreca
                            if (e instanceof Dysk.Odlaczone || !wraca || i >= 2 || !Dysk.siec(c)) throw e;
                            Thread.sleep(1200);
                        }
                    }
                } catch (Throwable e) {
                    w[3] = e;
                }
                return w;
            }
        }, new Potem() {
            @Override
            public void gotowe(Object o, Throwable e) {
                if (e != null) {
                    blad(e);
                    return;
                }
                Object[] w = (Object[]) o;
                final KopiaInfo tel = (KopiaInfo) w[0], ch = (KopiaInfo) w[1];
                final Dysk.Wpis n = (Dysk.Wpis) w[2];
                if (tel == null && ch == null && n == null) {       // nowy gracz: pierwszy zapis powstanie w grze
                    graj();
                    return;
                }
                if (w[3] != null) DziennikChmury.dopisz(ChmuraStartActivity.this, "start window: cloud unavailable, " + DziennikChmury.blad((Throwable) w[3]));
                final boolean brak = w[3] != null, odl = w[3] instanceof Dysk.Odlaczone, szara = brak && tel != null && !Chmura.jestCo(ch), offline = brak && !odl && !Dysk.siec(ChmuraStartActivity.this), mimo = brak && Chmura.jestCo(ch), pusta = !brak && n == null && ch == null;
                int tr = Chmura.tryb(ChmuraStartActivity.this, pakiet);
                boolean uzTel = zmiana && tr == Chmura.TELEFON, uzCh = zmiana && tr == Chmura.CHMURA;
                LinearLayout l = okno(t("cl_which"), odl ? t("cl_off") + "\n" + TekstyGoogle.rozlaczone(true) : brak ? (offline ? TekstyGoogle.t(TekstyGoogle.OFFLINE) : t("cl_offline")) + (mimo ? "\n" + TekstyGoogle.t(TekstyGoogle.WYSLE_SIE) : "") : null);
                LinearLayout r = rzad(l);
                if (tel != null) karta(r, R.drawable.chm_telefon, t("cl_phone"), tel, null, szara || tr != Chmura.CHMURA, false, uzTel ? t("cl_used") : brak ? TekstyGoogle.t(TekstyGoogle.LOKALNIE) : t("cl_pick"), uzTel ? wroc() : new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Chmura.ustawWroci(ChmuraStartActivity.this, pakiet, brak && Chmura.tryb(ChmuraStartActivity.this, pakiet) == Chmura.CHMURA);
                        wybierz(Chmura.TELEFON);
                    }
                });
                if (odl) {        // konto przestalo dzialac: czerwona karta i od razu "Napraw", nigdy "Uzywany"
                    czerwona = true;
                    karta(r, R.drawable.chm_chmura, t("cl_cloud"), ch, TekstyGoogle.t(TekstyGoogle.NIE_SYNCH), false, false, TekstyGoogle.t(TekstyGoogle.NAPRAW), new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            otworzChmure();
                        }
                    });
                    czerwona = false;
                } else {
                String d = brak ? t(odl ? "cl_off" : Dysk.siec(ChmuraStartActivity.this) ? "cl_offline" : "cl_nonet") : n != null ? Chmura.skad(n, Gra.jezyk) : pusta ? t("cl_empty_d") : null;
                karta(r, R.drawable.chm_chmura, t(pusta ? "cl_empty" : "cl_cloud"), n != null ? n.info : ch, d, !szara && tr == Chmura.CHMURA, szara,
                        szara ? t("cl_unav") : pusta ? t("cl_send") : uzCh ? t("cl_used") : mimo ? TekstyGoogle.t(TekstyGoogle.MIMO_TO) : t("cl_pick"), szara ? null : uzCh ? wroc() : new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (pusta) wyslijIGraj();
                        else wybierz(Chmura.CHMURA);
                    }
                });
                }
                LinearLayout s = new LinearLayout(ChmuraStartActivity.this);
                s.setGravity(Gravity.CENTER);
                l.addView(s, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                if (zmiana) stopka(s, t("cl_back"), wroc());
                else if (odl && mimo) stopka(s, TekstyGoogle.t(TekstyGoogle.MIMO_TO), new View.OnClickListener() {      // jest tylko kopia z chmury: grac nia mozna, wysle sie po naprawieniu
                    @Override
                    public void onClick(View v) {
                        wybierz(Chmura.CHMURA);
                    }
                });
                if (brak && !odl) stopka(s, t("cl_retry"), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        wybor(null, true);
                    }
                });
                if (brak && !odl && !Dysk.siec(ChmuraStartActivity.this)) siecWraca(proba);
                else if (brak && !odl && !"skipped".equals(((Throwable) w[3]).getMessage())) stopka(s, t("report"), zglos((Throwable) w[3]));      // internet jest, a chmura nie dziala
                if (zmiana && !odl) stopka(s, t("cl_open"), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(new Intent(ChmuraStartActivity.this, ChmuraActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                        finish();
                    }
                });
            }
        });
    }

    /** Okno "brak internetu" samo sie odswieza, gdy internet wroci (dopoki gracz niczego nie wybral). */
    private void siecWraca(final int ktora) {
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (ktora != proba || isFinishing()) return;
                if (Dysk.siec(ChmuraStartActivity.this)) wybor(null, true);
                else siecWraca(ktora);
            }
        }, 1000);
    }

    private void wybierz(final int co) {
        Chmura.wolnoZamknac = true;
        czekaj(t(co == Chmura.CHMURA ? "cl_syncing" : "cl_loading"), false);
        final Chmura.Stop s = stop = new Chmura.Stop();
        final boolean[] pelno = {false};
        wTle(new Zadanie() {
            @Override
            public Object zrob(Context c) throws Exception {
                Chmura.Wynik w = null;
                if (co == Chmura.CHMURA) {
                    try {
                        w = Chmura.synchronizuj(c, pakiet, s);
                    } catch (Throwable e) {
                        if (Chmura.zapisChmury(c, pakiet) == null) throw e;      // bez internetu gramy tym, co jest na telefonie
                        pelno[0] = e instanceof Dysk.Pelno;
                    }
                }
                Chmura.przelacz(c, pakiet, co);
                return w;
            }
        }, new Potem() {
            @Override
            public void gotowe(Object o, Throwable e) {
                if (e != null) blad(e);
                else if (pelno[0]) pelno();
                else if (o != null && ((Chmura.Wynik) o).co == Chmura.KONFLIKT) konflikt((Chmura.Wynik) o);
                else graj();
            }
        });
    }

    private void wyslijIGraj() {
        Chmura.wolnoZamknac = true;
        czekaj(t("cl_sending"), false);
        wTle(new Zadanie() {
            @Override
            public Object zrob(Context c) throws Exception {
                Chmura.wyslijTelefon(c, pakiet);
                Chmura.przelacz(c, pakiet, Chmura.CHMURA);
                return null;
            }
        }, new Potem() {
            @Override
            public void gotowe(Object o, Throwable e) {
                if (e != null) blad(e);
                else graj();
            }
        });
    }

    private void konflikt(final Chmura.Wynik w) {
        LinearLayout l = okno(t("cl_conflict"), t("cl_conflict_d"));
        LinearLayout r = rzad(l);
        KopiaInfo tu = KopiaInfo.odczytaj(w.tutaj);
        boolean nowszyTu = tu.grane <= 0 || tu.grane >= w.chmura.czas;      // zielona ramka = ostatnio grany
        karta(r, R.drawable.chm_telefon, t("cl_this"), tu, tu.grane > 0 ? Chmura.skad(Dysk.toUrzadzenie(this), tu.grane, Gra.jezyk) : null, nowszyTu, false, t("cl_pick"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rozstrzygnij(w, true);
            }
        });
        karta(r, R.drawable.chm_chmura, t("cl_cloud"), w.chmura.info, Chmura.skad(w.chmura, Gra.jezyk), !nowszyTu, false, t("cl_pick"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rozstrzygnij(w, false);
            }
        });
        stopka(l, t("cl_later"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                graj();
            }
        });
    }

    private void rozstrzygnij(final Chmura.Wynik w, final boolean tutejszy) {
        czekaj(t(tutejszy ? "cl_sending" : "cl_loading"), false);
        wTle(new Zadanie() {
            @Override
            public Object zrob(Context c) throws Exception {
                Chmura.rozstrzygnij(c, pakiet, w, tutejszy);
                return null;
            }
        }, new Potem() {
            @Override
            public void gotowe(Object o, Throwable e) {
                if (e instanceof Chmura.Zmienilo) zacznij();
                else if (e != null) blad(e);
                else graj();
            }
        });
    }

    private View.OnClickListener zglos(final Throwable e) {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Raport.wyslij(ChmuraStartActivity.this, "Error: cloud before the game: " + DziennikChmury.blad(e), null);
            }
        };
    }

    /** Na koncie Google nie ma miejsca: mozna grac (postep zostaje na urzadzeniu), zwolnic miejsce albo zmienic konto. */
    private void pelno() {
        LinearLayout l = okno(t("cl_full"), t("cl_full_d"));
        ((TextView) l.getChildAt(0)).setTextColor(0xFFFF6B6B);
        LinearLayout r = rzad(l);
        przycisk(r, t("cl_play_now"), true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                graj();
            }
        });
        przycisk(r, t("cl_free"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Miejsce.zwolnij(ChmuraStartActivity.this);
            }
        });
        przycisk(r, t("cl_change"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ChmuraStartActivity.this, ChmuraActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                finish();
            }
        });
        stopka(l, t("cl_retry"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                zacznij();
            }
        });
    }

    private void blad(Throwable e) {
        if (e instanceof Dysk.Pelno) {
            pelno();
            return;
        }
        LinearLayout l = okno(t("failed"), String.valueOf(e.getMessage()));
        LinearLayout r = rzad(l);
        przycisk(r, t("cl_retry"), true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                zacznij();
            }
        });
        przycisk(r, t("cl_play_now"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                graj();
            }
        });
        DziennikChmury.dopisz(this, "start window: error, " + DziennikChmury.blad(e));
        stopka(l, t("report"), zglos(e));
    }

    /** Gra moze jeszcze dzialac w tle (np. nic sie nie zmienilo na Dysku): drugie okno w tym samym procesie = szary ekran, wiec najpierw ja zamykamy. */
    private void graj() {
        wTle(new Zadanie() {
            @Override
            public Object zrob(Context c) {
                android.os.Bundle b = Gra.wywolaj(c, pakiet, "odczyt", null);
                if (b != null && b.getBoolean("dziala")) Gra.wywolaj(c, pakiet, "zamknij", null);
                return null;
            }
        }, new Potem() {
            @Override
            public void gotowe(Object o, Throwable e) {
                uruchom();
            }
        });
    }

    private void uruchom() {
        anuluj();
        Chmura.przerwijTlo();
        Intent i = getPackageManager().getLaunchIntentForPackage(pakiet);
        if (i != null) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            i.putExtra("cfal_chmura_ok", true);
            try {
                startActivity(i);
            } catch (Throwable ignored) {
            }
        }
        finish();
    }

    // ------------------------------------------------------------------ wyglad (ciemne, na tle z gry)

    private LinearLayout okno(String tytul, String opis) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView n = Ui.tekst(this, tytul, 25, 0xFFFFFFFF, true);
        n.setGravity(Gravity.CENTER);
        n.setShadowLayer(Ui.dp(this, 3), 0, Ui.dp(this, 1), 0xB0000000);
        ChmuraEkran.czcionkaGry(n);
        l.addView(n, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (opis != null) {
            TextView o = Ui.tekst(this, opis, 13.5f, 0xFFD5DBE3, false);
            o.setGravity(Gravity.CENTER);
            o.setPadding(0, Ui.dp(this, 4), 0, 0);
            l.addView(o, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        FrameLayout f = new FrameLayout(this);
        f.setPadding(Ui.dp(this, 16), Ui.dp(this, 8), Ui.dp(this, 16), Ui.dp(this, 8));
        int szer = Math.min(getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 32), Ui.dp(this, 620));
        f.addView(l, new FrameLayout.LayoutParams(szer, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        sv.addView(f, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout tlo = new FrameLayout(this);
        ImageView im = new ImageView(this);
        im.setImageResource(Gra.TLA_WERSJI[Math.max(0, Gra.nrWersji(Chmura.WERSJA))]);
        im.setScaleType(ImageView.ScaleType.CENTER_CROP);
        tlo.addView(im, Ui.pelny());
        View cien = new View(this);
        cien.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xE80D1017, 0xB80D1017}));
        tlo.addView(cien, Ui.pelny());
        tlo.addView(sv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        setContentView(tlo);
        Ui.kierunek(this);
        return l;
    }

    private void czekaj(String s, boolean pomin) {
        LinearLayout l = okno(s, null);
        android.widget.ProgressBar p = new android.widget.ProgressBar(this);
        p.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(Ui.AKCENT));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44));
        lp.topMargin = Ui.dp(this, 16);
        l.addView(p, lp);
        if (pomin) stopka(l, t("cl_skip"), new View.OnClickListener() {       // nie czekamy na chmure: jak bez internetu
            @Override
            public void onClick(View v) {
                anuluj();
                wybor(new java.io.IOException("skipped"));
            }
        });
    }

    private LinearLayout rzad(LinearLayout l) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_HORIZONTAL);
        r.setOrientation(getResources().getConfiguration().screenWidthDp >= 480 ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 12);
        l.addView(r, lp);
        return r;
    }

    private LinearLayout.LayoutParams kolumna(LinearLayout r) {
        boolean poziomo = r.getOrientation() == LinearLayout.HORIZONTAL, pierwszy = r.getChildCount() == 0;
        LinearLayout.LayoutParams lp = poziomo ? new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (!pierwszy && poziomo) lp.setMarginStart(Ui.dp(this, 14));
        else if (!pierwszy) lp.topMargin = Ui.dp(this, 10);
        return lp;
    }

    private void przycisk(LinearLayout r, String s, boolean akcent, View.OnClickListener k) {
        Ui.zastosuj(this, true);
        r.addView(Ui.przycisk(this, s, akcent, k), kolumna(r));
        Ui.zastosuj(this);
    }

    private void stopka(LinearLayout l, String s, View.OnClickListener k) {
        TextView t = Ui.tekst(this, s, 14.5f, 0xFFD5DBE3, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 6));
        t.setOnClickListener(k);
        l.addView(t, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private boolean czerwona;      // nastepna karta(): konto wymaga naprawy

    /** szara = niedostepna: bez kolorow i bez klikania. */
    private void karta(LinearLayout r, int obraz, String nazwa, KopiaInfo k, String dopisek, boolean wyb, boolean szara, String napis, View.OnClickListener klik) {
        Ui.zastosuj(this, true);       // okno jest zawsze ciemne (tlo z gry), takze przy jasnym motywie
        LinearLayout w = new LinearLayout(this);
        w.setOrientation(LinearLayout.VERTICAL);
        w.setGravity(Gravity.CENTER_HORIZONTAL);
        w.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 14));
        w.setBackground(czerwona ? Ui.ksztalt(this, 0xF0381C1F, 22, Ui.CZERWONY, 2.5f) : Ui.ksztalt(this, wyb ? 0xF01E3326 : 0xE620252E, 22, wyb ? Ui.AKCENT : 0x33FFFFFF, wyb ? 2f : 1.5f));
        ImageView o = new ImageView(this);
        o.setImageResource(obraz);
        o.setScaleType(ImageView.ScaleType.FIT_CENTER);
        w.addView(o, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, r.getOrientation() == LinearLayout.VERTICAL ? 82
                : Math.max(48, Math.min(82, 82 - (400 - getResources().getConfiguration().screenHeightDp))))));      // niski ekran: zeby zmiescily sie napisy na dole
        TextView n = Ui.tekst(this, nazwa, 18, 0xFFFFFFFF, true);
        n.setGravity(Gravity.CENTER);
        n.setPadding(0, Ui.dp(this, 5), 0, 0);
        w.addView(n);
        int szer = Math.min(getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 32), Ui.dp(this, 620));
        if (r.getOrientation() == LinearLayout.HORIZONTAL) szer = (szer - Ui.dp(this, 14)) / 2;
        ChmuraEkran.staty(this, w, k, szer - Ui.dp(this, 28));
        if (dopisek != null) {
            TextView d = Ui.tekst(this, dopisek, czerwona ? 14 : 12.5f, czerwona ? 0xFFFF8080 : 0xFFAAB4C0, szara || czerwona);
            d.setGravity(Gravity.CENTER);
            d.setPadding(0, Ui.dp(this, 6), 0, 0);
            w.addView(d);
        }
        w.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 10);
        TextView p = czerwona ? Ui.czerwony(this, napis, klik) : Ui.przycisk(this, napis, !szara, klik);
        p.setTextSize(15.5f);
        w.addView(p, lp);
        if (szara) {
            p.setClickable(false);
            ColorMatrix m = new ColorMatrix();
            m.setSaturation(0);
            Paint f = new Paint();
            f.setColorFilter(new ColorMatrixColorFilter(m));
            w.setLayerType(View.LAYER_TYPE_HARDWARE, f);
            w.setAlpha(0.6f);
        }
        r.addView(w, kolumna(r));
        Ui.zastosuj(this);
    }
}
