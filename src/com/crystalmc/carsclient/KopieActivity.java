package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Locale;

/**
 * Kopie zapasowe (LATKA 10b):
 * - "Moje kopie" - w Cars Client (files/kopie/*.zip), zostaja nawet po odinstalowaniu gry,
 * - "Automatyczne kopie" - w grze (files/cfal_kopie), robione przed kazdym importem/zastapieniem.
 * Foldery: podkatalogi files/kopie/f_* (nazwa uzytkownika w pliku folder.name); widok folderu = ten sam ekran z extra "folder".
 * Automatyczne kopie: na glownej liscie folder dla kazdej zainstalowanej gry (ikona wersji, "Cars 1.3.4d"), w srodku jej
 * kopie (gra trzyma 5 ostatnich) - ten sam ekran z extra "auto" = pakiet gry; wszystkie wywolania ida wtedy do tej gry.
 * Zastapienie obecnej gry kopia - ostrzezenie w 2 krokach (drugi przycisk aktywny po 3 s).
 */
public final class KopieActivity extends Baza {
    @Override
    protected int zakladka() {
        return ZAPISY;
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    static final String KATALOG = "kopie";
    private static final int ZAPISZ_ZIP = 1;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private String[] autoNazwy = null;     // automatyczne kopie z gry (null = jeszcze nie wczytane / brak gry)
    private long[] autoRozmiary = null;
    private boolean autoBlad = false;
    private byte[] doZapisu;
    private File folder = null;            // otwarty folder albo null = glowna lista
    private String autoPakiet = null;      // otwarty folder automatycznych kopii gry (pakiet) albo null
    private int autoWersja = 0;            // wersja dostawcy tej gry (z odpowiedzi "kopie")
    private final java.util.HashMap<String, Integer> autoLiczby = new java.util.HashMap<>();   // glowna lista: pakiet -> liczba kopii
    private ScrollView lista;
    /** Odczytane kopie: sciezka + data pliku (moje) albo pakiet + nazwa (automatyczne). */
    private static final java.util.concurrent.ConcurrentHashMap<String, KopiaInfo> OPISY = new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.motyw(this);
        String a = getIntent().getStringExtra("auto");
        if (a != null) {
            if (Gra.P134.equals(a) || Gra.wersjaOsobna(a) != null) autoPakiet = a;
            else finish();
        }
        String f = getIntent().getStringExtra("folder");
        if (f != null && f.startsWith("f_")) {
            folder = new File(katalog(this), f);
            if (!folder.isDirectory()) {
                folder = null;
                finish();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Gra.wczytaj(this);
        zbuduj();
        if (autoPakiet == null && folder == null) Lustro.popros(this);
        if (autoPakiet != null) wczytajAutomatyczne();
        else if (folder == null) wczytajLiczbyAuto();
        if (getIntent().getBooleanExtra("przenies", false)) {   // z ekranu Zapisy: od razu okno przeniesienia
            getIntent().removeExtra("przenies");
            if (pakietyAuto().size() >= 2) wybierzPrzeniesienie();
        }
    }

    /** Gra, z ktora rozmawia ten ekran: w folderze automatycznych kopii - jego gra, inaczej wybrana na Starcie. */
    private String pakiet() {
        return autoPakiet != null ? autoPakiet : Gra.PAKIET;
    }


    // ------------------------------------------------------------------ pliki kopii w Cars Client

    static File katalog(android.content.Context c) {
        return katalog(c, Gra.PAKIET);
    }

    /** Od 15.12: jeden wspolny katalog kopii dla wszystkich wersji (wersja gry jest zapisana w samej kopii). */
    static File katalog(android.content.Context c, String pakiet) {
        File k = new File(c.getFilesDir(), KATALOG);
        k.mkdirs();
        scal(c, k);
        return k;
    }

    private static boolean scalone = false;

    /** Jednorazowo: kopie i foldery ze starego katalogu 1.1.0g (kopie_110) do wspolnego. Foldery o tej samej nazwie - laczy. */
    private static synchronized void scal(android.content.Context c, File cel) {
        if (scalone) return;
        scalone = true;
        File stary = new File(c.getFilesDir(), KATALOG + "_110");
        File[] w = stary.listFiles();
        if (w == null) return;
        try {
            for (File f : w) {
                if (f.isFile() && f.getName().endsWith(".zip")) {
                    przenies(f, cel);
                } else if (f.isDirectory() && f.getName().startsWith("f_")) {
                    String nazwa = nazwaFolderu(f);
                    File doc = null;
                    File[] jest = cel.listFiles();
                    if (jest != null) for (File g : jest)
                        if (g.isDirectory() && g.getName().startsWith("f_") && nazwaFolderu(g).equalsIgnoreCase(nazwa)) doc = g;
                    if (doc == null) {
                        doc = new File(cel, f.getName());
                        for (long nr = System.currentTimeMillis(); doc.exists(); nr++) doc = new File(cel, "f_" + nr);
                        if (f.renameTo(doc)) continue;
                        doc.mkdirs();
                        zapiszTekst(new File(doc, "folder.name"), nazwa);
                    }
                    for (File z : moje(f)) przenies(z, doc);
                    //noinspection ResultOfMethodCallIgnored
                    new File(f, "folder.name").delete();
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
            //noinspection ResultOfMethodCallIgnored
            stary.delete();       // tylko gdy pusty
        } catch (Throwable ignored) {
            // nie udalo sie przeniesc wszystkiego - reszta zostaje w starym katalogu, sprobujemy przy nastepnym uruchomieniu
            scalone = false;
        }
    }

    /** Gra, z ktorej pochodzi kopia (po wersji zapisanej w ZIP). */
    static String pakietDla(String wersja) {
        return wersja != null && wersja.startsWith("1.1") ? Gra.P110 : wersja != null && wersja.startsWith("1.3.0") ? Gra.P130 : Gra.P134;
    }

    interface WyborGry {
        void wybrano(String pakiet);
    }

    /** Do ktorej (z ktorej) gry: jedna zainstalowana - od razu; kilka - lista (domyslna pierwsza). */
    private void wybierzGre(String tytul, String domyslny, final WyborGry cb) {
        final java.util.List<String> gry = pakietyAuto();
        if (gry.isEmpty()) {
            int s = Gra.stan(this, domyslny);
            if (s == Gra.BRAK_GRY || s == Gra.OK) Ui.info(this, t("need_ours"));
            else Ui.bladGry(this, s);
            return;
        }
        if (gry.size() == 1) {
            cb.wybrano(gry.get(0));
            return;
        }
        if (gry.remove(domyslny)) gry.add(0, domyslny);
        String[] nazwy = new String[gry.size()];
        for (int i = 0; i < nazwy.length; i++) nazwy[i] = nazwaGry(gry.get(i)) + (i == 0 && gry.get(i).equals(domyslny) ? "  ★" : "");
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(tytul)
                .setItems(nazwy, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int k) {
                        cb.wybrano(gry.get(k));
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    /** Moje kopie, najnowsza pierwsza. */
    static File[] moje(File gdzie) {
        File[] w = gdzie.listFiles();
        if (w == null) return new File[0];
        java.util.ArrayList<File> l = new java.util.ArrayList<>();
        for (File f : w) if (f.isFile() && f.getName().endsWith(".zip")) l.add(f);
        File[] t = l.toArray(new File[0]);
        Arrays.sort(t);
        File[] o = new File[t.length];
        for (int i = 0; i < t.length; i++) o[i] = t[t.length - 1 - i];
        return o;
    }

    static File plikNazwy(File zip) {
        return new File(zip.getParentFile(), zip.getName().replace(".zip", ".name"));
    }

    static String nazwaUzytkownika(File zip) {
        File n = plikNazwy(zip);
        if (!n.exists()) return null;
        try {
            return new String(czytaj(n), "UTF-8").trim();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Zapisuje ZIP jako nowa "moja" kopie. Zwraca plik. */
    static File zapiszMoja(File gdzie, byte[] zip, String nazwa) throws Exception {
        String data = new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new java.util.Date());
        File f = wolnaNazwa(gdzie, data);
        File tmp = new File(gdzie, f.getName() + ".tmp");
        FileOutputStream o = new FileOutputStream(tmp);
        o.write(zip);
        o.getFD().sync();
        o.close();
        if (!tmp.renameTo(f)) throw new Exception("rename");
        if (nazwa != null && nazwa.trim().length() > 0) {
            FileOutputStream n = new FileOutputStream(plikNazwy(f));
            n.write(nazwa.trim().getBytes("UTF-8"));
            n.close();
        }
        return f;
    }

    private static File wolnaNazwa(File gdzie, String nazwa) {
        File f = new File(gdzie, nazwa + ".zip");
        for (int i = 2; f.exists(); i++) f = new File(gdzie, nazwa + "_" + i + ".zip");
        return f;
    }

    private static void zapiszTekst(File f, String s) throws Exception {
        FileOutputStream o = new FileOutputStream(f);
        o.write(s.getBytes("UTF-8"));
        o.close();
    }

    // ------------------------------------------------------------------ foldery

    private File gdzie() {
        return folder != null ? folder : katalog(this);
    }

    /** Foldery kopii, alfabetycznie. */
    static File[] foldery(android.content.Context c) {
        java.util.ArrayList<File> l = new java.util.ArrayList<>();
        File[] w = katalog(c).listFiles();
        if (w != null) for (File f : w) if (f.isDirectory() && f.getName().startsWith("f_")) l.add(f);
        java.util.Collections.sort(l, new java.util.Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return nazwaFolderu(a).compareToIgnoreCase(nazwaFolderu(b));
            }
        });
        return l.toArray(new File[0]);
    }

    static String nazwaFolderu(File f) {
        try {
            return new String(czytaj(new File(f, "folder.name")), "UTF-8").trim();
        } catch (Throwable t) {
            return f.getName();
        }
    }

    /** Nowy folder; gdy taka nazwa juz jest - zwraca istniejacy. */
    private File nowyFolder(String nazwa) throws Exception {
        for (File f : foldery(this)) if (nazwaFolderu(f).equalsIgnoreCase(nazwa)) return f;
        long nr = System.currentTimeMillis();
        File f = new File(katalog(this), "f_" + nr);
        while (f.exists()) f = new File(katalog(this), "f_" + ++nr);
        if (!f.mkdirs()) throw new Exception("mkdirs");
        zapiszTekst(new File(f, "folder.name"), nazwa);
        return f;
    }

    /** Przenosi kopie (ZIP + nazwa) do innego katalogu. */
    private static void przenies(File zip, File cel) throws Exception {
        File n = wolnaNazwa(cel, zip.getName().replace(".zip", ""));
        File nazwa = plikNazwy(zip);
        if (nazwa.exists() && !nazwa.renameTo(plikNazwy(n))) throw new Exception("rename name");
        if (!zip.renameTo(n)) {
            plikNazwy(n).renameTo(nazwa);
            throw new Exception("rename zip");
        }
    }

    /** Pole tekstowe w oknie. Ekran ma ciemny motyw systemowy, wiec kolory ustawiamy recznie (w jasnym oknie tekst byl bialy na bialym). */
    private EditText pole(String podpowiedz, String tekst) {
        EditText p = new EditText(this);
        p.setHint(podpowiedz);
        p.setText(tekst);
        p.setSelection(tekst.length());
        p.setSingleLine(true);
        p.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        p.setTextColor(Ui.BIALY);
        p.setHintTextColor(Ui.CIEMNOSZARY);
        p.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Ui.AKCENT));
        return p;
    }

    private View wRamce(View v) {
        FrameLayout ramka = new FrameLayout(this);
        int p = Ui.dp(this, 20);
        ramka.setPadding(p, Ui.dp(this, 8), p, 0);
        ramka.addView(v);
        return ramka;
    }

    private interface Tekst {
        void gotowe(String s) throws Exception;
    }

    private void zapytajONazwe(String tytul, String obecna, final Tekst w) {
        final EditText p = pole(t("folder_name"), obecna);
        p.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(40)});
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(tytul)
                .setView(wRamce(p))
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        String s = p.getText().toString().trim();
                        if (s.length() == 0) return;
                        try {
                            w.gotowe(s);
                        } catch (Throwable e) {
                            Ui.bladZRaportem(KopieActivity.this, t("failed"), "folder: " + e);
                        }
                        zbuduj();
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    private void utworzFolder() {
        zapytajONazwe(t("folder_new"), "", new Tekst() {
            @Override
            public void gotowe(String s) throws Exception {
                nowyFolder(s);
            }
        });
    }

    private void otworzFolder(File f) {
        startActivity(new Intent(this, KopieActivity.class).putExtra("folder", f.getName()));
    }

    private void menuFolderu() {
        String[] opcje = {"✏️  " + t("folder_rename"), Ui.emoji("🗑", "❌") + "  " + t("folder_delete")};
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle("📁  " + nazwaFolderu(folder))
                .setItems(opcje, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int k) {
                        if (k == 0) {
                            zapytajONazwe(t("folder_rename"), nazwaFolderu(folder), new Tekst() {
                                @Override
                                public void gotowe(String s) throws Exception {
                                    zapiszTekst(new File(folder, "folder.name"), s);
                                }
                            });
                        } else {
                            usunFolder();
                        }
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    /** Usuwa tylko sam folder - kopie wracaja na glowna liste. */
    private void usunFolder() {
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("folder_delete"))
                .setMessage(String.format(t("folder_delete_q"), nazwaFolderu(folder)))
                .setPositiveButton(t("folder_delete"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        try {
                            for (File f : moje(folder)) przenies(f, katalog(KopieActivity.this));
                            new File(folder, "folder.name").delete();
                            folder.delete();
                            finish();
                        } catch (Throwable e) {
                            Ui.bladZRaportem(KopieActivity.this, t("failed"), "folder delete: " + e);
                            zbuduj();
                        }
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    private void wybierzFolder(final File zip) {
        final java.util.ArrayList<File> cele = new java.util.ArrayList<>();
        java.util.ArrayList<String> napisy = new java.util.ArrayList<>();
        if (folder != null) {
            cele.add(katalog(this));
            napisy.add("💾  " + t("my_backups"));
        }
        for (File f : foldery(this)) {
            if (f.equals(folder)) continue;
            cele.add(f);
            napisy.add("📁  " + nazwaFolderu(f));
        }
        napisy.add("➕  " + t("folder_new"));
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("folder_move"))
                .setItems(napisy.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int k) {
                        if (k == cele.size()) {
                            zapytajONazwe(t("folder_new"), "", new Tekst() {
                                @Override
                                public void gotowe(String s) throws Exception {
                                    File cel = nowyFolder(s);
                                    if (!cel.equals(folder)) przenies(zip, cel);
                                }
                            });
                            return;
                        }
                        try {
                            przenies(zip, cele.get(k));
                        } catch (Throwable e) {
                            Ui.bladZRaportem(KopieActivity.this, t("failed"), "move backup: " + e);
                        }
                        zbuduj();
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    // ------------------------------------------------------------------ informacje o zapisie

    private static KopiaInfo opis(File f) {
        String k = f.getPath() + "|" + f.lastModified() + "|" + f.length();
        KopiaInfo w = OPISY.get(k);
        if (w == null) {
            try {
                w = KopiaInfo.odczytaj(czytaj(f));
            } catch (Throwable t) {
                w = new KopiaInfo();
            }
            OPISY.put(k, w);
        }
        return w;
    }

    private String kluczAuto(String nazwa) {
        return pakiet() + "|" + nazwa;
    }

    private String liczba(int n) {
        return java.text.NumberFormat.getIntegerInstance(Locale.forLanguageTag(Gra.jezyk != null ? Gra.jezyk : "en")).format(n);
    }

    /**
     * Wiersz kopii: poziom, monety i diamenty (te same znaczki co na Starcie) + wersja gry, z prawej kolko "i".
     * Szeroki ekran: wszystko w linii z nazwa. Waski: wersja obok nazwy, a znaczki w osobnej linii pod nia.
     */
    private View wierszKopii(String ikona, String tytul, String opis, KopiaInfo inf, View.OnClickListener klik, View.OnClickListener klikInfo) {
        LinearLayout w = Ui.wiersz(this, ikona, tytul, opis, klik);
        LinearLayout kol = (LinearLayout) w.getChildAt(1);
        LinearLayout staty = new LinearLayout(this);
        staty.setGravity(android.view.Gravity.CENTER_VERTICAL);
        if (inf != null && inf.monety >= 0) {
            if (inf.poziom > 0) dodajStat(staty, "★", Ui.POZIOM_TLO, Ui.POZIOM_ZNAK, liczba(inf.poziom));
            dodajStat(staty, "$", Ui.MONETY_TLO, 0xFFFFFFFF, liczba(inf.monety));
            if (inf.diamenty >= 0) dodajStat(staty, "◆", Ui.DIAMENTY_TLO, 0xFFFFFFFF, liczba(inf.diamenty));
        }
        String wersja = inf == null ? null : inf.wersjaGry() != null ? inf.wersjaGry() : inf.oficjalna ? t("inf_official") : null;
        TextView chipWersji = wersja != null ? Ui.chip(this, wersja, true) : null;
        if (staty.getChildCount() > 0 || chipWersji != null) {
            int szer = Ui.szerDp(this);
            boolean szeroki = szer >= 600;
            TextView n = (TextView) kol.getChildAt(0);
            kol.removeViewAt(0);
            int maksNazwy = Ui.dp(this, szer * (szeroki ? 0.4f : 0.42f));
            if (chipWersji != null) {          // waski ekran: dluga nazwa (data) sciskala znaczek wersji do jednej litery w wierszu
                chipWersji.setSingleLine(true);
                chipWersji.measure(0, 0);
                if (!szeroki) maksNazwy = Math.max(Ui.dp(this, 80), Math.min(maksNazwy, Ui.dp(this, szer - 190) - chipWersji.getMeasuredWidth()));
            }
            n.setMaxWidth(maksNazwy);
            LinearLayout linia = new LinearLayout(this);
            linia.setGravity(android.view.Gravity.CENTER_VERTICAL);
            linia.addView(n, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (szeroki && staty.getChildCount() > 0) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMarginStart(Ui.dp(this, 4));
                linia.addView(staty, lp);
            }
            if (chipWersji != null) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMarginStart(Ui.dp(this, 10));
                linia.addView(chipWersji, lp);
            }
            kol.addView(linia, 0);
            if (!szeroki && staty.getChildCount() > 0) {
                staty.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 3));
                kol.addView(staty, 1);
            }
        }
        FrameLayout dotyk = new FrameLayout(this);
        TextView i = Ui.tekst(this, "i", 14, Ui.AKCENT, true);
        i.setGravity(android.view.Gravity.CENTER);
        i.setBackground(Ui.ksztalt(this, 0, 13, Ui.AKCENT, 1.5f));
        dotyk.addView(i, new FrameLayout.LayoutParams(Ui.dp(this, 26), Ui.dp(this, 26), android.view.Gravity.CENTER));
        dotyk.setContentDescription(t("info"));
        dotyk.setBackground(Ui.klikalny(this, null, 22));
        dotyk.setOnClickListener(klikInfo);
        LinearLayout.LayoutParams ld = new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44));
        ld.setMarginEnd(Ui.dp(this, 6));
        w.addView(dotyk, w.getChildCount() - 1, ld);
        return w;
    }

    private void dodajStat(LinearLayout l, String znak, int tlo, int kolor, String tekst) {
        LinearLayout s = Ui.stat(this, znak, tlo, kolor, tekst, 18, 13.5f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart(Ui.dp(this, l.getChildCount() == 0 ? 6 : 12));
        if (l.getChildCount() == 0 && Ui.szerDp(this) < 600) lp.setMarginStart(0);
        l.addView(s, lp);
    }

    private void pokazInfo(String nazwa, String utworzono, KopiaInfo k) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 24), Ui.dp(this, 12), Ui.dp(this, 24), Ui.dp(this, 4));
        if (k.poziom > 0) {
            LinearLayout z = new LinearLayout(this);
            z.setGravity(android.view.Gravity.CENTER_VERTICAL);
            z.setPadding(0, 0, 0, Ui.dp(this, 10));
            String[] s = {String.format(t("level"), liczba(k.poziom)), liczba(k.monety), liczba(k.diamenty)};
            String[] znak = {"★", "$", "◆"};
            int[] tlo = {Ui.POZIOM_TLO, Ui.MONETY_TLO, Ui.DIAMENTY_TLO}, kolor = {Ui.POZIOM_ZNAK, 0xFFFFFFFF, 0xFFFFFFFF};
            for (int i = 0; i < s.length; i++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMarginEnd(Ui.dp(this, 14));
                z.addView(Ui.stat(this, znak[i], tlo[i], kolor[i], s[i], 20, 14.5f), lp);
            }
            l.addView(z);
        } else {
            l.addView(Ui.tekst(this, t("inf_error"), 13, Ui.SZARY, false));
        }
        info(l, "inf_version", k.gra != null ? k.gra : k.oficjalna ? t("inf_official") : null);
        info(l, "inf_date", utworzono);
        if (k.wyscigi >= 0) {
            info(l, "inf_races", liczba(k.wyscigi));
            info(l, "inf_wins", liczba(k.wygrane) + (k.wyscigi > 0 ? " (" + Math.round(100.0 * k.wygrane / k.wyscigi) + "%)" : ""));
        }
        if (k.misje >= 0) info(l, "inf_missions", liczba(k.misje));
        if (k.budynki >= 0) info(l, "inf_buildings", liczba(k.budynki));
        info(l, "inf_nick", k.nick);
        info(l, "inf_device", k.urzadzenie == null ? null : k.urzadzenie + (k.android != null ? " · Android " + k.android : ""));
        info(l, "inf_size", (k.pliki >= 0 ? String.format(t("files_count"), k.pliki) + " · " : "") + rozmiar(k.rozmiar));
        ScrollView s = new ScrollView(this);
        s.setVerticalScrollBarEnabled(false);
        s.addView(l);
        new AlertDialog.Builder(this, Ui.dialog()).setTitle(nazwa).setView(s).setPositiveButton("OK", null).show();
    }

    private void info(LinearLayout l, String klucz, String wartosc) {
        if (wartosc == null || wartosc.length() == 0) return;
        LinearLayout w = new LinearLayout(this);
        w.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
        w.addView(Ui.tekst(this, t(klucz), 14, Ui.SZARY, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView v = Ui.tekst(this, wartosc, 14, Ui.BIALY, true);
        v.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        lp.setMarginStart(Ui.dp(this, 12));
        w.addView(v, lp);
        l.addView(w);
    }

    /** Info o automatycznej kopii - gdy jeszcze nieodczytana, pobiera ja z gry. */
    private void infoAutomatycznej(final String nazwa, final String tytul) {
        KopiaInfo k = OPISY.get(kluczAuto(nazwa));
        if (k != null) {
            pokazInfo(tytul, data(nazwa), k);
            return;
        }
        if (!sprawdzGre()) return;
        Bundle dane = new Bundle();
        dane.putString("nazwa", nazwa);
        wywolaj("kopia_pobierz", dane, 3, new Gra.Wynik() {
            @Override
            public void gotowe(Bundle b) {
                byte[] zip = b.getByteArray("zip");
                if (zip == null) {
                    Ui.info(KopieActivity.this, t("failed"));
                    return;
                }
                KopiaInfo n = KopiaInfo.odczytaj(zip);
                OPISY.put(kluczAuto(nazwa), n);
                zbuduj();
                pokazInfo(tytul, data(nazwa), n);
            }
        });
    }

    /** Odczytuje w tle monety i wersje automatycznych kopii (zeby tez byly widoczne na liscie). */
    private void opiszAutomatyczne() {
        final String[] nazwy = autoNazwy;
        if (nazwy == null || autoWersja < 3) return;
        final String pakiet = pakiet();
        final android.content.Context c = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean nowe = false;
                for (String n : nazwy) {
                    if (isFinishing()) return;
                    if (OPISY.containsKey(pakiet + "|" + n)) continue;
                    try {
                        Bundle d = new Bundle();
                        d.putString("nazwa", n);
                        Bundle b = Gra.wywolaj(c, pakiet, "kopia_pobierz", d);
                        byte[] zip = b != null && b.getBoolean("ok") ? b.getByteArray("zip") : null;
                        if (zip == null) continue;
                        OPISY.put(pakiet + "|" + n, KopiaInfo.odczytaj(zip));
                        nowe = true;
                    } catch (Throwable ignored) {
                    }
                }
                if (nowe) ui.post(new Runnable() {
                    @Override
                    public void run() {
                        if (!isFinishing()) zbuduj();
                    }
                });
            }
        }, "cfal-kopie").start();
    }

    static byte[] czytaj(File f) throws Exception {
        FileInputStream in = new FileInputStream(f);
        try {
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[16384];
            int n;
            while ((n = in.read(b)) > 0) {
                bo.write(b, 0, n);
                if (bo.size() > 8 * 1024 * 1024) throw new Exception("too big");
            }
            return bo.toByteArray();
        } finally {
            in.close();
        }
    }

    /** "2026-12-06_15-20-11..." -> "2026-12-06 15:20:11" */
    static String data(String n) {
        if (n.length() >= 19 && n.charAt(10) == '_') return n.substring(0, 10) + " " + n.substring(11, 19).replace('-', ':');
        return n;
    }

    private String rozmiar(long b) {
        return b >= 1024 * 1024 ? String.format(Locale.US, "%.1f MB", b / 1048576.0) : (b + 1023) / 1024 + " KB";
    }

    // ------------------------------------------------------------------ widok

    private void zbuduj() {
        final int przewiniecie = lista != null ? lista.getScrollY() : 0;
        final ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        lista = sv;
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (autoPakiet != null) {
            zbudujAuto(sv, kor, przewiniecie);
            return;
        }
        // Android 5-9: lustro "Moich kopii" w Documents/Cars Client (zostaje po odinstalowaniu Clienta)
        Lustro.synchronizuj(this, katalog(this), new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) zbuduj();
            }
        });
        TextView wiecej = null;
        if (folder != null) {
            wiecej = Ui.okragly(this, "⋮", 22);
            wiecej.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    menuFolderu();
                }
            });
        }
        kor.addView(Ui.pasek(this, folder != null ? "📁  " + nazwaFolderu(folder) : t("backups"), true, wiecej));

        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 16));
        kor.addView(l);
        if (folder == null) {
            TextView info = Ui.tekst(this, t("backups_info"), 14, Ui.SZARY, false);
            info.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), Ui.dp(this, 14));
            l.addView(info);
        }

        l.addView(Ui.wiersz(this, "➕", t("backup_create"), t("backup_create_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                utworz();
            }
        }));

        // ---- przeniesienie zapisu ze starszej wersji do nowszej (gdy sa zainstalowane co najmniej dwie nasze gry)
        if (folder == null && pakietyAuto().size() >= 2) {
            l.addView(Ui.wiersz(this, "⏩", t("save_move"), t("save_move_desc"), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    wybierzPrzeniesienie();
                }
            }));
        }

        // ---- moje kopie (i foldery)
        if (folder == null) {
            LinearLayout nag = new LinearLayout(this);
            nag.setGravity(android.view.Gravity.CENTER_VERTICAL);
            nag.addView(naglowek(t("my_backups"), null), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            TextView nowy = Ui.przycisk(this, "➕ " + t("folder_new"), false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    utworzFolder();
                }
            });
            LinearLayout.LayoutParams ln = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ln.setMargins(0, Ui.dp(this, 6), 0, Ui.dp(this, 8));
            nag.addView(nowy, ln);
            l.addView(nag);
        }
        File[] foldery = folder == null ? foldery(this) : new File[0];
        for (final File f : foldery) {
            l.addView(Ui.wiersz(this, "📁", nazwaFolderu(f), String.format(t("folder_count"), moje(f).length), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    otworzFolder(f);
                }
            }));
        }
        File[] moje = moje(gdzie());
        if (moje.length == 0 && foldery.length == 0) {
            TextView brak = Ui.tekst(this, t(folder != null ? "folder_empty" : "no_my_backups"), 14, Ui.CIEMNOSZARY, false);
            brak.setPadding(Ui.dp(this, 4), Ui.dp(this, folder != null ? 8 : 0), Ui.dp(this, 4), Ui.dp(this, 12));
            l.addView(brak);
        }
        for (final File f : moje) {
            final String nazwa = nazwaUzytkownika(f);
            final KopiaInfo inf = opis(f);
            final String tytul = nazwa != null ? nazwa : data(f.getName());
            String opis = (inf.wersjaGry() != null ? "Cars " + inf.wersjaGry() + " · " : "")
                    + (nazwa != null ? data(f.getName()) + " · " : "")
                    + (inf.pliki >= 0 ? String.format(t("files_count"), inf.pliki) + " · " : "⚠ ") + rozmiar(f.length());
            l.addView(wierszKopii("💾", tytul, opis, inf, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    menuMojej(f, tytul, inf);
                }
            }, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pokazInfo(tytul, data(f.getName()), inf);
                }
            }));
        }
        if (folder != null) {
            pokaz(sv, przewiniecie);
            return;
        }

        // ---- automatyczne kopie (w grach): folder dla kazdej gry
        l.addView(naglowek(t("auto_backups"), t("auto_backups_desc")));
        java.util.List<String> gry = pakietyAuto();
        if (gry.isEmpty()) {
            TextView tx = Ui.tekst(this, "—", 14, Ui.CIEMNOSZARY, false);
            tx.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), Ui.dp(this, 12));
            l.addView(tx);
        }
        for (final String p : gry) {
            Integer ile = autoLiczby.get(p);
            String opis = ile == null ? t("working") : ile < 0 ? "—" : ile == 0 ? t("no_backups") : String.format(t("folder_count"), ile);
            LinearLayout w = Ui.wiersz(this, "", nazwaGry(p), opis, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(KopieActivity.this, KopieActivity.class).putExtra("auto", p));
                }
            });
            w.removeViewAt(0);
            android.widget.ImageView ik = new android.widget.ImageView(this);
            ik.setImageResource(ikonaGry(p));
            ik.setBackground(Ui.ksztalt(this, 0, 9, 0, 0));
            ik.setClipToOutline(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40));
            w.addView(ik, 0, lp);
            l.addView(w);
        }
        pokaz(sv, przewiniecie);
    }

    /** Nasze gry (z dostawca), ktorych automatyczne kopie mozna pokazac - od najnowszej wersji. */
    private java.util.List<String> pakietyAuto() {
        java.util.ArrayList<String> w = new java.util.ArrayList<>();
        for (String p : Gra.naszePakiety()) if (Gra.stan(this, p) == Gra.OK) w.add(p);
        return w;
    }

    /** Numer wersji do porownan: mniejszy = nowsza (kolejnosc IKONY_WERSJI). */
    private int wiek(String p) {
        int n = Gra.nrWersji(Gra.wersja(this, p));
        String os = Gra.wersjaOsobna(p);
        return n >= 0 ? n : os != null ? Gra.nrWersji(os) : 0;
    }

    /** Starsza -> nowsza, a oprocz tego 1.3.4d -> 1.3.0v (zapis przerabia ZapisDla130 w Gra.wywolaj). */
    private boolean moznaPrzeniesc(String z, String c) {
        return wiek(c) < wiek(z) || Gra.P134.equals(z) && Gra.P130.equals(c);
    }

    /** Pary skad -> dokad z zainstalowanych gier (moznaPrzeniesc). */
    private void wybierzPrzeniesienie() {
        final java.util.List<String> gry = pakietyAuto();
        java.util.Collections.sort(gry, new java.util.Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return wiek(a) - wiek(b);   // od najnowszej
            }
        });
        // krok 1: z ktorej gry (taka, z ktorej jest dokad przeniesc)
        final java.util.ArrayList<String> zrodla = new java.util.ArrayList<>();
        for (String p : gry)
            for (String c : gry)
                if (moznaPrzeniesc(p, c)) {
                    zrodla.add(p);
                    break;
                }
        if (zrodla.isEmpty()) return;
        java.util.Collections.reverse(zrodla);   // od najstarszej
        // zawsze oba kroki (skad -> dokad), nawet gdy wybor jest jeden - uzytkownik widzi, co sie dzieje
        String[] nazwy = new String[zrodla.size()];
        for (int i = 0; i < nazwy.length; i++) nazwy[i] = nazwaGry(zrodla.get(i));
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("save_move_from"))
                .setItems(nazwy, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int k) {
                        wybierzCel(zrodla.get(k), gry);
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    /** Krok 2: do ktorej gry. */
    private void wybierzCel(final String zrodlo, java.util.List<String> gry) {
        final java.util.ArrayList<String> cele = new java.util.ArrayList<>();
        for (String p : gry) if (moznaPrzeniesc(zrodlo, p)) cele.add(p);   // od najnowszej
        if (cele.isEmpty()) return;
        String[] nazwy = new String[cele.size()];
        for (int i = 0; i < nazwy.length; i++) nazwy[i] = nazwaGry(zrodlo) + "  →  " + nazwaGry(cele.get(i));
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("save_move_to"))
                .setItems(nazwy, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int k) {
                        przeniesZapis(zrodlo, cele.get(k));
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    /** Eksport zapisu ze starszej gry i import do nowszej (gra robi przedtem kopie automatyczna "przed zastapieniem"). */
    private void przeniesZapis(final String zrodlo, final String cel) {
        for (String p : new String[]{zrodlo, cel}) {
            int s = Gra.stan(this, p);
            if (s != Gra.OK) {
                Ui.bladGry(this, s);
                return;
            }
        }
        final String nazwaCelu = nazwaGry(cel);
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("save_move"))
                .setMessage(String.format(t("save_move_confirm"), nazwaGry(zrodlo), nazwaCelu))
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        przeniesTeraz(zrodlo, cel, nazwaCelu);
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    private void przeniesTeraz(final String zrodlo, final String cel, final String nazwaCelu) {
                        wywolaj(zrodlo, "eksport", null, 2, new Gra.Wynik() {
                            @Override
                            public void gotowe(Bundle b) {
                                byte[] zip = b.getByteArray("zip");
                                if ((zip == null || Oficjalna.sprawdzZip(zip) < 0) && b.getInt("pliki") == 0) {
                                    Ui.info(KopieActivity.this, t("no_save_yet"));
                                    return;
                                }
                                if (zip == null || Oficjalna.sprawdzZip(zip) < 0) {
                                    Ui.bladZRaportem(KopieActivity.this, t("failed"), "move: empty save (" + b.getInt("pliki") + " files)");
                                    return;
                                }
                                Bundle dane = new Bundle();
                                dane.putByteArray("zip", zip);
                                dane.putString("powod", "before_restore");
                                wywolaj(cel, "import", dane, 2, new Gra.Wynik() {
                                    @Override
                                    public void gotowe(Bundle b2) {
                                        autoLiczby.remove(cel);
                                        wczytajLiczbyAuto();
                                        Ui.info(KopieActivity.this, String.format(t("save_move_done"), nazwaCelu));
                                    }
                                });
                            }
                        });
    }


    /** "Cars 1.3.4d" - wersja zainstalowanej gry. */
    private String nazwaGry(String p) {
        String w = Gra.wersja(this, p);
        String os = Gra.wersjaOsobna(p);
        return "Cars " + (w != null ? w : os != null ? os : "");
    }

    private int ikonaGry(String p) {
        int n = Gra.nrWersji(Gra.wersja(this, p));
        if (n < 0 && Gra.wersjaOsobna(p) != null) n = Gra.nrWersji(Gra.wersjaOsobna(p));
        return n >= 0 ? Gra.IKONY_WERSJI[n] : R.drawable.w134;
    }

    /** Glowna lista: ile automatycznych kopii ma kazda gra. */
    private void wczytajLiczbyAuto() {
        for (final String p : pakietyAuto()) {
            Gra.wywolajAsync(this, p, "kopie", null, new Gra.Wynik() {
                @Override
                public void gotowe(Bundle b) {
                    String[] n = b != null && b.getBoolean("ok") ? b.getStringArray("nazwy") : null;
                    autoLiczby.put(p, b == null || !b.getBoolean("ok") ? -1 : n == null ? 0 : n.length);
                    zbuduj();
                }
            });
        }
    }

    /** Folder automatycznych kopii jednej gry. */
    private void zbudujAuto(ScrollView sv, LinearLayout kor, int przewiniecie) {
        kor.addView(Ui.pasek(this, nazwaGry(autoPakiet), true, null));
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 16));
        kor.addView(l);
        l.addView(naglowek(t("auto_backups"), t("auto_backups_desc")));
        if (autoNazwy == null) {
            TextView tx = Ui.tekst(this, autoBlad ? "—" : t("working"), 14, Ui.CIEMNOSZARY, false);
            tx.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), Ui.dp(this, 12));
            l.addView(tx);
        } else if (autoNazwy.length == 0) {
            TextView tx = Ui.tekst(this, t("no_backups"), 14, Ui.CIEMNOSZARY, false);
            tx.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), Ui.dp(this, 12));
            l.addView(tx);
        } else {
            for (int i = 0; i < autoNazwy.length; i++) {
                final String n = autoNazwy[i];
                String powod = n.contains("before_import") ? t("auto_before_import")
                        : n.contains("before_restore") ? t("auto_before_restore") : "";
                final String tytul = data(n);
                String opis = (powod.length() > 0 ? powod + " · " : "") + rozmiar(autoRozmiary != null && i < autoRozmiary.length ? autoRozmiary[i] : 0);
                // nazwa po skopiowaniu do "Moich kopii": skad pochodzi + oryginalna data
                final String nazwaKopii = (powod.length() > 0 ? powod + " · " : "") + tytul;
                l.addView(wierszKopii("🕒", tytul, opis, OPISY.get(kluczAuto(n)), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        menuAutomatycznej(n, tytul, nazwaKopii);
                    }
                }, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        infoAutomatycznej(n, tytul);
                    }
                }));
            }
        }
        pokaz(sv, przewiniecie);
    }

    private void pokaz(final ScrollView sv, final int przewiniecie) {
        sv.setFitsSystemWindows(true);
        setContentView(sv);
        if (przewiniecie > 0) sv.post(new Runnable() {   // po przebudowie zostan w tym samym miejscu listy
            @Override
            public void run() {
                sv.scrollTo(0, przewiniecie);
            }
        });
    }

    /** Wielkie litery wg jezyka aplikacji (tr: i -> İ), w grece bez akcentow (ΤΑ ΑΝΤΙΓΡΑΦΑ, nie ΑΝΤΊΓΡΑΦΆ). */
    private static String wielkie(String s) {
        String j = Gra.jezyk != null ? Gra.jezyk : "en";
        String w = s.toUpperCase(new Locale(j.contains("-") ? j.substring(0, j.indexOf('-')) : j));
        if (j.equals("el")) {
            w = java.text.Normalizer.normalize(w, java.text.Normalizer.Form.NFD).replace("́", "");
            w = java.text.Normalizer.normalize(w, java.text.Normalizer.Form.NFC);
        }
        return w;
    }

    private LinearLayout naglowek(String tytul, String opis) {
        LinearLayout n = new LinearLayout(this);
        n.setOrientation(LinearLayout.VERTICAL);
        n.setPadding(Ui.dp(this, 4), Ui.dp(this, 14), Ui.dp(this, 4), Ui.dp(this, 8));
        TextView t = Ui.tekst(this, wielkie(tytul), 13, Ui.ZLOTY, true);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        n.addView(t);
        if (opis != null) n.addView(Ui.tekst(this, opis, 13, Ui.CIEMNOSZARY, false));
        return n;
    }

    // ------------------------------------------------------------------ gra

    private boolean sprawdzGre() {
        int s = Gra.stan(this, pakiet());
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

    /** Wywolanie gry z oknem "Prosze czekac" i obsluga bledow (wymagana wersja dostawcy). */
    private void wywolaj(final String metoda, Bundle dane, final int minWersja, final Gra.Wynik w) {
        wywolaj(pakiet(), metoda, dane, minWersja, w);
    }

    private void wywolaj(String pakiet, final String metoda, Bundle dane, final int minWersja, final Gra.Wynik w) {
        final AlertDialog czekaj = Ui.czekaj(this, null);
        Gra.wywolajAsync(this, pakiet, metoda, dane, new Gra.Wynik() {
            @Override
            public void gotowe(Bundle b) {
                Ui.zamknijOkno(czekaj);
                if (b == null) {
                    Ui.bladGry(KopieActivity.this, Gra.BRAK_DOSTEPU);
                    return;
                }
                if (b.getInt("wersja", 1) < minWersja) {
                    Ui.info(KopieActivity.this, t("game_old"));
                    return;
                }
                if (!b.getBoolean("ok")) {
                    String blad = b.getString("blad", "?");
                    if (blad.contains("not a Cars save")) Ui.info(KopieActivity.this, t("not_cars_zip"));
                    else Ui.bladZRaportem(KopieActivity.this, blad, metoda + ": " + blad);
                    return;
                }
                w.gotowe(b);
            }
        });
    }

    private void wczytajAutomatyczne() {
        if (autoPakiet == null) {   // glowna lista: tylko liczby kopii w folderach gier
            wczytajLiczbyAuto();
            return;
        }
        if (Gra.stan(this, autoPakiet) != Gra.OK) {
            autoNazwy = null;
            autoBlad = true;
            zbuduj();
            return;
        }
        Gra.wywolajAsync(this, autoPakiet, "kopie", null, new Gra.Wynik() {
            @Override
            public void gotowe(Bundle b) {
                if (b != null && b.getBoolean("ok")) {
                    autoWersja = b.getInt("wersja", 1);
                    autoNazwy = b.getStringArray("nazwy");
                    autoRozmiary = b.getLongArray("rozmiary");
                    if (autoNazwy == null) autoNazwy = new String[0];
                    autoBlad = false;
                    opiszAutomatyczne();
                } else {
                    autoNazwy = null;
                    autoBlad = true;
                }
                zbuduj();
            }
        });
    }

    // ------------------------------------------------------------------ tworzenie kopii

    private void utworz() {
        wybierzGre(t("pick_game_from"), Gra.PAKIET, new WyborGry() {
            @Override
            public void wybrano(String p) {
                utworz(p);
            }
        });
    }

    private void utworz(final String zrodlo) {
        int s = Gra.stan(this, zrodlo);
        if (s != Gra.OK) {
            Ui.bladGry(this, s);
            return;
        }
        final EditText pole = pole(t("backup_name_hint"), "");
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("backup_create"))
                .setMessage(t("backup_create_desc"))
                .setView(wRamce(pole))
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        final String nazwa = pole.getText().toString();
                        wywolaj(zrodlo, "eksport", null, 2, new Gra.Wynik() {
                            @Override
                            public void gotowe(Bundle b) {
                                byte[] zip = b.getByteArray("zip");
                                int n = zip == null ? -1 : Oficjalna.sprawdzZip(zip);
                                if (n < 0 && b.getInt("pliki") == 0) {
                                    Ui.info(KopieActivity.this, t("no_save_yet"));     // swiezo zainstalowana gra
                                    return;
                                }
                                if (n < 0) {
                                    Ui.bladZRaportem(KopieActivity.this, t("failed"), "backup: empty save (" + b.getInt("pliki") + " files)");
                                    return;
                                }
                                try {
                                    zapiszMoja(gdzie(), zip, nazwa);
                                    zbuduj();
                                    Ui.info(KopieActivity.this, String.format(t("backup_created"), n));
                                } catch (Throwable e) {
                                    Ui.bladZRaportem(KopieActivity.this, t("failed"), "backup write: " + e);
                                }
                            }
                        });
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    // ------------------------------------------------------------------ menu kopii

    private void menuMojej(final File f, final String opis, final KopiaInfo inf) {
        String[] opcje = {"♻️  " + t("replace"), "ℹ️  " + t("info"), "📁  " + t("folder_move"), "📤  " + t("save_zip"), Ui.emoji("🗑", "❌") + "  " + t("backup_delete")};
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(opis)
                .setItems(opcje, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int k) {
                        if (k == 0) {
                            wybierzGre(t("pick_game_to"), pakietDla(inf.wersjaGry()), new WyborGry() {
                                @Override
                                public void wybrano(String p) {
                                    wczytajDo(p, f, opis);
                                }
                            });
                        } else if (k == 1) {
                            pokazInfo(opis, data(f.getName()), inf);
                        } else if (k == 2) {
                            wybierzFolder(f);
                        } else if (k == 3) {
                            try {
                                zapiszJako(czytaj(f), "Cars_backup_" + f.getName());
                            } catch (Throwable e) {
                                Ui.bladZRaportem(KopieActivity.this, t("failed"), "read backup: " + e);
                            }
                        } else {
                            potwierdzUsuniecie(opis, new Runnable() {
                                @Override
                                public void run() {
                                    f.delete();
                                    plikNazwy(f).delete();
                                    zbuduj();
                                    Ui.komunikat(KopieActivity.this, t("backup_deleted"));
                                }
                            });
                        }
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    /** Wczytuje moja kopie do wybranej gry (zastepuje jej zapis; gra robi wczesniej kopie "przed zastapieniem"). */
    private void wczytajDo(final String cel, final File f, final String opis) {
        int s = Gra.stan(this, cel);
        if (s != Gra.OK) {
            Ui.bladGry(this, s);
            return;
        }
        final String gdzie = opis + "  →  " + nazwaGry(cel);
            zastap(gdzie, new Runnable() {
                @Override
                public void run() {
                    final byte[] zip;
                    try {
                        zip = czytaj(f);
                    } catch (Throwable e) {
                        Ui.bladZRaportem(KopieActivity.this, t("failed"), "read backup: " + e);
                        return;
                    }
                    if (Oficjalna.sprawdzZip(zip) < 0) {
                        Ui.info(KopieActivity.this, t("not_cars_zip"));
                        return;
                    }
                    final Bundle dane = new Bundle();
                    dane.putByteArray("zip", zip);
                    dane.putString("powod", "before_restore");  // gra 10b: kopia automatyczna "przed zastapieniem"
                    wywolaj(cel, "import", dane, 2, new Gra.Wynik() {
                        @Override
                        public void gotowe(Bundle b) {
                            celZastapienia = cel;
                            zastapiono(b.getInt("pliki"));
                        }
                    });
                }
            });
    }

    private String celZastapienia = null;   // gra, do ktorej wczytano moja kopie (dla "Graj")

    private void menuAutomatycznej(final String nazwa, final String opis, final String nazwaKopii) {
        String[] opcje = {"♻️  " + t("replace"), "ℹ️  " + t("info"), "💾  " + t("save_to_mine"), Ui.emoji("🗑", "❌") + "  " + t("backup_delete")};
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(opis)
                .setItems(opcje, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int k) {
                        if (k == 1) {
                            infoAutomatycznej(nazwa, opis);
                            return;
                        }
                        if (!sprawdzGre()) return;
                        final Bundle dane = new Bundle();
                        dane.putString("nazwa", nazwa);
                        if (k == 0) {
                            zastap(opis, new Runnable() {
                                @Override
                                public void run() {
                                    wywolaj("przywroc", dane, 2, new Gra.Wynik() {
                                        @Override
                                        public void gotowe(Bundle b) {
                                            zastapiono(b.getInt("pliki"));
                                        }
                                    });
                                }
                            });
                        } else if (k == 2) {
                            wywolaj("kopia_pobierz", dane, 3, new Gra.Wynik() {
                                @Override
                                public void gotowe(Bundle b) {
                                    byte[] zip = b.getByteArray("zip");
                                    try {
                                        if (zip == null || Oficjalna.sprawdzZip(zip) < 0) throw new Exception("not a Cars save");
                                        zapiszMoja(katalog(KopieActivity.this, pakiet()), zip, nazwaKopii);
                                        zbuduj();
                                        Ui.komunikat(KopieActivity.this, t("copied_to_mine"));
                                    } catch (Throwable e) {
                                        Ui.bladZRaportem(KopieActivity.this, t("failed"), "copy auto backup: " + e);
                                    }
                                }
                            });
                        } else {
                            potwierdzUsuniecie(opis, new Runnable() {
                                @Override
                                public void run() {
                                    wywolaj("kopia_usun", dane, 3, new Gra.Wynik() {
                                        @Override
                                        public void gotowe(Bundle b) {
                                            Ui.komunikat(KopieActivity.this, t("backup_deleted"));
                                            wczytajAutomatyczne();
                                        }
                                    });
                                }
                            });
                        }
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    private void potwierdzUsuniecie(String opis, final Runnable usun) {
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("backup_delete"))
                .setMessage(String.format(t("backup_delete_confirm"), opis))
                .setPositiveButton(t("backup_delete"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        usun.run();
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    /** Zastapienie obecnej gry kopia: ostrzezenie w 2 krokach, w drugim przycisk aktywny po 3 s. */
    private void zastap(final String opis, final Runnable wykonaj) {
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle("⚠️  " + t("replace_title1"))
                .setMessage(String.format(t("replace_step1"), opis))
                .setPositiveButton(t("next"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        krok2(wykonaj);
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }

    private void krok2(final Runnable wykonaj) {
        final AlertDialog d = new AlertDialog.Builder(this, Ui.dialog())
                .setTitle("⛔  " + t("replace_title2"))
                .setMessage(t("replace_step2"))
                .setPositiveButton(t("replace_yes"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dd, int i) {
                        wykonaj.run();
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .create();
        d.show();
        final Button tak = d.getButton(AlertDialog.BUTTON_POSITIVE);
        final String napis = t("replace_yes");
        tak.setEnabled(false);
        tak.setTextColor(Ui.AKCENT);
        tak.setAlpha(0.4f);  // wyszarzony w czasie odliczania - widac, ze jeszcze nie dziala
        for (int s = 3; s >= 0; s--) {
            final int zostalo = s;
            ui.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!d.isShowing()) return;
                    if (zostalo > 0) {
                        tak.setText(napis + " (" + zostalo + ")");
                    } else {
                        tak.setText(napis);
                        tak.setEnabled(true);
                        tak.setAlpha(1f);
                    }
                }
            }, (3 - s) * 1000L);
        }
    }

    private void zastapiono(int pliki) {
        final String gra = celZastapienia != null ? celZastapienia : pakiet();
        celZastapienia = null;
        if (autoPakiet != null) wczytajAutomatyczne();
        else wczytajLiczbyAuto();
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle("Cars Client")
                .setMessage(String.format(t("replaced"), pliki))
                .setPositiveButton("▶  " + t("play"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        if (!gra.equals(Gra.PAKIET)) {   // kopia innej gry niz wybrana na Starcie - grac w te
                            String w = Gra.wersja(KopieActivity.this, gra);
                            String os = Gra.wersjaOsobna(gra);
                            Gra.wybrana = os != null ? os : w != null ? w : "";
                            Gra.wczytaj(KopieActivity.this);
                        }
                        Gra.uruchom(KopieActivity.this);
                    }
                })
                .setNegativeButton("OK", null)
                .show();
    }

    // ------------------------------------------------------------------ zapis do pliku

    private void zapiszJako(byte[] zip, String nazwa) {
        doZapisu = zip;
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
    public void onRequestPermissionsResult(int kod, String[] prawa, int[] wyniki) {
        super.onRequestPermissionsResult(kod, prawa, wyniki);
        if (kod == Lustro.PROSBA) zbuduj();   // zgoda -> pierwsza synchronizacja lustra
    }

    @Override
    protected void onActivityResult(int kod, int wynik, Intent dane) {
        super.onActivityResult(kod, wynik, dane);
        if (kod != ZAPISZ_ZIP || wynik != RESULT_OK || dane == null || dane.getData() == null || doZapisu == null) {
            doZapisu = null;
            return;
        }
        Uri u = dane.getData();
        try {
            OutputStream o = getContentResolver().openOutputStream(u, "w");
            o.write(doZapisu);
            o.close();
            Ui.info(this, t("zip_saved"));
        } catch (Throwable e) {
            Ui.bladZRaportem(this, t("failed"), "write ZIP: " + e);
        }
        doZapisu = null;
    }
}
