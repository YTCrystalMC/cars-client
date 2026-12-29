package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

/** Zapisy -> "Zapis w chmurze": konto Google (zmiana, odlaczenie), wlacznik, zapis w chmurze i na telefonie, import ZIP do chmury, kopie na Dysku. */
public final class ChmuraActivity extends ChmuraEkran {
    // ostatnio odczytane (null = nie ma)
    private KopiaInfo tel, tuChmura;
    private Dysk.Wpis chmura;
    private int kopii = -1;                   // starszych kopii na Dysku
    private Throwable blad;
    private boolean gotowe;
    private int proba;
    private static final int KONTO = 71, ZIP = 72, MAX_ZIP = 900 * 1024;      // limit Bundle przy przekazywaniu do gry

    // ------------------------------------------------------------------ dane

    @Override
    void odswiez() {
        final int moja = ++proba;
        final Context c = getApplicationContext();
        if (Gra.stan(c, pakiet) != Gra.OK || !Chmura.wlaczona(c, pakiet)) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                KopiaInfo a = null, b = null;
                Dysk.Wpis w = null;
                int n = -1;
                Throwable e = null;
                try {
                    byte[] z = Chmura.zapisTelefonu(c, pakiet), y = Chmura.zapisChmury(c, pakiet);
                    a = z == null ? null : KopiaInfo.odczytaj(z);
                    b = y == null ? null : KopiaInfo.odczytaj(y);
                    if (!Dysk.polaczony(c)) throw new Dysk.Odlaczone("no account");
                    List<Dysk.Wpis> l = Dysk.lista(c, Chmura.WERSJA);
                    w = l.isEmpty() ? null : l.get(0);
                    n = Math.max(0, l.size() - 1);
                    Dysk.sprawdzMiejsce(c);
                    if (Chmura.aktywna(c, pakiet) && Chmura.nowszy(c, pakiet, w)) {      // nowszy zapis pobiera sie sam
                        try {
                            Chmura.Wynik s = Chmura.synchronizuj(c, pakiet, Chmura.stopTla());
                            if (s.co == Chmura.POBRANO) {
                                w = s.chmura;
                                y = Chmura.zapisChmury(c, pakiet);
                                b = y == null ? null : KopiaInfo.odczytaj(y);
                            }
                        } catch (Chmura.NaEkranie ignored) {      // gra otwarta obok: zrobi to przy nastepnym starcie
                        }
                    }
                } catch (Throwable x) {
                    e = x;
                }
                final KopiaInfo aa = a, bb = b;
                final Dysk.Wpis ww = w;
                final int nn = n;
                final Throwable ee = e;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (moja != proba || isFinishing()) return;
                        tel = aa;
                        tuChmura = bb;
                        chmura = ww;
                        kopii = nn;
                        blad = ee;
                        gotowe = true;
                        zbuduj();
                    }
                });
            }
        }, "cfal-chmura-ekran").start();
    }

    @Override
    protected void onActivityResult(int kod, int wynik, Intent d) {
        super.onActivityResult(kod, wynik, d);
        if (wynik != RESULT_OK || d == null) return;
        if (kod == ZIP && d.getData() != null) {
            wczytajZip(d.getData());
            return;
        }
        final String konto = kod == KONTO ? d.getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_NAME) : null;
        if (konto == null) return;
        gotowe = false;
        zrob(new Zadanie() {
            @Override
            public void zrob(Context c) throws Exception {
                try {
                    Dysk.polacz(ChmuraActivity.this, konto);
                } catch (android.accounts.OperationCanceledException e) {      // gracz zamknal okno zgody
                }
            }
        }, null);
    }

    private View.OnClickListener wybierzKonto() {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if (!Dysk.saUslugiGoogle(ChmuraActivity.this)) throw new Exception("gms");
                    startActivityForResult(Dysk.wyborKonta(ChmuraActivity.this), KONTO);
                } catch (Throwable e) {
                    Ui.info(ChmuraActivity.this, tt("cl_nogms"));
                }
            }
        };
    }

    // ------------------------------------------------------------------ ekran

    @Override
    void zbuduj() {
        LinearLayout l = ekran(tt("cl_name"));
        if (!Dysk.polaczony(this)) {
            powitanie(l);
            return;
        }
        final boolean wl = Chmura.wlaczona(this, pakiet);
        konto(l);
        if (Dysk.rozlaczone(this)) rozlaczone(l);
        else if (Miejsce.poziom(this) != Miejsce.DOBRZE) miejsce(l);
        l.addView(Ui.opcjaWl(this, String.format(tt("cl_sync"), Chmura.WERSJA), tt(wl ? "cl_sync_on" : "cl_sync_d"), wl, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Gra.stan(ChmuraActivity.this, pakiet) != Gra.OK) {
                    Ui.bladGry(ChmuraActivity.this, Gra.stan(ChmuraActivity.this, pakiet));
                    return;
                }
                gotowe = false;
                zrob(new Zadanie() {
                    @Override
                    public void zrob(Context c) throws Exception {
                        Chmura.wlacz(c, pakiet, !wl);
                    }
                }, null);
            }
        }));
        if (wl) zapisy(l);
    }

    /** Przed polaczeniem: obrazek, jedno zdanie i przycisk Google. */
    private void powitanie(LinearLayout l) {
        android.content.res.Configuration kf = getResources().getConfiguration();
        boolean poziomo = kf.screenWidthDp >= 560 && kf.screenWidthDp > kf.screenHeightDp;      // obrazek z lewej, reszta z prawej
        int dostepne = getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 32);
        if (poziomo) dostepne -= Ui.dp(this, 56);       // boczny pasek zakladek
        final ImageView o = new ImageView(this);
        o.setImageResource(R.drawable.chm_hero);
        o.setScaleType(ImageView.ScaleType.CENTER_CROP);
        FrameLayout r = new Ui.Ramka(this, 22);
        r.setBackground(Ui.ksztalt(this, Ui.KARTA, 22, 0, 0));
        r.setClipToOutline(true);
        int szer = poziomo ? Math.min((dostepne - Ui.dp(this, 20)) * 52 / 100, Ui.dp(this, 480)) : Math.min(dostepne, Ui.dp(this, 560));
        r.addView(o, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(szer, szer * 640 / 1080);
        rp.gravity = Gravity.CENTER_HORIZONTAL;
        if (poziomo) {
            LinearLayout rz = new LinearLayout(this);
            rz.setGravity(Gravity.CENTER_VERTICAL);
            rz.addView(r, new LinearLayout.LayoutParams(szer, szer * 640 / 1080));
            LinearLayout prawa = new LinearLayout(this);
            prawa.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            pp.setMarginStart(Ui.dp(this, 20));
            rz.addView(prawa, pp);
            l.addView(rz, szeroki());
            l = prawa;
        } else l.addView(r, rp);

        TextView n = Ui.tekst(this, tt("cl_head"), 25, Ui.BIALY, true);
        n.setGravity(Gravity.CENTER);
        n.setPadding(0, Ui.dp(this, poziomo ? 0 : 20), 0, Ui.dp(this, 8));
        n.setLineSpacing(0, 1.2f);
        czcionkaGry(n);
        l.addView(n, szeroki());
        TextView t = Ui.tekst(this, tt("cl_connect_d"), 14.5f, Ui.SZARY, false);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 8), 0, Ui.dp(this, 8), Ui.dp(this, 20));
        l.addView(t, szeroki());

        LinearLayout b = new LinearLayout(this);
        b.setGravity(Gravity.CENTER);
        b.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        b.setBackground(Ui.klikalny(this, Ui.ksztalt(this, 0xFFFFFFFF, 28, 0xFFDADCE0, 1), 28));
        b.addView(ikona(this, R.drawable.chm_google, 0, 22));
        TextView bt = Ui.tekst(this, tt("cl_connect"), 16, 0xFF1F1F1F, true);
        bt.setPaddingRelative(Ui.dp(this, 12), 0, 0, 0);
        b.addView(bt);
        b.setOnClickListener(wybierzKonto());
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(poziomo ? ViewGroup.LayoutParams.MATCH_PARENT : Math.min(szer, Ui.dp(this, 420)), ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.gravity = Gravity.CENTER_HORIZONTAL;
        l.addView(b, bp);
        TextView z = Ui.tekst(this, tt("cl_stays"), 12.5f, Ui.SZARY, false);
        z.setGravity(Gravity.CENTER);
        z.setPadding(0, Ui.dp(this, 14), 0, 0);
        l.addView(z, szeroki());
    }

    private static LinearLayout.LayoutParams szeroki() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** Polaczone konto: e-mail, zmiana konta, odlaczenie. */
    private void konto(LinearLayout l) {
        LinearLayout k = karta(l, false);
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        LinearLayout w = new LinearLayout(this);
        w.setGravity(Gravity.CENTER_VERTICAL);
        w.addView(ikona(this, R.drawable.chm_google, 0, 26));
        LinearLayout n = new LinearLayout(this);
        n.setOrientation(LinearLayout.VERTICAL);
        n.setPaddingRelative(Ui.dp(this, 14), 0, 0, 0);
        TextView e = Ui.tekst(this, Dysk.konto(this), 15.5f, Ui.BIALY, true);
        e.setSingleLine(true);
        e.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        n.addView(e);
        long o = Chmura.ostatnio(this, pakiet);
        boolean roz = Dysk.rozlaczone(this);
        n.addView(roz ? Ui.tekst(this, TekstyGoogle.t(TekstyGoogle.NIE_SYNCH), 12.5f, Ui.czerwonyTekst(), true) : Ui.tekst(this, o > 0 ? String.format(tt("cl_last"), Chmura.kiedy(o)) : tt("cl_on"), 12.5f, Ui.SZARY, false));
        w.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        k.addView(w);
        LinearLayout p = przyciski(k);
        dodaj(p, tt("cl_change"), 0, false, wybierzKonto());
        dodaj(p, tt("cl_disconnect"), 0, false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pytaj(tt("cl_disconnect"), tt("cl_disconnect_q"), new Zadanie() {
                    @Override
                    public void zrob(Context c) throws Exception {
                        if (Chmura.wlaczona(c, pakiet)) Chmura.wlacz(c, pakiet, false);
                        Dysk.odlacz(c);
                    }
                }, null);
            }
        });
    }

    /** Konto rozlaczone: od razu widac, ze zapis nie idzie do chmury, i jest jeden przycisk. */
    private void rozlaczone(LinearLayout l) {
        LinearLayout k = karta(l, false);
        k.setBackground(Ui.ksztalt(this, Ui.alfa(Ui.CZERWONY, 0x22), 18, Ui.CZERWONY, 2));
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        k.addView(Ui.tekst(this, "⚠ " + tt("cl_off"), 15.5f, Ui.czerwonyTekst(), true));
        opis(k, TekstyGoogle.rozlaczone(false));
        LinearLayout.LayoutParams lp = szeroki();
        lp.topMargin = Ui.dp(this, 12);
        TextView p = Ui.czerwony(this, TekstyGoogle.t(TekstyGoogle.ZALOGUJ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!"yes".equals(Dysk.kontoJest(ChmuraActivity.this))) {      // konta nie ma juz na urzadzeniu: wybor / dodanie konta
                    wybierzKonto().onClick(v);
                    return;
                }
                gotowe = false;
                zrob(new Zadanie() {
                    @Override
                    public void zrob(Context c) throws Exception {
                        try {
                            Dysk.polacz(ChmuraActivity.this, Dysk.konto(c));
                        } catch (android.accounts.OperationCanceledException e) {
                        }
                    }
                }, null);
            }
        });
        p.setTextSize(15);
        k.addView(p, lp);
    }

    /** Zolta (malo) albo czerwona (pelne) karta o miejscu na koncie Google. */
    private void miejsce(LinearLayout l) {
        LinearLayout k = karta(l, false);
        k.setBackground(Ui.ksztalt(this, Ui.alfa(Miejsce.kolor(this), 0x1C), 18, Miejsce.kolor(this), 1.5f));
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        k.addView(Ui.tekst(this, "⚠ " + Miejsce.tytul(this), 15.5f, Miejsce.kolor(this), true));
        opis(k, Miejsce.opis(this));
        LinearLayout p = przyciski(k);
        dodaj(p, tt("cl_free"), 0, true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Miejsce.zwolnij(ChmuraActivity.this);
            }
        });
        dodaj(p, tt("cl_change"), 0, false, wybierzKonto());
    }

    private void zapisy(LinearLayout l) {
        final int tr = Chmura.tryb(this, pakiet);
        if (!gotowe) {
            opis(l, tt("cl_checking"));
            return;
        }
        int szer = getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 64);
        // --- chmura
        KopiaInfo ch = chmura != null ? chmura.info : tuChmura;
        LinearLayout k = zapis(l, R.drawable.chm_chmura, tt("cl_cloud"), tr == Chmura.CHMURA);
        if (ch != null) staty(this, k, ch, szer);
        if (chmura != null) opis(k, String.format(tt("cl_played"), Chmura.skad(chmura, Gra.jezyk)));
        if (blad != null) opis(k, tt(blad instanceof Dysk.Odlaczone ? "cl_off" : Dysk.siec(this) ? "cl_offline" : "cl_nonet")).setTextColor(Ui.OSTRZ_TEKST);
        else if (ch == null) opis(k, tt("cl_empty") + ". " + tt("cl_empty_d"));
        LinearLayout p = przyciski(k);
        if (ch != null) {
            if (tr != Chmura.CHMURA) dodaj(p, tt("cl_pick"), R.drawable.chm_wybierz, true, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    uzyj(Chmura.CHMURA);
                }
            });
            dodaj(p, tt("cl_get"), R.drawable.chm_pobierz, false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pytaj(tt("cl_get"), tt("cl_get_q"), new Zadanie() {
                        @Override
                        public void zrob(Context c) throws Exception {
                            Chmura.pobierzNaTelefon(c, pakiet);
                        }
                    }, tt("cl_got"));
                }
            });
            if (tr != Chmura.CHMURA) p = przyciski(k);
        }
        dodaj(p, tt("cl_zip"), R.drawable.chm_zip, false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/zip", "application/x-zip-compressed", "application/octet-stream"});
                i.putExtra("android.content.extra.SHOW_ADVANCED", true);      // Android 5-7: pokaz pamiec telefonu
                try {
                    startActivityForResult(i, ZIP);
                } catch (Throwable e) {
                    Ui.bladZRaportem(ChmuraActivity.this, tt("failed"), "cloud OPEN_DOCUMENT: " + e);
                }
            }
        });
        // --- telefon
        k = zapis(l, R.drawable.chm_telefon, tt("cl_phone"), tr != Chmura.CHMURA);
        if (tel == null) opis(k, tt("no_save_yet"));
        else {
            staty(this, k, tel, szer);
            p = przyciski(k);
            if (tr == Chmura.CHMURA) dodaj(p, tt("cl_pick"), R.drawable.chm_wybierz, true, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    uzyj(Chmura.TELEFON);
                }
            });
            dodaj(p, tt("cl_send"), R.drawable.chm_wyslij, ch == null, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pytaj(tt("cl_send"), pytanieOChmure(tt("cl_send_q")), new Zadanie() {
                        @Override
                        public void zrob(Context c) throws Exception {
                            Chmura.wyslijTelefon(c, pakiet);
                        }
                    }, tt("cl_sent"));
                }
            });
        }
        // --- kopie
        if (blad == null) l.addView(wiersz(R.drawable.chm_historia, tt("cl_copies"), String.format(tt("cl_copies_d"), kopii), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ChmuraActivity.this, ChmuraKopieActivity.class));
            }
        }));
    }

    private View wiersz(int ikona, String tytul, String opis, View.OnClickListener k) {
        LinearLayout w = Ui.wiersz(this, "", tytul, opis, k);
        w.removeViewAt(0);
        ImageView i = ikona(this, ikona, Ui.BIALY, 24);
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) i.getLayoutParams();
        p.setMarginStart(Ui.dp(this, 6));
        p.setMarginEnd(Ui.dp(this, 8));
        w.addView(i, 0);
        return w;
    }

    private String pytanieOChmure(String s) {
        return s + (chmura != null || tuChmura != null ? "\n\n" + tt("cl_send_q2") : "");
    }

    /** Karta zapisu: obrazek u gory, nazwa i znaczek "Uzywany". */
    private LinearLayout zapis(LinearLayout l, int obraz, String nazwa, boolean uzywany) {
        LinearLayout w = karta(l, uzywany);
        FrameLayout o = obrazek(this, obraz, Ui.zegarek ? 60 : 92, 16);
        if (uzywany) {
            boolean roz = obraz == R.drawable.chm_chmura && Dysk.rozlaczone(this);
            TextView z = Ui.tekst(this, roz ? TekstyGoogle.t(TekstyGoogle.NIE_SYNCH) : tt("cl_used"), 12, roz ? 0xFFFFFFFF : Ui.NA_AKCENCIE, true);
            z.setPadding(Ui.dp(this, 10), Ui.dp(this, 3), Ui.dp(this, 10), Ui.dp(this, 3));
            z.setBackground(Ui.ksztalt(this, roz ? Ui.CZERWONY : Ui.AKCENT, 12, 0, 0));
            FrameLayout.LayoutParams zp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
            zp.setMarginEnd(Ui.dp(this, 10));
            zp.topMargin = Ui.dp(this, 3);
            o.addView(z, zp);
        }
        w.addView(o, szeroki());
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 14));
        k.addView(Ui.tekst(this, nazwa, 17, Ui.BIALY, true));
        w.addView(k, szeroki());
        return k;
    }

    // ------------------------------------------------------------------ czynnosci

    private void uzyj(final int co) {
        zrob(new Zadanie() {
            @Override
            public void zrob(Context c) throws Exception {
                Chmura.uzyj(c, pakiet, co);
            }
        }, null);
    }

    /** Plik ZIP prosto do chmury; zapis na telefonie sie nie zmienia. */
    private void wczytajZip(Uri u) {
        final byte[] zip;
        try {
            InputStream in = getContentResolver().openInputStream(u);
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] t = new byte[16384];
            int n;
            while ((n = in.read(t)) > 0 && b.size() <= MAX_ZIP) b.write(t, 0, n);
            in.close();
            zip = b.toByteArray();
        } catch (Throwable e) {
            Ui.bladZRaportem(this, tt("failed"), "cloud read ZIP: " + e);
            return;
        }
        if (zip.length > MAX_ZIP || Oficjalna.sprawdzZip(zip) < 0) {
            Ui.info(this, tt(zip.length > MAX_ZIP ? "too_big" : "not_cars_zip"));
            return;
        }
        OknoImportu.pokaz(this, tt("cl_zip"), KopiaInfo.odczytaj(zip), null, pakiet, chmura != null ? chmura.info : tuChmura, tt("cl_send"), pytanieOChmure(tt("cl_zip_q")), new Runnable() {
            @Override
            public void run() {
                zrob(new Zadanie() {
                    @Override
                    public void zrob(Context c) throws Exception {
                        Chmura.naChmure(c, pakiet, zip);
                    }
                }, tt("cl_sent"));
            }
        });
    }

    /** Import, kopie i cheaty podczas gry zapisem z chmury: true = zatrzymane, okno proponuje powrot do zapisu telefonu. */
    static boolean zajete(final Activity a, String pakiet) {
        if (!Chmura.aktywna(a, pakiet)) return false;
        AlertDialog.Builder b = new AlertDialog.Builder(a, Ui.dialog()).setTitle(tt("cl_name")).setMessage(tt("cl_locked")).setNegativeButton(tt("cancel"), null);
        b.setPositiveButton(tt("cl_name"), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int i) {
                a.startActivity(new Intent(a, ChmuraActivity.class));
            }
        });
        b.show();
        return true;
    }
}
