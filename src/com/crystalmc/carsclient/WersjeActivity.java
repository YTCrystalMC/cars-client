package com.crystalmc.carsclient;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Wersje gry: 1.3.4d (64-bit i 32-bit, z latka YTCrystalMC "Ver. 12") + starsze wersje (wkrotce).
 * Linki do pobrania beda dodane po wydaniu aplikacji. Tu tez odinstalowanie (z propozycja kopii zapisu).
 */
public final class WersjeActivity extends Baza {
    /** Numer latki YTCrystalMC w wersjach do pobrania. */
    static final int LATKA_DOSTEPNA = 15;

    /** {ikona, nazwa wersji, bity (0 = wkrotce)} */
    private static final Object[][] LISTA = {
            {R.drawable.w134, "1.3.4d", 64},
            {R.drawable.w134, "1.3.4d", 32},
            {R.drawable.w130, "1.3.0v", 64},
            {R.drawable.w130, "1.3.0v", 32},
            {R.drawable.w122, "1.2.2b", 64},
            {R.drawable.w122, "1.2.2b", 32},
            {R.drawable.w110, "1.1.0g", 64},
            {R.drawable.w110, "1.1.0g", 32},
            {R.drawable.w101, "1.0.1g", 64},
            {R.drawable.w101, "1.0.1g", 32},
    };

    @Override
    protected int zakladka() {
        return WERSJE;
    }

    /** Odinstalowywana gra i wybor sprzed niej: po odinstalowaniu Start wraca do zainstalowanej gry, po anulowaniu - do poprzedniego wyboru. */
    private String pakietOdinst, wybranaPrzed;
    private long czasOdinst;

    /**
     * Instalacja / odinstalowanie gry: system konczy je chwile PO powrocie do Clienta (onResume lapal gre w polowie
     * usuwania - kafelek "Wersja oficjalna" + "Odinstaluj" po odinstalowaniu). Odswiezamy po komunikacie systemu.
     */
    private final android.content.BroadcastReceiver zmianaGier = new android.content.BroadcastReceiver() {
        @Override
        public void onReceive(android.content.Context c, Intent i) {
            String p = i.getData() != null ? i.getData().getSchemeSpecificPart() : null;
            if (p == null || !(Gra.P134.equals(p) || Gra.wersjaOsobna(p) != null)) return;
            poOdinstalowaniu(Intent.ACTION_PACKAGE_REMOVED.equals(i.getAction()) && !i.getBooleanExtra(Intent.EXTRA_REPLACING, false));
            zbuduj();
        }
    };

    /** Po odinstalowaniu Start wraca do zainstalowanej gry; gdy gra zostala (anulowano) - poprzedni wybor. */
    private void poOdinstalowaniu(boolean usunieto) {
        if (pakietOdinst == null) return;
        if (System.currentTimeMillis() - czasOdinst > 60000) {     // dawno - anulowane, wybor zostaje jak jest
            pakietOdinst = null;
            return;
        }
        if (usunieto || !Gra.jest(this, pakietOdinst)) {
            Gra.wybrana = "";
            pakietOdinst = null;
        } else {
            Gra.wybrana = wybranaPrzed;     // na razie jest - komunikat o usunieciu moze jeszcze przyjsc
        }
        Gra.wczytaj(this);
    }

    @Override
    protected void onPause() {
        try {
            unregisterReceiver(zmianaGier);
        } catch (Throwable ignored) {
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        android.content.IntentFilter f = new android.content.IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addAction(Intent.ACTION_PACKAGE_ADDED);
        f.addAction(Intent.ACTION_PACKAGE_REPLACED);
        f.addDataScheme("package");
        try {
            registerReceiver(zmianaGier, f);
        } catch (Throwable ignored) {
        }
        poOdinstalowaniu(false);
        zbuduj();
        Runnable odNowa = new Runnable() {
            @Override
            public void run() {
                zbuduj();
            }
        };
        Statystyki.odswiez(this, odNowa);   // odswieza tez numer latki zainstalowanej gry
        Statystyki.odswiezNumery(this, odNowa);
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    private ScrollView przewijak;

    private void zbuduj() {
        final int y = przewijak != null ? przewijak.getScrollY() : 0;     // po wybraniu wersji lista nie skacze
        final ScrollView sv = przewijak = new ScrollView(this);
        if (y > 0) sv.post(new Runnable() {
            @Override
            public void run() {
                sv.scrollTo(0, y);
            }
        });
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kor.addView(Ui.naglowek(this, t("nav_versions"), t("versions_sub")));

        int kolumny = Ui.zegarek ? 1 : poziomo() ? 4 : 2;
        LinearLayout siatka = new LinearLayout(this);
        siatka.setOrientation(LinearLayout.VERTICAL);
        siatka.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 14));
        LinearLayout rzad = null;
        java.util.List<Object[]> lista = widoczne();
        for (int i = 0; i < lista.size(); i++) {
            if (i % kolumny == 0) {
                rzad = new LinearLayout(this);
                rzad.setOrientation(LinearLayout.HORIZONTAL);
                rzad.setBaselineAligned(false);
                siatka.addView(rzad, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            View k = karta((Integer) lista.get(i)[0], (String) lista.get(i)[1], (Integer) lista.get(i)[2]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            int m = Ui.dp(this, 5);
            lp.setMargins(m, m, m, m);
            rzad.addView(k, lp);
        }
        int reszta = lista.size() % kolumny;
        if (reszta != 0) for (int i = reszta; i < kolumny; i++) {
            View pusty = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);   // 1 px zapadal caly rzad
            lp.setMargins(Ui.dp(this, 5), 0, Ui.dp(this, 5), 0);
            rzad.addView(pusty, lp);
        }
        kor.addView(siatka);
        setContentView(sv);
        siatkaKart = siatka;
        wyrownaj(siatka);
    }

    private LinearLayout siatkaKart;

    /** Podglad robiony w tle: post() tam nie dziala, wiec karty wyrownujemy od razu po ulozeniu. */
    @Override
    protected void poUlozeniu() {
        if (siatkaKart != null) wyrownajTeraz(siatkaKart);
    }

    /** Karty w rzedzie rowne najwyzszej (MATCH_PARENT w rzedzie WRAP_CONTENT zapadal drugi rzad do zera). */
    private static void wyrownaj(final LinearLayout siatka) {
        siatka.post(new Runnable() {
            @Override
            public void run() {
                wyrownajTeraz(siatka);
            }
        });
    }

    private static void wyrownajTeraz(LinearLayout siatka) {
        for (int r = 0; r < siatka.getChildCount(); r++) {
            LinearLayout rzad = (LinearLayout) siatka.getChildAt(r);
            int max = 0;
            for (int i = 0; i < rzad.getChildCount(); i++) max = Math.max(max, rzad.getChildAt(i).getHeight());
            for (int i = 0; i < rzad.getChildCount(); i++) {
                View k = rzad.getChildAt(i);
                if (k instanceof LinearLayout && k.getHeight() < max) k.setMinimumHeight(max);
            }
        }
    }

    /**
     * Karty do pokazania. Domyslnie jedna na wersje: zainstalowana (z jej bitami), a gdy jej nie ma - zalecana dla telefonu
     * (32-bit bez emulatora, gdy telefon ja obsluguje). Ustawienie "Pokazuj inne wersje 32/64-bit" pokazuje wszystkie.
     */
    private java.util.List<Object[]> widoczne() {
        java.util.ArrayList<Object[]> w = new java.util.ArrayList<>();
        boolean wszystkie = Gra.wszystkieBity(this);
        for (Object[] e : LISTA) {
            int bity = (Integer) e[2];
            if (bity == 0 || wszystkie) {
                w.add(e);
                // jeszcze niewydana, ale juz wgrana (np. 1.3.0v 64-bit): druga karta "32-bit, Wkrotce" (ujemne bity = wkrotce)
                String os = bity == 0 && wszystkie ? Gra.pakietOsobny((String) e[1]) : null;
                int mam = os != null && Gra.jest(this, os) ? Gra.bity(this, os) : 0;
                if (mam > 0) w.add(new Object[]{e[0], e[1], mam == 64 ? -32 : -64});
                continue;
            }
            String nazwa = (String) e[1];
            String pakiet = Gra.pakietWersji(this, nazwa);
            int zainst = pakiet != null ? Gra.bity(this, pakiet) : 0;
            int pokaz = zainst == 32 || zainst == 64 ? zainst : Gra.bityZalecane();
            if (bity == pokaz) w.add(e);
        }
        return w;
    }

    private View karta(int ikona, final String nazwa, int bity) {
        final String pakiet = Gra.pakietWersji(this, nazwa);
        // wersja testowa (jeszcze nie do pobrania), ale zainstalowana - pokaz jak zainstalowana
        if (bity == 0 && pakiet != null && Gra.wersjaOsobna(pakiet) != null) bity = Gra.bity(this, pakiet);
        boolean dostepna = bity > 0;
        boolean zainst = dostepna && pakiet != null && Gra.bity(this, pakiet) == bity;
        boolean oficjalna = zainst && getPackageManager().checkSignatures(getPackageName(), pakiet) != android.content.pm.PackageManager.SIGNATURE_MATCH;

        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setGravity(Gravity.CENTER_HORIZONTAL);
        k.setPadding(Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12));
        // wybrana wersja: gruba jasna ramka + jasniejsze tlo; pozostale zainstalowane: cienka, przygaszona
        boolean wybrana = zainst && nazwa.equals(Gra.WERSJE[Gra.wybranaWersja(this)]);
        k.setBackground(Ui.ksztalt(this, wybrana ? Ui.KARTA_WYB : Ui.KARTA, 14,
                wybrana ? Ui.AKCENT : zainst ? Ui.alfa(Ui.AKCENT, 0x59) : Ui.OBRYS, wybrana ? 4f : zainst ? 1.5f : 1));
        k.setSelected(wybrana);
        if (!dostepna) k.setAlpha(0.55f);

        ImageView ik = new Ui.Obraz(this, 12);
        ik.setImageResource(ikona);
        ik.setBackground(Ui.ksztalt(this, 0x00000000, 12, 0, 0));
        ik.setClipToOutline(true);
        k.addView(ik, new LinearLayout.LayoutParams(Ui.dp(this, 58), Ui.dp(this, 58)));
        TextView n = Ui.tekst(this, "Cars " + nazwa, 15, Ui.BIALY, true);
        n.setGravity(Gravity.CENTER);
        n.setPadding(0, Ui.dp(this, 8), 0, 0);
        k.addView(n);
        int nrW = Gra.nrWersji(nazwa);
        TextView akt = Ui.tekst(this, nrW < 0 || Gra.AKTUALIZACJE[nrW].length() == 0 ? " " : Gra.AKTUALIZACJE[nrW], 11.5f, Ui.SZARY, false);
        akt.setGravity(Gravity.CENTER);
        k.addView(akt);

        LinearLayout chipy = new LinearLayout(this);
        chipy.setGravity(Gravity.CENTER);
        chipy.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 8));
        if (dostepna) {
            chipy.addView(Ui.chip(this, bity + "-bit", bity == Gra.bityZalecane()));
            View o = new View(this);
            chipy.addView(o, new LinearLayout.LayoutParams(Ui.dp(this, 5), 1));
            int latka = zainst && !oficjalna ? Gra.ustawieniaAplikacji(this).getInt(Gra.klucz("latka", pakiet), 0) : LATKA_DOSTEPNA;
            if (!oficjalna) chipy.addView(Ui.chip(this, latka > 0 ? "Ver. " + latka : "YTCrystalMC", false));
        } else {
            if (bity < 0) {
                chipy.addView(Ui.chip(this, -bity + "-bit", false));
                chipy.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 5), 1));
            }
            chipy.addView(Ui.chip(this, t("soon"), false));
        }
        k.addView(chipy);

        final boolean bezZegarka = Ui.zegarek && dostepna && !Gra.naZegarek(nazwa);
        TextView stan;
        if (bezZegarka && !zainst) {
            stan = Ui.tekst(this, "⌚ " + t("watch_no"), 12, Ui.OSTRZ_TEKST, true);
        } else if (zainst) {
            stan = Ui.tekst(this, "✓ " + t(oficjalna ? "official_ver" : "installed") + (bezZegarka ? "\n⌚ " + t("watch_no") : ""), 12, Ui.AKCENT, true);
        } else if (dostepna && bity == Gra.bityZalecane()) {
            stan = Ui.tekst(this, "★ " + t("recommended"), 12, Ui.SZARY, false);
        } else {
            stan = Ui.tekst(this, " ", 12, Ui.SZARY, false);
        }
        stan.setGravity(Gravity.CENTER);
        stan.setPadding(0, 0, 0, Ui.dp(this, 8));
        k.addView(stan);

        View odstep = new View(this);
        k.addView(odstep, new LinearLayout.LayoutParams(1, 0, 1));
        TextView b;
        if (zainst) {
            b = Ui.przycisk(this, t("uninstall"), false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    odinstaluj(pakiet, nazwa);
                }
            });
        } else if (bezZegarka) {
            // wersja tylko na telefon: zamiast pobierania wyjasnienie
            b = Ui.przycisk(this, t("watch_no"), false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Ui.info(WersjeActivity.this, t("watch_no_d"));
                }
            });
            b.setAlpha(0.6f);
        } else if (dostepna) {
            boolean moze = Gra.mozna(bity);
            final int bb = bity;
            b = Ui.przycisk(this, t("download_btn"), true, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pobierzGre(nazwa, bb);
                }
            });
            if (!moze) b.setAlpha(0.5f);
        } else {
            b = Ui.przycisk(this, t("soon"), false, null);
            b.setEnabled(false);
        }
        k.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (zainst) {
            // caly kafelek zainstalowanej wersji (poza przyciskiem): wybierz ja (zostajemy tutaj, przesuwa sie ramka)
            k.setBackground(Ui.klikalny(this, k.getBackground(), 14));
            k.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Gra.wybrana = nazwa;
                    Gra.wczytaj(WersjeActivity.this);
                    zapomnijZrzuty();
                    zbuduj();
                }
            });
        }
        return k;
    }

    /** "Pobierz": lista z R2 -> okno z paskiem (jak aktualizacja). */
    private void pobierzGre(final String nazwa, final int bity) {
        if (!Pobieranie.grySaUstawione()) {
            Ui.info(this, t("downloads_soon"));
            return;
        }
        final android.app.AlertDialog czekaj = Ui.czekaj(this, null);
        Pobieranie.wczytajListe(new Runnable() {
            @Override
            public void run() {
                Ui.zamknijOkno(czekaj);
                org.json.JSONObject w = Pobieranie.wpis(nazwa, bity);
                if (w == null && Pobieranie.bladListy != null) {
                    Ui.info(WersjeActivity.this, String.format(t("dl_error"), Pobieranie.bladListy));   // brak internetu
                    return;
                }
                if (w == null) {
                    Ui.info(WersjeActivity.this, t("downloads_soon"));
                    return;
                }
                OknoPobierania o = new OknoPobierania();
                o.ikona = getResources().getDrawable(Gra.IKONY_WERSJI[Math.max(0, Gra.nrWersji(nazwa))], null);
                o.tytul = "Cars " + nazwa;
                o.nowa = bity + "-bit · Ver. " + w.optInt("latka");
                o.zmiany = Pobieranie.zmiany(w);
                o.rozmiar = String.format(java.util.Locale.ROOT, "%.0f MB", w.optLong("rozmiar") / 1048576.0);
                o.data = w.optString("data");
                o.glowny = t("update_install");
                o.zadanie = Pobieranie.zadanie(w);
                o.poInstalacji = new Runnable() {
                    @Override
                    public void run() {
                        zbuduj();
                    }
                };
                o.pokaz(WersjeActivity.this);
            }
        });
    }

    /** Najpierw propozycja kopii zapisu, potem systemowe odinstalowanie. */
    private void odinstaluj(final String pakiet, String nazwa) {
        if (!Gra.jest(this, pakiet)) {        // juz odinstalowana (lista sprzed chwili) - system pokazalby sama nazwe pakietu
            zbuduj();
            return;
        }
        // kopia i zapisy dotycza gry wybranej na Starcie - przelaczamy sie na odinstalowywana
        wybranaPrzed = Gra.wybrana;
        pakietOdinst = pakiet;
        Gra.wybrana = nazwa;
        Gra.wczytaj(this);
        final int st = Gra.stan(this);
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("uninstall") + " – Cars " + nazwa)
                .setMessage(t("uninstall_q"))
                .setPositiveButton(t("backup_first"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        if (st == Gra.OK) startActivity(new Intent(WersjeActivity.this, KopieActivity.class));
                        else Baza.idz(WersjeActivity.this, ZAPISY);
                    }
                })
                .setNeutralButton(t("uninstall"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        try {
                            czasOdinst = System.currentTimeMillis();
                            startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pakiet)));
                        } catch (Throwable e) {
                            Ui.komunikat(WersjeActivity.this, String.valueOf(e));
                        }
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }
}
