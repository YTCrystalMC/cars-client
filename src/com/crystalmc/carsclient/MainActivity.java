package com.crystalmc.carsclient;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.Locale;

/** Start: przycisk "Uruchom gre" z lista wersji, Twoj zapis (poziom/monety/diamenty), nowosci. */
public final class MainActivity extends Baza {
    private LinearLayout kartaZapisu;
    private ImageView strzalka;
    private PopupWindow lista;
    private int pokazanaWersja = -1;   // ktorej wersji zdjecie jest na karcie (do plynnej zmiany)

    @Override
    protected int zakladka() {
        return START;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (b == null) zGry(getIntent());
        Gra.ustawPakiet(this);
        Pobieranie.dajSobiePowiadomienia(this, Pobieranie.metoda(this));   // root/Shizuku juz wybrane: powiadomienia bez pytania
        Statystyki.wczytaj(this);
        if (b == null) {
            Aktualizacje.przyStarcie(this);              // GitHub: nowa wersja Clienta -> okno
            Pobieranie.wczytajListe(new Runnable() {     // R2: lista gier -> ewentualnie "AKTUALIZUJ" na Starcie
                @Override
                public void run() {
                    if (!isFinishing()) przebuduj();
                }
            });
        }
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        zGry(i);
    }

    /** Przycisk "Cars Client" w grze 1.1.0g podaje swoj pakiet - od razu wybieramy te wersje. */
    private static void zGry(Intent i) {
        String p = null;
        try {
            p = i.getStringExtra("cfal_gra");
        } catch (Throwable ignored) {
        }
        String os = Gra.wersjaOsobna(p);
        if (os != null) Gra.wybrana = os;
    }

    @Override
    protected void onResume() {
        super.onResume();
        odswiez();
        powitanie();
    }

    private void odswiez() {
        poSynchronizacji = false;
        Gra.wczytaj(this);
        zbuduj();
        final int t0 = Gra.tryb, w0 = Gra.wysokosc;
        Gra.synchronizuj(this, new Runnable() {
            @Override
            public void run() {
                if (Gra.tryb != t0 || Gra.wysokosc != w0) wypelnijZapis();
                Awaria.sprawdz(MainActivity.this);
                poSynchronizacji = true;
                pytanieMotyw();
            }
        });
        Statystyki.odswiez(this, new Runnable() {
            @Override
            public void run() {
                wypelnijZapis();
            }
        });
        Kategorie.codzienna(this);
        ChmuraKarta.sprawdz(this, new Runnable() {
            @Override
            public void run() {
                wypelnijZapis();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (lista != null) lista.dismiss();
    }

    @Override
    protected void przebuduj() {
        if (lista != null) lista.dismiss();
        zbuduj();
    }

    private void zbuduj() {
        boolean poz = poziomo();
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setFillViewport(true);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(poz ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        int m = Ui.dp(this, 12);
        kor.setPadding(m, m, m, m);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View hero = hero(poz);
        LinearLayout nowosci = nowosci();
        LinearLayout prawa = new LinearLayout(this);
        prawa.setOrientation(LinearLayout.VERTICAL);
        kartaZapisu = new LinearLayout(this);
        kartaZapisu.setOrientation(LinearLayout.VERTICAL);
        kartaZapisu.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        kartaZapisu.setBackground(Ui.ksztalt(this, Ui.KARTA, 14, Ui.OBRYS, 1));
        prawa.addView(kartaZapisu);
        wypelnijZapis();
        int st = Gra.stan(this);
        if (st == Gra.OK) {
            LinearLayout kop = Ui.wiersz(this, "💾", t("backup_now"), t("before_play"), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, KopieActivity.class));
                }
            });
            ((LinearLayout.LayoutParams) kop.getLayoutParams()).topMargin = Ui.dp(this, 10);
            prawa.addView(kop);
        } else if (st == Gra.OFICJALNA) {
            TextView of = Ui.tekst(this, Ui.emoji("ℹ", "💡") + "  " + t("official_hint"), 13, Ui.OSTRZ_TEKST, false);
            of.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            of.setBackground(Ui.klikalny(this, Ui.ksztalt(this, Ui.OSTRZ_TLO, 14, Ui.ZLOTY, 1.5f), 14));
            of.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ZapisyActivity.odRazuOficjalna = true;
                    Baza.idz(MainActivity.this, ZAPISY);
                }
            });
            LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            op.topMargin = Ui.dp(this, 10);
            prawa.addView(of, op);
        }
        TextView stopka = Ui.tekst(this, "Made by YTCrystalMC", 11, Ui.CIEMNOSZARY, false);
        stopka.setGravity(Gravity.CENTER);
        stopka.setPadding(0, Ui.dp(this, 12), 0, 0);

        if (Ui.zegarek) {
            // zegarek: bez paska nawigacji - zakladki jako lista pod zapisem; bez kafelkow nowosci
            kor.addView(hero);
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pp.topMargin = Ui.dp(this, 10);
            kor.addView(prawa, pp);
            View odstep = new View(this);
            kor.addView(odstep, new LinearLayout.LayoutParams(1, Ui.dp(this, 10)));
            String[] em = {"🎮", "📺", "💾", Ui.emoji("⚙️", "🔧")};
            String[] kl = {"nav_versions", "nav_display", "nav_saves", "settings"};
            final int[] cel = {WERSJE, EKRAN, ZAPISY, USTAWIENIA};
            for (int i = 0; i < 4; i++) {
                final int c = cel[i];
                String tyt = t(kl[i]);
                if (c == USTAWIENIA && Aktualizacje.czeka(this)) tyt += "  •";
                kor.addView(Ui.wiersz(this, em[i], tyt, null, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Baza.idz(MainActivity.this, c);
                    }
                }));
            }
            kor.addView(stopka);
        } else if (poz) {
            LinearLayout lewa = new LinearLayout(this);
            lewa.setOrientation(LinearLayout.VERTICAL);
            lewa.addView(hero);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 112));
            np.topMargin = Ui.dp(this, 10);
            lewa.addView(nowosci, np);
            kor.addView(lewa, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            prawa.addView(stopka);
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(Ui.dp(this, 214), ViewGroup.LayoutParams.WRAP_CONTENT);
            pp.setMarginStart(Ui.dp(this, 12));
            kor.addView(prawa, pp);
        } else {
            kor.addView(hero);
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pp.topMargin = Ui.dp(this, 12);
            kor.addView(prawa, pp);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 118));
            np.topMargin = Ui.dp(this, 12);
            kor.addView(nowosci, np);
            kor.addView(stopka);
        }
        setContentView(sv);
    }

    // ---------- duza karta z przyciskiem Start ----------

    private View hero(boolean poz) {
        FrameLayout h = new Ui.Ramka(this, 16);
        GradientDrawable tlo = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF1C2733, 0xFF2A1717});
        tlo.setCornerRadius(Ui.dp(this, 16));
        h.setBackground(tlo);
        h.setClipToOutline(true);
        // zdjecie zalezne od wersji wybranej w liscie pod strzalka; przy zmianie przenika z poprzedniego
        final int wer = Gra.wybranaWersja(this);
        if (pokazanaWersja >= 0 && Gra.TLA_WERSJI[pokazanaWersja] != Gra.TLA_WERSJI[wer]) h.addView(zdjecie(pokazanaWersja), Ui.pelny());
        ImageView obraz = zdjecie(wer);
        h.addView(obraz, Ui.pelny());
        if (pokazanaWersja >= 0 && pokazanaWersja != wer) {
            obraz.setAlpha(0f);
            obraz.animate().alpha(1f).setDuration(600).start();
        }
        pokazanaWersja = wer;
        View cien = new View(this);
        cien.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xA0000000, 0x00000000, 0x00000000}));
        h.addView(cien, Ui.pelny());
        // stala wysokosc: pionowa kreska (View z MATCH_PARENT) inaczej rozciaga przycisk na cala karte
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(Ui.zegarek ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT,
                Ui.dp(this, Ui.zegarek ? 58 : 68), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        int mz = Ui.zegarek ? 8 : 12;
        sp.setMargins(Ui.dp(this, mz), 0, Ui.dp(this, mz), Ui.dp(this, Ui.zegarek ? 8 : 14));   // na dole - zeby nie zaslaniac zdjecia
        h.addView(przyciskStart(), sp);
        h.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, Ui.zegarek ? 150 : poz ? 196 : 210)));
        return h;
    }

    private ImageView zdjecie(int wer) {
        ImageView o = new ImageView(this);
        o.setImageResource(Gra.TLA_WERSJI[wer]);
        o.setScaleType(ImageView.ScaleType.CENTER_CROP);
        return o;
    }

    /** Wybrana w liscie wersja, ktorej jeszcze nie ma (nie jest zainstalowana ani do pobrania). */
    private boolean wkrotce() {
        int wer = Gra.wybranaWersja(this);
        return !Gra.wydana(wer) && !Gra.WERSJE[wer].equals(Gra.wersjaGry(this));
    }

    private View przyciskStart() {
        final boolean wkrotce = wkrotce();
        final int st = Gra.stan(this);
        final boolean jest = st != Gra.BRAK_GRY;
        final org.json.JSONObject akt = wkrotce ? null : Pobieranie.aktualizacjaGry(this);
        final LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.HORIZONTAL);
        p.setMinimumWidth(Ui.zegarek ? 0 : Ui.dp(this, 290));
        p.setBackground(Ui.ksztalt(this, wkrotce ? Ui.mieszaj(Ui.AKCENT, 0xFF50545E, 0.75f) : Ui.AKCENT, 14, 0, 0));
        p.setElevation(Ui.dp(this, 6));

        LinearLayout glowny = new LinearLayout(this);
        glowny.setGravity(Gravity.CENTER_VERTICAL);
        glowny.setPaddingRelative(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 10));
        glowny.setBackground(Ui.klikalny(this, Ui.ksztalt(this, 0x00000000, 14, 0, 0), 14));
        ImageView ik = new Ui.Obraz(this, 10);
        if (wkrotce) ik.setImageResource(Gra.IKONY_WERSJI[Gra.wybranaWersja(this)]);
        else ik.setImageDrawable(ikonaGry());
        ik.setBackground(Ui.ksztalt(this, 0x33000000, 10, 0, 0));
        ik.setClipToOutline(true);
        LinearLayout.LayoutParams ikp = new LinearLayout.LayoutParams(Ui.dp(this, 46), Ui.dp(this, 46));
        ikp.setMarginEnd(Ui.dp(this, 12));
        glowny.addView(ik, ikp);
        if (Ui.zegarek) ik.setVisibility(View.GONE);     // zegarek: bez ikony - miejsce na napis
        LinearLayout kol = new LinearLayout(this);
        kol.setOrientation(LinearLayout.VERTICAL);
        kol.setPaddingRelative(Ui.dp(this, Ui.zegarek ? 4 : 0), 0, 0, 0);
        TextView tyt = Ui.tekst(this, t(wkrotce ? "soon" : akt != null ? "update_launch" : jest ? "launch" : "download_btn"), Ui.zegarek ? 17 : 20, Ui.NA_AKCENCIE, true);
        tyt.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tyt.setLetterSpacing(0.04f);
        tyt.setIncludeFontPadding(false);     // Android 5: z odstepami czcionki 2 linie nie mieszcza sie w 68 dp
        tyt.setSingleLine(true);
        kol.addView(tyt);
        TextView pod = Ui.tekst(this, wkrotce ? "Cars " + Gra.WERSJE[Gra.wybranaWersja(this)]
                : akt != null ? "Cars " + Gra.wersjaGry(this) + " · Ver. " + Gra.ustawieniaAplikacji(this).getInt(Gra.klucz("latka"), 0)
                + " → " + akt.optInt("latka") : opisWersji(), 12, 0xE6FFFFFF, false);
        pod.setIncludeFontPadding(false);
        pod.setPadding(0, Ui.dp(this, 3), 0, 0);
        pod.setSingleLine(true);
        pod.setEllipsize(android.text.TextUtils.TruncateAt.END);
        kol.addView(pod);
        glowny.addView(kol);
        glowny.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (wkrotce) {
                    Ui.komunikat(MainActivity.this, t("soon"));
                } else if (Ui.zegarek && !Gra.naZegarek(Gra.WERSJE[Gra.wybranaWersja(MainActivity.this)])) {
                    Ui.info(MainActivity.this, t("watch_no_d"));     // wersja tylko na telefon - na zegarku sie wysypie
                } else if (akt != null && Pobieranie.aktualizacjaGry(MainActivity.this) != null) {
                    aktualizujGre(Pobieranie.aktualizacjaGry(MainActivity.this));
                } else if (akt != null) {
                    przebuduj();      // aktualizacja juz nieaktualna (gra zglosila latke) - odswiez przycisk
                    Gra.uruchom(MainActivity.this);
                } else if (!jest) {
                    Baza.idz(MainActivity.this, WERSJE);
                } else if (st == Gra.OFICJALNA) {
                    Intent i = getPackageManager().getLaunchIntentForPackage(Gra.PAKIET);
                    if (i != null) startActivity(i);
                } else {
                    Gra.uruchom(MainActivity.this);
                }
            }
        });
        p.addView(glowny, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));

        View linia = new View(this);
        linia.setBackgroundColor(0x40FFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Math.max(1, Ui.dp(this, 1)), ViewGroup.LayoutParams.MATCH_PARENT);
        lp.setMargins(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        p.addView(linia, lp);

        FrameLayout strz = new FrameLayout(this);
        strz.setBackground(Ui.klikalny(this, Ui.ksztalt(this, 0x00000000, 14, 0, 0), 14));
        strzalka = new ImageView(this);
        strzalka.setImageResource(R.drawable.ic_strzalka);
        strzalka.setImageTintList(android.content.res.ColorStateList.valueOf(Ui.NA_AKCENCIE));
        strz.addView(strzalka, new FrameLayout.LayoutParams(Ui.dp(this, 30), Ui.dp(this, 30), Gravity.CENTER));
        strz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pokazListe(p);
            }
        });
        p.addView(strz, new LinearLayout.LayoutParams(Ui.dp(this, Ui.zegarek ? 36 : 46), ViewGroup.LayoutParams.MATCH_PARENT));
        return p;
    }

    /** Okno aktualizacji gry (nowsza latka na R2): zmiany, Zainstaluj / Ignoruj, pasek w oknie. */
    private void aktualizujGre(final org.json.JSONObject w) {
        OknoPobierania o = new OknoPobierania();
        o.ikona = ikonaGry();
        o.tytul = t("game_update_title");
        int b = Gra.bity(this);
        o.stara = "Cars " + Gra.wersjaGry(this) + " · Ver. " + Gra.ustawieniaAplikacji(this).getInt(Gra.klucz("latka"), 0);
        o.nowa = "Ver. " + w.optInt("latka") + (b > 0 ? " · " + b + "-bit" : "");
        o.zmiany = Pobieranie.zmiany(w);
        o.rozmiar = String.format(java.util.Locale.ROOT, "%.0f MB", w.optLong("rozmiar") / 1048576.0);
        o.data = w.optString("data");
        o.glowny = t("install");
        o.zadanie = Pobieranie.zadanie(w);
        o.test = w.optBoolean("test");
        o.ignoruj = new Runnable() {
            @Override
            public void run() {
                if (w.optBoolean("test")) return;
                Pobieranie.ignorujGre(MainActivity.this, w);
                przebuduj();
            }
        };
        o.poInstalacji = new Runnable() {
            @Override
            public void run() {
                przebuduj();
            }
        };
        o.pokaz(this);
    }

    private Drawable ikonaGry() {
        try {
            if (Gra.zainstalowana(this)) return getPackageManager().getApplicationIcon(Gra.PAKIET);
        } catch (Throwable ignored) {
        }
        return getResources().getDrawable(Gra.IKONY_WERSJI[Gra.wybranaWersja(this)], null);
    }

    private String opisWersji() {
        String w = Gra.wersjaGry(this), wyb = Gra.WERSJE[Gra.wybranaWersja(this)];
        if (w == null) {
            return Gra.podpis(this, wyb, wyb) + " · " + Gra.bityZalecane() + "-bit";
        }
        int b = Gra.bity(this);
        String s = Gra.podpis(this, wyb, w) + (b > 0 ? " · " + b + "-bit" : "");
        if (Gra.stan(this) == Gra.OFICJALNA) s += " · " + t("official_ver");
        return s;
    }

    /** Wlasna nazwa wersji; puste pole = z powrotem "Cars 1.3.4d". */
    private void nazwijWersje(final String wersja) {
        final android.widget.EditText p = new android.widget.EditText(this);
        String teraz = Gra.nazwaWlasna(this, wersja);
        p.setHint("Cars " + wersja);
        p.setText(teraz);
        p.setSelection(teraz.length());
        p.setSingleLine(true);
        p.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        p.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(20)});
        p.setTextColor(Ui.BIALY);
        p.setHintTextColor(Ui.CIEMNOSZARY);
        p.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Ui.AKCENT));
        FrameLayout ramka = new FrameLayout(this);
        ramka.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), 0);
        ramka.addView(p);
        final AlertDialog okno = new AlertDialog.Builder(this, Ui.dialog())
                .setTitle("Cars " + wersja)
                .setView(ramka)
                .setPositiveButton("OK", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int i) {
                        Gra.zapiszNazwe(MainActivity.this, wersja, p.getText().toString().replaceAll("\\s+", " ").trim());
                        przebuduj();
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .create();
        if (okno.getWindow() != null) okno.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        okno.show();
        p.requestFocus();
        p.postDelayed(new Runnable() {       // lista pod strzalka dopiero oddaje fokus - klawiatura chwile pozniej
            @Override
            public void run() {
                if (!okno.isShowing()) return;
                p.requestFocus();
                ((android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(p, 0);
            }
        }, 250);
    }

    /** Lista pod strzalka: zainstalowana wersja + "Zarzadzaj wersjami...". */
    private void pokazListe(View przy) {
        if (lista != null && lista.isShowing()) {
            lista.dismiss();
            return;
        }
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
        l.setBackground(Ui.ksztalt(this, Ui.KARTA, 12, Ui.OBRYS, 1));
        ScrollView przewijanie = new ScrollView(this);
        przewijanie.setVerticalScrollBarEnabled(false);
        LinearLayout wersje = new LinearLayout(this);
        wersje.setOrientation(LinearLayout.VERTICAL);
        przewijanie.addView(wersje);
        int wyb = Gra.wybranaWersja(this);
        for (int i = 0; i < Gra.WERSJE.length; i++) {
            final int nr = i;
            String pakiet = Gra.pakietWersji(this, Gra.WERSJE[i]);
            boolean jest = pakiet != null;
            LinearLayout w = new LinearLayout(this);
            w.setGravity(Gravity.CENTER_VERTICAL);
            w.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
            w.setBackground(Ui.klikalny(this, Ui.ksztalt(this, i == wyb ? Ui.KARTA_WYB : 0x00000000, 9, 0, 0), 9));
            ImageView ik = new ImageView(this);
            ik.setImageResource(Gra.IKONY_WERSJI[i]);
            ik.setBackground(Ui.ksztalt(this, 0x00000000, 7, 0, 0));
            ik.setClipToOutline(true);
            w.addView(ik, new LinearLayout.LayoutParams(Ui.dp(this, 32), Ui.dp(this, 32)));
            LinearLayout k = new LinearLayout(this);
            k.setOrientation(LinearLayout.VERTICAL);
            k.setPaddingRelative(Ui.dp(this, 10), 0, Ui.dp(this, 8), 0);
            String wlasna = Gra.nazwaWlasna(this, Gra.WERSJE[i]);
            TextView naz = Ui.tekst(this, wlasna.length() > 0 ? wlasna : "Cars " + Gra.WERSJE[i], 14, Ui.BIALY, true);
            naz.setMaxLines(1);
            naz.setEllipsize(android.text.TextUtils.TruncateAt.END);
            k.addView(naz);
            int b = jest ? Gra.bity(this, pakiet) : 0;
            String stan = jest ? (b > 0 ? b + "-bit · " : "") + t("installed") : Gra.wydana(i) ? "" : t("soon");
            String opis = (wlasna.length() > 0 ? "Cars " + Gra.WERSJE[i] + " · " : "") + Gra.AKTUALIZACJE[i] + (Gra.AKTUALIZACJE[i].length() > 0 && stan.length() > 0 ? " · " : "") + stan;
            k.addView(Ui.tekst(this, opis, 11.5f, Ui.CIEMNOSZARY, false));
            w.addView(k, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            if (i == wyb) w.addView(Ui.tekst(this, "✓", 16, Ui.AKCENT, true));
            if (i == wyb && !Ui.zegarek) {       // olowek: wlasna nazwa wybranej wersji (przy kazdej - opisy lamaly sie na 2 linie)
                ImageView ol = new ImageView(this);
                ol.setImageResource(R.drawable.ic_olowek);
                ol.setImageTintList(android.content.res.ColorStateList.valueOf(Ui.CIEMNOSZARY));
                int pd = Ui.dp(this, 10);
                ol.setPadding(pd, pd, pd, pd);
                ol.setBackground(Ui.klikalny(this, Ui.ksztalt(this, 0x00000000, 18, 0, 0), 18));
                ol.setContentDescription("✎ Cars " + Gra.WERSJE[i]);
                ol.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        lista.dismiss();
                        nazwijWersje(Gra.WERSJE[nr]);
                    }
                });
                w.addView(ol, new LinearLayout.LayoutParams(Ui.dp(this, 38), Ui.dp(this, 38)));
            }
            w.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    lista.dismiss();
                    Gra.wybrana = Gra.WERSJE[nr];
                    odswiez();
                }
            });
            wersje.addView(w);
        }
        l.addView(przewijanie, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        View linia = new View(this);
        linia.setBackgroundColor(Ui.OBRYS);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 1)));
        lp.setMargins(0, Ui.dp(this, 4), 0, Ui.dp(this, 2));
        l.addView(linia, lp);
        TextView zarz = Ui.tekst(this, t("manage_versions"), 13, Ui.SZARY, false);
        zarz.setGravity(Gravity.CENTER);
        zarz.setPadding(0, Ui.dp(this, 9), 0, Ui.dp(this, 7));
        zarz.setBackground(Ui.klikalny(this, Ui.ksztalt(this, 0x00000000, 9, 0, 0), 9));
        zarz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                lista.dismiss();
                Baza.idz(MainActivity.this, WERSJE);
            }
        });
        l.addView(zarz);
        l.setLayoutDirection(Teksty.rtl(Gra.jezyk) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        // wysokosc: cala lista, a gdy sie nie miesci (poziomo) - ile jest miejsca, reszta przewijana
        wersje.measure(View.MeasureSpec.makeMeasureSpec(przy.getWidth(), View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED);
        int wys = wersje.getMeasuredHeight() + Ui.dp(this, 68);
        wys = Math.min(wys, new PopupWindow(this).getMaxAvailableHeight(przy, Ui.dp(this, 6)) - Ui.dp(this, 12));
        lista = new PopupWindow(l, przy.getWidth(), wys, true);
        lista.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
        lista.setElevation(Ui.dp(this, 10));
        lista.setOutsideTouchable(true);
        lista.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                if (strzalka != null) strzalka.animate().rotation(0f).setDuration(180).start();
            }
        });
        strzalka.animate().rotation(180f).setDuration(180).start();
        lista.showAsDropDown(przy, 0, Ui.dp(this, 6));
    }

    // ---------- Twoj zapis ----------

    private void wypelnijZapis() {
        if (kartaZapisu == null) return;
        LinearLayout k = kartaZapisu;
        k.removeAllViews();
        k.setBackground(ChmuraKarta.doNaprawy(this) ? Ui.ksztalt(this, Ui.KARTA, 14, Ui.CZERWONY, 2) : Ui.ksztalt(this, Ui.KARTA, 14, Ui.OBRYS, 1));
        LinearLayout g = new LinearLayout(this);
        g.setGravity(Gravity.CENTER_VERTICAL);
        TextView n = Ui.tekst(this, ChmuraKarta.tytul(this), 11.5f, Ui.SZARY, true);
        n.setLetterSpacing(0.06f);
        final Runnable potem = new Runnable() {
            @Override
            public void run() {
                wypelnijZapis();
            }
        };
        boolean chmura = ChmuraKarta.widoczna(this), wasko = poziomo();
        View sync = ChmuraKarta.wierszSynchronizacji(this, potem);
        LinearLayout nag = new LinearLayout(this);
        nag.setOrientation(LinearLayout.VERTICAL);
        nag.addView(chmura ? ChmuraKarta.duzyTytul(this) : n);
        if (sync != null && !wasko) nag.addView(sync);
        if (chmura && !wasko) g.setMinimumHeight(Ui.dp(this, 38));       // tyle samo z wierszem synchronizacji i bez niego
        g.addView(nag, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        String w = Gra.wersjaGry(this);
        if (w != null) g.addView(Ui.tekst(this, w, 11.5f, Ui.CIEMNOSZARY, false));
        int st = Gra.stan(this);
        if (st == Gra.OK) {
            TextView i = Ui.tekst(this, "i", 13, Ui.AKCENT, true);
            i.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD_ITALIC);
            i.setGravity(Gravity.CENTER);
            i.setContentDescription(t("info"));
            i.setBackground(Ui.klikalny(this, Ui.ksztalt(this, Ui.alfa(Ui.AKCENT, 0x26), 13, Ui.AKCENT, 1.5f), 13));
            i.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    infoZapisu();
                }
            });
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(Ui.dp(this, 26), Ui.dp(this, 26));
            ip.setMarginStart(Ui.dp(this, 8));
            g.addView(i, ip);
        }
        k.addView(g);
        if (sync != null && wasko) k.addView(sync);
        LinearLayout l = k;                       // gwiazdka, monety, diamenty; z chmura - maly przelacznik obok, pod "i"
        if (chmura) {
            LinearLayout rzad = new LinearLayout(this);
            l = new LinearLayout(this);
            l.setOrientation(LinearLayout.VERTICAL);
            rzad.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rzad.addView(ChmuraKarta.przelacznik(this, potem), pp);
            k.addView(rzad);
        }
        KopiaInfo lok = ChmuraKarta.zastepczo(this) ? ChmuraKarta.lokalny() : null;
        if (lok != null && lok.poziom > 0) {              // chmura niedostepna: zapis z urzadzenia
            NumberFormat nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag(Gra.jezyk));
            l.addView(stat("★", Ui.POZIOM_TLO, Ui.POZIOM_ZNAK, String.format(t("level"), nf.format(lok.poziom))));
            l.addView(stat("$", Ui.MONETY_TLO, 0xFFFFFFFF, nf.format(lok.monety)));
            l.addView(stat("◆", Ui.DIAMENTY_TLO, 0xFFFFFFFF, nf.format(lok.diamenty)));
            if (lok.cheaty) l.addView(Ui.znakCheatow(this));
        } else if (ChmuraKarta.zastepczo(this)) {
            TextView h = Ui.tekst(this, t("cl_never"), 13, Ui.SZARY, false);
            h.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 4));
            l.addView(h);
        } else if (st == Gra.OK && Statystyki.sa()) {
            NumberFormat nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag(Gra.jezyk));
            l.addView(stat("★", Ui.POZIOM_TLO, Ui.POZIOM_ZNAK, String.format(t("level"), nf.format(Statystyki.poziom))));
            l.addView(stat("$", Ui.MONETY_TLO, 0xFFFFFFFF, nf.format(Statystyki.monety)));
            l.addView(stat("◆", Ui.DIAMENTY_TLO, 0xFFFFFFFF, nf.format(Statystyki.diamenty)));
            if (Statystyki.cheaty) l.addView(Ui.znakCheatow(this));
        } else {
            TextView h = Ui.tekst(this, t(st == Gra.OFICJALNA ? "save_official" : "save_hint"), 13, Ui.SZARY, false);
            h.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 4));
            l.addView(h);
        }
        if (st == Gra.OK) {
            String tryb = Gra.wysokosc > 0 ? Gra.wysokosc + "p" : TekstyObraz.nazwa(Gra.tryb);
            LinearLayout chipy = new LinearLayout(this);
            LinearLayout lewy = new LinearLayout(this);
            lewy.setPaddingRelative(0, Ui.dp(this, 8), Ui.dp(this, 12), 0);
            lewy.addView(Ui.chip(this, tryb, true));
            lewy.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Baza.idz(MainActivity.this, EKRAN);
                }
            });
            chipy.addView(lewy);
            if (!Gra.bezCheatow(this)) {       // po prawej: Ustawienia -> Cheaty (takze przed pierwsza gra); pole dotyku wieksze niz znaczek
                chipy.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
                LinearLayout prawy = new LinearLayout(this);
                prawy.setPaddingRelative(Ui.dp(this, 24), Ui.dp(this, 8), 0, 0);
                TextView ch = Ui.chip(this, t("cheats"), true);
                ch.setSingleLine(true);
                prawy.addView(ch);
                prawy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        SettingsActivity.cheaty(MainActivity.this);
                    }
                });
                chipy.addView(prawy);
            }
            k.addView(chipy);
        }
    }

    /** "i" na karcie zapisu: wszystkie szczegoly obecnego zapisu wybranej gry. */
    private void infoZapisu() {
        if (ChmuraKarta.zastepczo(this) && ChmuraKarta.lokalny() != null) {
            OknoImportu.info(this, "Cars " + Gra.WERSJE[Gra.wybranaWersja(this)], ChmuraKarta.lokalny().data, ChmuraKarta.lokalny());
            return;
        }
        final android.app.AlertDialog czekaj = Ui.czekaj(this, null);
        final String nazwa = "Cars " + Gra.WERSJE[Gra.wybranaWersja(this)];
        Gra.wywolajAsync(this, "eksport", null, new Gra.Wynik() {
            @Override
            public void gotowe(android.os.Bundle b) {
                Ui.zamknijOkno(czekaj);
                if (b == null) {
                    Ui.bladGry(MainActivity.this, Gra.BRAK_DOSTEPU);
                    return;
                }
                byte[] zip = b.getBoolean("ok") ? b.getByteArray("zip") : null;
                if (zip == null || Oficjalna.sprawdzZip(zip) < 0) {
                    Ui.info(MainActivity.this, t("no_save_yet"));
                    return;
                }
                KopiaInfo k = KopiaInfo.odczytaj(zip);
                OknoImportu.info(MainActivity.this, nazwa, k.data, k);
            }
        });
    }

    private View stat(String znak, int tlo, int kolor, String tekst) {
        LinearLayout w = Ui.stat(this, znak, tlo, kolor, tekst, 24, 16);
        w.setPadding(0, Ui.dp(this, 7), 0, 0);
        return w;
    }

    // ---------- nowosci ----------

    private static final String GITHUB = "https://github.com/YTCrystalMC/cars-client";
    private static final String YOUTUBE = "https://www.youtube.com/channel/UChc0az0dZMjvTRZ16z1cT5Q";

    private LinearLayout nowosci() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        // lewy: wersja aplikacji + zgloszenie bledu (to samo co w Ustawieniach)
        // zielona kropka = nieprzeczytane informacje o tej wersji Clienta (znika po otwarciu okna "Wydanie")
        boolean nieczytane = !Aktualizacje.wersjaAplikacji(this).equals(Gra.ustawieniaAplikacji(this).getString("wydanie_czytane", ""));
        r.addView(kafelek(0xFF1E3C72, 0xFF2A5298, t("news1_t"), t("news1_d"), nieczytane, 0, new Runnable() {
            @Override
            public void run() {
                oknoWydania();
            }
        }));
        r.addView(kafelek(0xFF24292E, 0xFF4B5563, t("news2_t"), t("news2_d"), false, R.drawable.ik_github, link(GITHUB)));
        View ostatni = kafelek(0xFFE52D27, 0xFFB31217, t("news3_t"), t("news3_d"), false, R.drawable.ik_youtube, link(YOUTUBE));
        ((LinearLayout.LayoutParams) ostatni.getLayoutParams()).setMarginEnd(0);
        r.addView(ostatni);
        return r;
    }

    /** Okno "Wydanie 1.0" (jak release na GitHubie): tytul, kreska, opis zmian, na dole Zamknij (lewo) i Podziel sie opinia (prawo). */
    private void oknoWydania() {
        if (!Aktualizacje.wersjaAplikacji(this).equals(Gra.ustawieniaAplikacji(this).getString("wydanie_czytane", ""))) {
            Gra.ustawieniaAplikacji(this).edit().putString("wydanie_czytane", Aktualizacje.wersjaAplikacji(this)).apply();
            przebuduj();      // kropka znika
        }
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 20), Ui.dp(this, 18), Ui.dp(this, 20), Ui.dp(this, 14));
        l.addView(Ui.tekst(this, t("rel_t"), 20, Ui.BIALY, true));
        View kreska = new View(this);
        kreska.setBackgroundColor(Ui.OBRYS);
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1));
        kp.topMargin = Ui.dp(this, 10);
        kp.bottomMargin = Ui.dp(this, 10);
        l.addView(kreska, kp);
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        TextView tresc = Ui.tekst(this, TekstyWydanie.t(Gra.jezyk, 0).replace("🖥️", Ui.emoji("🖥️", "📺")), 14, Ui.BIALY, false);
        if (Teksty.rtl(Gra.jezyk)) tresc.setTextDirection(View.TEXT_DIRECTION_RTL);      // linie od "1.2.2b" i "YouTube" tez od prawej
        sv.addView(tresc);
        l.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        LinearLayout dol = new LinearLayout(this);
        dol.setOrientation(LinearLayout.HORIZONTAL);
        dol.setPadding(0, Ui.dp(this, 12), 0, 0);
        final android.app.AlertDialog[] okno = new android.app.AlertDialog[1];
        dol.addView(Ui.przycisk(this, t("close"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.zamknijOkno(okno[0]);
            }
        }));
        View odstep = new View(this);
        dol.addView(odstep, new LinearLayout.LayoutParams(0, 1, 1));
        dol.addView(Ui.przycisk(this, t("feedback"), true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.zamknijOkno(okno[0]);
                Raport.wyslij(MainActivity.this, "feedback", null);
            }
        }));
        l.addView(dol);
        okno[0] = new android.app.AlertDialog.Builder(this, Ui.dialog()).setView(l).create();
        okno[0].show();
        android.view.Window w = okno[0].getWindow();
        if (w != null) w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels * 9 / 10, Ui.dp(this, 560)),
                Math.min(getResources().getDisplayMetrics().heightPixels * 85 / 100, Ui.dp(this, 460)));
    }

    private Runnable link(final String url) {
        return new Runnable() {
            @Override
            public void run() {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)));
                } catch (Throwable e) {
                    Ui.komunikat(MainActivity.this, url);
                }
            }
        };
    }

    private View kafelek(int k1, int k2, String tytul, String opis, boolean nowe, int ikona, final Runnable akcja) {
        FrameLayout f = new FrameLayout(this);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{k1, k2});
        g.setCornerRadius(Ui.dp(this, 14));
        f.setBackground(Ui.klikalny(this, g, 14));
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.BOTTOM);
        l.setPadding(Ui.dp(this, 11), Ui.dp(this, 8), Ui.dp(this, 11), Ui.dp(this, 9));
        TextView tt = Ui.tekst(this, tytul, 13.5f, 0xFFFFFFFF, true);
        tt.setMaxLines(2);
        l.addView(tt);
        TextView ot = Ui.tekst(this, opis, 11, 0xD0FFFFFF, false);
        ot.setMaxLines(2);
        l.addView(ot);
        f.addView(l, Ui.pelny());
        if (ikona != 0) {
            android.widget.ImageView iv = new android.widget.ImageView(this);
            iv.setImageResource(ikona);
            iv.setScaleType(android.widget.ImageView.ScaleType.FIT_START);
            FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(Ui.dp(this, 26), Ui.dp(this, 22), Gravity.TOP | Gravity.START);
            ip.setMargins(Ui.dp(this, 11), Ui.dp(this, 10), 0, 0);
            f.addView(iv, ip);
        }
        if (nowe) {
            View kropka = new View(this);
            kropka.setBackground(Ui.ksztalt(this, 0xFF2ECC71, 5, 0, 0));
            FrameLayout.LayoutParams kp = new FrameLayout.LayoutParams(Ui.dp(this, 9), Ui.dp(this, 9), Gravity.TOP | Gravity.START);
            kp.setMargins(Ui.dp(this, 9), Ui.dp(this, 9), Ui.dp(this, 9), 0);
            f.addView(kropka, kp);
        }
        f.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                akcja.run();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.setMarginEnd(Ui.dp(this, 8));
        f.setLayoutParams(lp);
        return f;
    }

    // ---------- pierwsze uruchomienie ----------

    private void powitanie() {
        if (Gra.ustawieniaAplikacji(this).getBoolean("powitanie", false)) return;
        Gra.ustawieniaAplikacji(this).edit().putBoolean("powitanie", true).apply();
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle("Cars Client")
                .setMessage(t("welcome"))
                .setPositiveButton("OK", null)
                .show();
    }

    // ---------- pytanie o motyw miasta (raz dla kazdej gry) ----------

    private boolean poSynchronizacji;      // ustawienia sa juz z gry, a nie z pamieci
    private AlertDialog oknoMotyw;

    /** Inne okno (powitanie, aktualizacja, awaria) wlasnie zniknelo - teraz kolej na pytanie. */
    @Override
    public void onWindowFocusChanged(boolean jest) {
        super.onWindowFocusChanged(jest);
        if (jest) pytanieMotyw();
    }

    /** Tylko gra z "Automatycznym", w ktorej gracz nie wybral jeszcze motywu. 1.1.0g i 1.2.2b pomijamy (maja wlasny snieg). */
    private void pytanieMotyw() {
        if (!poSynchronizacji || isFinishing() || !hasWindowFocus() || oknoMotyw != null && oknoMotyw.isShowing()) return;
        if (Gra.stan(this) != Gra.OK || !Gra.motywy || Gra.motywAuto < 0 || Gra.motyw != 0 || Gra.P110.equals(Gra.PAKIET) || Gra.P122.equals(Gra.PAKIET)) return;
        final String pakiet = Gra.PAKIET, klucz = "motyw_pytanie_" + pakiet;
        if (Gra.ustawieniaAplikacji(this).getBoolean(klucz, false)) return;
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 20), Ui.dp(this, 18), Ui.dp(this, 20), Ui.dp(this, 16));
        l.addView(Ui.tekst(this, TekstyPytanie.t(0), 20, Ui.BIALY, true));
        String os = Gra.wersjaOsobna(pakiet);
        l.addView(Ui.tekst(this, "Cars " + (os != null ? os : Gra.WERSJE[0]), 12.5f, Ui.SZARY, false));
        TextView w = Ui.tekst(this, TekstyPytanie.t(1), 14, Ui.BIALY, false);
        w.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 2));
        l.addView(w);
        l.addView(kartaMotywu(TekstyPytanie.t(2), TekstyPytanie.t(3), false, new Runnable() {
            @Override
            public void run() {
                wybranyMotyw(pakiet, klucz, 0);
            }
        }));
        l.addView(kartaMotywu(TekstyMotyw.nazwa(Gra.MOTYW_AUTO), TekstyPytanie.t(5), true, new Runnable() {
            @Override
            public void run() {
                wybranyMotyw(pakiet, klucz, Gra.MOTYW_AUTO);
            }
        }));
        TextView p = Ui.tekst(this, TekstyPytanie.t(6) + " " + t("nav_display") + " → " + TekstyMotyw.t(0), 12, Ui.SZARY, false);
        p.setPadding(0, Ui.dp(this, 12), 0, 0);
        l.addView(p);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(l);
        oknoMotyw = new AlertDialog.Builder(this, Ui.dialog()).setView(sv).setCancelable(false).create();
        oknoMotyw.show();
        android.view.Window okno = oknoMotyw.getWindow();
        if (okno != null) okno.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels * 9 / 10, Ui.dp(this, 480)),
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private View kartaMotywu(String nazwa, String opis, boolean nowosc, final Runnable akcja) {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        k.setBackground(Ui.klikalny(this, Ui.ksztalt(this, Ui.KARTA2, 12, nowosc ? Ui.AKCENT : Ui.OBRYS, 1), 12));
        if (nowosc) {
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.bottomMargin = Ui.dp(this, 5);
            k.addView(Ui.chip(this, TekstyPytanie.t(4), true), cp);
        }
        k.addView(Ui.tekst(this, nazwa, 15.5f, Ui.BIALY, true));
        k.addView(Ui.tekst(this, opis, 12.5f, Ui.SZARY, false));
        k.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                akcja.run();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 10);
        k.setLayoutParams(lp);
        return k;
    }

    private void wybranyMotyw(String pakiet, String klucz, int nr) {
        Gra.ustawieniaAplikacji(this).edit().putBoolean(klucz, true).apply();
        if (oknoMotyw != null) Ui.zamknijOkno(oknoMotyw);
        if (nr == Gra.motyw || !pakiet.equals(Gra.PAKIET)) return;      // Domyslny = nic nie zmieniamy
        Gra.motyw = nr;
        Gra.wyslij(this, TekstyMotyw.t(1));
    }
}
