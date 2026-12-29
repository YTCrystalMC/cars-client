package com.crystalmc.carsclient;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/** Udostepnia plik raportu (.txt albo .zip: raport + zapis gry) aplikacji pocztowej jako zalacznik (tylko odczyt, tylko z cache/raport). */
public final class PlikiDostawca extends ContentProvider {
    static final String AUTORYTET = "com.crystalmc.carsclient.pliki";
    static final String KATALOG = "raport";

    /** W files/ (nie w cache/): system nie skasuje zgloszenia, zanim poczta je wysle. */
    static File katalog(android.content.Context c) {
        return new File(c.getFilesDir(), KATALOG);
    }

    static Uri uri(String nazwa) {
        return Uri.parse("content://" + AUTORYTET + "/" + Uri.encode(nazwa));
    }

    private File plik(Uri u) throws FileNotFoundException {
        String n = u.getLastPathSegment();
        if (n == null || !n.matches("[A-Za-z0-9_.\\-]+\\.(txt|zip)")) throw new FileNotFoundException(String.valueOf(u));
        File f = new File(katalog(getContext()), n);
        if (!f.isFile()) throw new FileNotFoundException(n);
        return f;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri u, String tryb) throws FileNotFoundException {
        return ParcelFileDescriptor.open(plik(u), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Cursor query(Uri u, String[] kol, String s, String[] sa, String o) {
        File f;
        try {
            f = plik(u);
        } catch (FileNotFoundException e) {
            return null;
        }
        if (kol == null) kol = new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor c = new MatrixCursor(kol, 1);
        Object[] w = new Object[kol.length];
        for (int i = 0; i < kol.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(kol[i])) w[i] = f.getName();
            else if (OpenableColumns.SIZE.equals(kol[i])) w[i] = f.length();
        }
        c.addRow(w);
        return c;
    }

    @Override
    public String getType(Uri u) {
        return String.valueOf(u.getLastPathSegment()).endsWith(".zip") ? "application/zip" : "text/plain";
    }

    @Override
    public Uri insert(Uri u, ContentValues v) { return null; }

    @Override
    public int delete(Uri u, String s, String[] a) { return 0; }

    @Override
    public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
