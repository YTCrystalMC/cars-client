package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;

/** Miejsce na koncie Google: zolte ostrzezenie ponizej 250 MB, czerwone, gdy zapisu nie da sie juz wyslac. */
final class Miejsce {
    static final int DOBRZE = 0, MALO = 1, PELNO = 2;
    private static final long MALO_B = 250L << 20, PELNO_B = 200L << 10;

    private Miejsce() {}

    private static String t(String k) {
        return Teksty.t(Gra.jezyk, k);
    }

    static int poziom(Context c) {
        long w = Dysk.wolne(c);
        return !Dysk.polaczony(c) || w < 0 || w >= MALO_B ? DOBRZE : w < PELNO_B ? PELNO : MALO;
    }

    static String tytul(Context c) {
        if (poziom(c) == PELNO) return t("cl_full");
        String s = android.text.format.Formatter.formatShortFileSize(c, Dysk.wolne(c));
        return String.format(t("cl_low"), "\u2068" + s + "\u2069");
    }

    static String opis(Context c) {
        return t(poziom(c) == PELNO ? "cl_full_d" : "cl_low_d");
    }

    static int kolor(Context c) {
        return poziom(c) == PELNO ? (Ui.ciemny ? 0xFFFF6B6B : 0xFFD32F2F) : (Ui.ciemny ? 0xFFFFC83D : 0xFF8A6100);
    }

    /** Strona Google z miejscem na koncie. */
    static void zwolnij(Activity a) {
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://one.google.com/storage")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable e) {
            Ui.info(a, "one.google.com/storage");
        }
    }

    static void okno(final Activity a, final Runnable zmienKonto) {
        if (poziom(a) == DOBRZE) return;
        new AlertDialog.Builder(a, Ui.dialog()).setTitle("⚠️  " + tytul(a)).setMessage(opis(a))
                .setPositiveButton(t("cl_free"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        zwolnij(a);
                    }
                }).setNegativeButton(t("cl_change"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        if (zmienKonto != null) zmienKonto.run();
                        else a.startActivity(new Intent(a, ChmuraActivity.class));
                    }
                }).setNeutralButton(t("cancel"), null).show();
    }
}
