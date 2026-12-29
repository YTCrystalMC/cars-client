package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

/** Menedzer zapisow: eksport/import ZIP, przywracanie kopii, kopiowanie zapisu z oficjalnej gry (root / Shizuku). */
public final class ZapisyActivity extends Baza {
    @Override
    protected int zakladka() {
        return ZAPISY;
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    private static final int ZAPISZ_ZIP = 1, OTWORZ_ZIP = 2;
    private static final int MAX_ZIP = 900 * 1024;   // limit Bundle przy przekazywaniu do gry
    private byte[] doZapisu;                         // ZIP czekajacy na wybor miejsca (ACTION_CREATE_DOCUMENT)
    private int plikowDoZapisu;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.motyw(this);
    }

    /** Start -> "to oficjalna gra": od razu kopiowanie zapisu z oficjalnej gry (oszczedza klikniecie). */
    static boolean odRazuOficjalna;

    @Override
    protected void onResume() {
        super.onResume();
        Gra.wczytaj(this);
        zbuduj();
        if (odRazuOficjalna) {
            odRazuOficjalna = false;
            oficjalna();
        }
    }


    private void zbuduj() {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kor.addView(Ui.naglowekGry(this, t("nav_saves"), null));

        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 16));
        kor.addView(l);
        TextView info = Ui.tekst(this, t("saves_info"), 14, Ui.SZARY, false);
        info.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), Ui.dp(this, 14));
        l.addView(info);

        l.addView(Ui.wiersz(this, "📤", t("export"), t("export_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eksport();
            }
        }));
        l.addView(Ui.wiersz(this, "📥", t("import"), t("import_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!sprawdzGre() || ChmuraActivity.zajete(ZapisyActivity.this, Gra.PAKIET)) return;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/zip", "application/x-zip-compressed", "application/octet-stream"});
                // Pokaz pamiec wewnetrzna w systemowym "Dokumenty" (Android 5-7 domyslnie ja ukrywa)
                i.putExtra("android.content.extra.SHOW_ADVANCED", true);
                try {
                    startActivityForResult(i, OTWORZ_ZIP);
                } catch (Throwable e) {
                    Ui.bladZRaportem(ZapisyActivity.this, t("failed"), "OPEN_DOCUMENT: " + e);
                }
            }
        }));
        final File kopia = Oficjalna.plik(this);
        if (kopia.exists()) {
            l.addView(Ui.wiersz(this, "📦", t("import_copied"), String.format(t("copied_on"), Raport.czas(kopia.lastModified())),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (!sprawdzGre() || ChmuraActivity.zajete(ZapisyActivity.this, Gra.PAKIET)) return;
                            try {
                                potwierdzImport(czytaj(new FileInputStream(kopia)));
                            } catch (Throwable e) {
                                Ui.bladZRaportem(ZapisyActivity.this, t("failed"), "copied save: " + e);
                            }
                        }
                    }));
        }
        l.addView(Ui.wiersz(this, Ui.emoji("🗂", "💾"), t("backups"), t("backups_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ZapisyActivity.this, KopieActivity.class));
            }
        }));
        if (Chmura.obsluguje(Gra.PAKIET) && Gra.stan(this) == Gra.OK) l.addView(Ui.wiersz(this, "☁️", t("cl_name"), t("cl_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ZapisyActivity.this, ChmuraActivity.class));
            }
        }));
        int naszych = 0;
        for (String p : Gra.naszePakiety()) if (Gra.stan(this, p) == Gra.OK) naszych++;
        if (naszych >= 2) {
            l.addView(Ui.wiersz(this, "⏩", t("save_move"), t("save_move_desc"), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(ZapisyActivity.this, KopieActivity.class).putExtra("przenies", true));
                }
            }));
        }
        l.addView(Ui.wiersz(this, "🔄", t("official"), t("official_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                oficjalna();
            }
        }));
        l.addView(Ui.wiersz(this, Ui.emoji("🧹", "🚮"), t("left_title"), t("left_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Pozostalosci.start(ZapisyActivity.this, Pozostalosci.PYTAJ);
            }
        }));
        l.addView(Ui.wiersz(this, "🐞", t("report"), t("report_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Raport.wyslij(ZapisyActivity.this, "user (Save Manager)", null);
            }
        }));
        sv.setFitsSystemWindows(true);
        setContentView(sv);
    }

    /** Czy jest gra YTCrystalMC z Menedzerem zapisow (LATKA 10+). */
    private boolean sprawdzGre() {
        int s = Gra.stan(this);
        if (s == Gra.BRAK_GRY) {
            Ui.info(this, t("need_ours"));
            return false;
        }
        if (s != Gra.OK) {
            Ui.bladGry(this, s);
            return false;
        }
        return true;
    }

    /** Wywolanie gry z oknem "Prosze czekac" i obsluga bledow. */
    private void wywolaj(final String metoda, Bundle dane, final Gra.Wynik w) {
        final AlertDialog czekaj = Ui.czekaj(this, null);
        Gra.wywolajAsync(this, metoda, dane, new Gra.Wynik() {
            @Override
            public void gotowe(Bundle b) {
                Ui.zamknijOkno(czekaj);
                if (b == null) {
                    Ui.bladGry(ZapisyActivity.this, Gra.BRAK_DOSTEPU);
                    return;
                }
                if (Gra.wersjaDostawcy < 2) {
                    Ui.info(ZapisyActivity.this, t("game_old"));
                    return;
                }
                if (!b.getBoolean("ok")) {
                    String blad = b.getString("blad", "?");
                    if (blad.contains("not a Cars save")) Ui.info(ZapisyActivity.this, t("not_cars_zip"));
                    else Ui.bladZRaportem(ZapisyActivity.this, blad, metoda + ": " + blad);
                    return;
                }
                w.gotowe(b);
            }
        });
    }

    // ---------------------------------------------------------------- eksport

    private void eksport() {
        if (!sprawdzGre()) return;
        wywolaj("eksport", null, new Gra.Wynik() {
            @Override
            public void gotowe(Bundle b) {
                byte[] zip = b.getByteArray("zip");
                if (zip == null || Oficjalna.sprawdzZip(zip) < 0) {
                    Ui.bladZRaportem(ZapisyActivity.this, t("failed"), "export: empty save (" + b.getInt("pliki") + " files)");
                    return;
                }
                zapiszJako(zip, b.getInt("pliki"), Oficjalna.nazwaPliku("Cars_save_"));
            }
        });
    }

    private void zapiszJako(byte[] zip, int pliki, String nazwa) {
        doZapisu = zip;
        plikowDoZapisu = pliki;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/zip");
        i.putExtra(Intent.EXTRA_TITLE, nazwa);
        try {
            startActivityForResult(i, ZAPISZ_ZIP);
        } catch (Throwable e) {
            Ui.bladZRaportem(this, t("failed"), "CREATE_DOCUMENT: " + e);
        }
    }

    @Override
    protected void onActivityResult(int kod, int wynik, Intent dane) {
        super.onActivityResult(kod, wynik, dane);
        if (wynik != RESULT_OK || dane == null || dane.getData() == null) {
            doZapisu = null;
            return;
        }
        Uri u = dane.getData();
        if (kod == ZAPISZ_ZIP && doZapisu != null) {
            try {
                OutputStream o = getContentResolver().openOutputStream(u, "w");
                o.write(doZapisu);
                o.close();
                Ui.info(this, plikowDoZapisu > 0 ? String.format(t("exported"), plikowDoZapisu) : t("zip_saved"));
            } catch (Throwable e) {
                Ui.bladZRaportem(this, t("failed"), "write ZIP: " + e);
            }
            doZapisu = null;
        } else if (kod == OTWORZ_ZIP) {
            // Menedzery plikow (np. ZArchiver) moga zwrocic file:// – wtedy potrzebne uprawnienie do pamieci
            if ("file".equals(u.getScheme()) && Build.VERSION.SDK_INT >= 23
                    && checkSelfPermission(PRAWO_ODCZYTU) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                czekajacyZip = u;
                requestPermissions(new String[]{PRAWO_ODCZYTU}, PROSBA_ODCZYT);
                return;
            }
            wczytajZip(u);
        }
    }

    private static final String PRAWO_ODCZYTU = "android.permission.READ_EXTERNAL_STORAGE";
    private static final int PROSBA_ODCZYT = 3;
    private Uri czekajacyZip;

    @Override
    public void onRequestPermissionsResult(int kod, String[] prawa, int[] wyniki) {
        if (kod != PROSBA_ODCZYT || czekajacyZip == null) return;
        Uri u = czekajacyZip;
        czekajacyZip = null;
        if (wyniki.length > 0 && wyniki[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            wczytajZip(u);
        } else {
            Ui.bladZRaportem(this, t("failed"), "read ZIP: storage permission denied (" + u + ")");
        }
    }

    private void wczytajZip(Uri u) {
        try {
            potwierdzImport(czytaj(getContentResolver().openInputStream(u)));
        } catch (TooBig e) {
            Ui.info(this, t("too_big"));
        } catch (Throwable e) {
            Ui.bladZRaportem(this, t("failed"), "read ZIP: " + e);
        }
    }

    private static final class TooBig extends Exception {
    }

    private static byte[] czytaj(InputStream in) throws Exception {
        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
        byte[] b = new byte[16384];
        int n;
        try {
            while ((n = in.read(b)) > 0) {
                bo.write(b, 0, n);
                if (bo.size() > MAX_ZIP) throw new TooBig();
            }
        } finally {
            in.close();
        }
        return bo.toByteArray();
    }

    // ---------------------------------------------------------------- import / przywracanie

    private void potwierdzImport(final byte[] zip) {
        if (Oficjalna.sprawdzZip(zip) < 0) {
            Ui.info(this, t("not_cars_zip"));
            return;
        }
        // najpierw obecny zapis gry - w oknie widac, co wczytujemy i co zostanie zastapione
        final AlertDialog czekaj = Ui.czekaj(this, null);
        final String cel = Gra.PAKIET;
        Gra.wywolajAsync(this, cel, "eksport", null, new Gra.Wynik() {
            @Override
            public void gotowe(Bundle b) {
                Ui.zamknijOkno(czekaj);
                byte[] teraz = b != null && b.getBoolean("ok") ? b.getByteArray("zip") : null;
                OknoImportu.pokaz(ZapisyActivity.this, t("import"), KopiaInfo.odczytaj(zip), null, cel,
                        teraz == null ? null : KopiaInfo.odczytaj(teraz), t("imp_btn"), new Runnable() {
                            @Override
                            public void run() {
                                Bundle dane = new Bundle();
                                dane.putByteArray("zip", zip);
                                wywolaj("import", dane, new Gra.Wynik() {
                                    @Override
                                    public void gotowe(Bundle b) {
                                        Ui.info(ZapisyActivity.this, String.format(t("imported"), b.getInt("pliki")));
                                    }
                                });
                            }
                        });
            }
        });
    }

    // ---------------------------------------------------------------- oficjalna gra

    private void oficjalna() {
        if (ChmuraActivity.zajete(this, Gra.PAKIET)) return;
        int s = Gra.stan(this);
        if (s != Gra.OFICJALNA) {
            Ui.info(this, t("no_official"));
            return;
        }
        // LATKA 10b: lista metod (3 sposoby) - tytul okna = pytanie (setItems nie pokazuje setMessage)
        String[] metody = {"🔐  Root", Ui.emoji("🧩", "🔌") + "  Shizuku" + (Build.VERSION.SDK_INT < 24 ? "  (Android 7+)" : ""), "💻  " + t("method_pc")};
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("choose_method"))
                .setItems(metody, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        if (i == 0) root();
                        else if (i == 1) shizuku();
                        else komputer();
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    /**
     * Android pomija w kopii (bu backup) aplikacje "zatrzymane" - wtedy prosimy o otwarcie oficjalnej gry.
     * Zwraca true, gdy mozna kontynuowac.
     */
    private boolean niezatrzymana(String tytul) {
        if (!Oficjalna.zatrzymana(this)) return true;
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(tytul)
                .setMessage(t("official_stopped"))
                .setPositiveButton(t("open_game"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        Intent g = getPackageManager().getLaunchIntentForPackage(Gra.PAKIET);
                        if (g == null) return;
                        try {
                            startActivity(g);
                        } catch (Throwable ignored) {
                        }
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
        return false;
    }

    // ---------------------------------------------------------------- komputer (ADB) - LATKA 10b

    private static final String POLECENIE = "adb shell sh /sdcard/Android/data/com.crystalmc.carsclient/files/" + AdbKopia.SKRYPT;
    private final android.os.Handler petla = new android.os.Handler(android.os.Looper.getMainLooper());

    private void komputer() {
        if (!niezatrzymana(t("method_pc"))) return;
        try {
            Oficjalna.przygotujAdb(this);
        } catch (Throwable e) {
            Ui.bladZRaportem(this, t("failed"), "ADB script: " + e);
            return;
        }
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 22);
        l.setPadding(p, Ui.dp(this, 10), p, 0);
        String[] cz = t("pc_steps").split("%s", 2);
        l.addView(Ui.tekst(this, cz[0].trim(), 14.5f, Ui.BIALY, false));
        TextView pol = Ui.tekst(this, POLECENIE, 13.5f, 0xFF9CFFB0, false);
        pol.setTypeface(android.graphics.Typeface.MONOSPACE);
        pol.setTextIsSelectable(true);
        pol.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        pol.setBackground(Ui.ksztalt(this, 0xFF101114, 8, Ui.OBRYS, 1));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.setMargins(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
        l.addView(pol, pp);
        if (cz.length > 1) l.addView(Ui.tekst(this, cz[1].trim(), 14.5f, Ui.BIALY, false));
        final TextView stan = Ui.tekst(this, t("pc_waiting"), 14.5f, Ui.ZLOTY, true);
        stan.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));
        l.addView(stan);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(l);

        final AlertDialog d = new AlertDialog.Builder(this, Ui.dialog())
                .setTitle("💻  " + t("method_pc"))
                .setView(sv)
                .setNeutralButton(t("pc_copy"), null)
                .setNegativeButton(t("cancel"), null)
                .setCancelable(false)
                .create();
        d.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface di) {
                petla.removeCallbacksAndMessages(null);
            }
        });
        d.show();
        // "Kopiuj polecenie" nie zamyka okna
        d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("adb", POLECENIE));
                    Ui.komunikat(ZapisyActivity.this, t("pc_copied"));
                } catch (Throwable ignored) {
                }
            }
        });
        petla.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!d.isShowing()) return;
                String s = Oficjalna.statusAdb(ZapisyActivity.this);
                if (s.startsWith("ok")) {
                    stan.setText(t("reading"));
                    try {
                        int n = Oficjalna.zAdb(getApplicationContext());
                        Ui.zamknijOkno(d);
                        skopiowano(n, Pozostalosci.KOMPUTER);
                    } catch (Throwable e) {
                        Ui.zamknijOkno(d);
                        Ui.bladZRaportem(ZapisyActivity.this, String.valueOf(e.getMessage()), "official save via ADB: " + e);
                    }
                    return;
                }
                if (s.startsWith("error")) {
                    String b = s.substring(5).trim();
                    String znany = b.equals("encrypted") ? "backup_password" : b.equals(Oficjalna.BLAD_ANULOWANO) ? "backup_cancelled"
                            : b.equals(Oficjalna.BLAD_BRAK_ZAPISU) ? (zatrzymanaBezpiecznie() ? "official_stopped" : "backup_no_save") : null;
                    if (znany != null) { // okno zostaje, skrypt tez - wystarczy wpisac polecenie jeszcze raz
                        Oficjalna.wyczyscStatusAdb(ZapisyActivity.this);
                        stan.setText(t(znany));
                        petla.postDelayed(this, 700);
                        return;
                    }
                    Ui.zamknijOkno(d);
                    Oficjalna.sprzatnijAdb(ZapisyActivity.this);
                    bladKopii(b, String.format(t("pc_error"), b), "ADB");
                    return;
                }
                if (s.equals("start") || s.equals("backup")) stan.setText(t("pc_working"));
                petla.postDelayed(this, 700);
            }
        }, 700);
    }

    private void root() {
        final AlertDialog czekaj = Ui.czekaj(this, t("reading"));
        new Thread(new Runnable() {
            @Override
            public void run() {
                int n = -1;
                String blad = null;
                try {
                    n = Oficjalna.przezRoot(getApplicationContext());
                } catch (Throwable e) {
                    blad = String.valueOf(e.getMessage());
                }
                final int pliki = n;
                final String b = blad;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        if (b == null) skopiowano(pliki, Pozostalosci.ROOT);
                        else if (b.equals("root")) Ui.info(ZapisyActivity.this, t("root_denied"));
                        else Ui.bladZRaportem(ZapisyActivity.this, b, "official save via root: " + b);
                    }
                });
            }
        }, "root").start();
    }

    private void shizuku() {
        if (Build.VERSION.SDK_INT < 24) {
            Ui.info(this, t("shizuku_old"));
            return;
        }
        if (!ShizukuPomoc.dziala()) {
            Ui.info(this, t("shizuku_missing"));
            return;
        }
        // kopia Androida pomija zatrzymane aplikacje - gre trzeba raz otworzyc
        if (!niezatrzymana("Shizuku")) return;
        ShizukuPomoc.popros(new ShizukuPomoc.Zgoda() {
            @Override
            public void wynik(boolean ok) {
                if (!ok) {
                    Ui.info(ZapisyActivity.this, t("shizuku_denied"));
                    return;
                }
                new AlertDialog.Builder(ZapisyActivity.this, Ui.dialog())
                        .setTitle("Shizuku")
                        .setMessage(t("backup_confirm"))
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int i) {
                                shizukuStart();
                            }
                        })
                        .setNegativeButton(t("cancel"), null)
                        .show();
            }
        });
    }

    private void shizukuStart() {
        final AlertDialog czekaj = Ui.czekaj(this, t("reading"));
        new Thread(new Runnable() {
            @Override
            public void run() {
                int n = -1;
                String blad = null;
                try {
                    n = Oficjalna.przezShizuku(getApplicationContext(), new Oficjalna.Postep() {
                        @Override
                        public void bajty(final long ile) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    czekaj.setMessage(t("reading") + "  " + (ile / (1024 * 1024)) + " MB");
                                }
                            });
                        }
                    });
                } catch (Throwable e) {
                    blad = String.valueOf(e.getMessage() != null ? e.getMessage() : e);
                }
                final int pliki = n;
                final String b = blad;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        if (b == null) skopiowano(pliki, Pozostalosci.SHIZUKU);
                        else bladKopii(b, b, "Shizuku");
                    }
                });
            }
        }, "shizuku").start();
    }

    /** LATKA 10b: znane kody bledow kopii (szyfrowanie / anulowanie / brak zapisu) jako tekst w jezyku telefonu. */
    private boolean zatrzymanaBezpiecznie() {
        try {
            return Oficjalna.zatrzymana(this);
        } catch (Throwable t) {
            return false;
        }
    }

    private void bladKopii(String kod, String komunikat, String metoda) {
        if (kod.equals("encrypted")) Ui.info(this, t("backup_password"));
        else if (kod.equals(Oficjalna.BLAD_ANULOWANO)) Ui.info(this, t("backup_cancelled"));
        else if (kod.equals(Oficjalna.BLAD_BRAK_ZAPISU)) {
            // gra zamknieta "na sile" po otwarciu okna -> Android pomija ja w kopii (dokladniejszy komunikat)
            boolean stop = false;
            try {
                stop = Oficjalna.zatrzymana(this);
            } catch (Throwable ignored) {
            }
            Ui.info(this, t(stop ? "official_stopped" : "backup_no_save"));
        }
        else Ui.bladZRaportem(this, komunikat, "official save via " + metoda + ": " + kod);
    }

    /** metoda: ta, na ktora uzytkownik wlasnie sie zgodzil przy kopii - uzyje jej usuwanie oryginalnej gry. */
    private void skopiowano(final int pliki, final int metoda) {
        zbuduj();
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("official"))
                .setMessage(String.format(t("official_done"), pliki))
                .setPositiveButton(t("uninstall"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        Pozostalosci.start(ZapisyActivity.this, metoda);
                    }
                })
                .setNegativeButton(t("close"), null)
                .setNeutralButton(t("save_zip"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        try {
                            zapiszJako(czytaj(new FileInputStream(Oficjalna.plik(ZapisyActivity.this))), 0,
                                    Oficjalna.nazwaPliku("Cars_save_official_"));
                        } catch (Throwable e) {
                            Ui.bladZRaportem(ZapisyActivity.this, t("failed"), "save copied ZIP: " + e);
                        }
                    }
                })
                .show();
    }
}
