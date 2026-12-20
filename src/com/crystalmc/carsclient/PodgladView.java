package com.crystalmc.carsclient;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** Na zegarku okragla tarcza (0 = caly obraz wpisany w kolo, 1 = obraz na cala tarcze, 2 = 16:9 na cala szerokosc). Rysunek telefonu w poziomie: tryb 0 = obraz 16:9 z czarnymi paskami, tryb 1 = obraz na calym ekranie. */
final class PodgladView extends View {
    private final int tryb;
    int maxWys = 0;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    PodgladView(Context c, int tryb) {
        super(c);
        this.tryb = tryb;
    }

    @Override
    protected void onMeasure(int w, int h) {
        int szer = MeasureSpec.getSize(w);
        int wys = Math.round(szer / 2.25f);
        if (Ui.prawdziwyZegarek) wys = Math.round(maxWys * 1.7f);
        else if (maxWys > 0 && wys > maxWys) wys = maxWys;
        setMeasuredDimension(szer, wys);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float d = getResources().getDisplayMetrics().density;
        // obudowa telefonu (20:9)
        float ramka = 5 * d;
        float tw = w - 4 * d, th = tw / 2.2f;
        if (th > h - 4 * d) { th = h - 4 * d; tw = th * 2.2f; }
        float x0 = (w - tw) / 2, y0 = (h - th) / 2;
        RectF tel = new RectF(x0, y0, x0 + tw, y0 + th);
        final boolean zeg = Ui.prawdziwyZegarek;
        if (zeg) {
            float r = (h - 4 * d) / 2;
            tel = new RectF(w / 2 - r, h / 2 - r, w / 2 + r, h / 2 + r);
        }
        float rog = zeg ? tel.width() / 2 : 14 * d;
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF0D0E11);
        c.drawRoundRect(tel, rog, rog, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2 * d);
        p.setColor(0xFF555A64);
        c.drawRoundRect(tel, rog, rog, p);
        // ekran
        RectF ekr = new RectF(tel.left + ramka, tel.top + ramka, tel.right - ramka, tel.bottom - ramka);
        RectF gra = new RectF(ekr);
        if (zeg) {
            if (tryb != 1) {
                float gw = ekr.width() * (tryb == 0 ? 0.863f : 1f), gh = gw * 9f / 16f;
                gra = new RectF(ekr.centerX() - gw / 2, ekr.centerY() - gh / 2, ekr.centerX() + gw / 2, ekr.centerY() + gh / 2);
            }
        } else if (tryb == 0) {
            float gw = ekr.height() * 16f / 9f;
            float gx = ekr.centerX() - gw / 2;
            gra = new RectF(gx, ekr.top, gx + gw, ekr.bottom);
        }
        c.save();
        if (zeg) {
            Path kolo = new Path();
            kolo.addOval(ekr, Path.Direction.CW);
            c.clipPath(kolo);
        }
        c.clipRect(gra);
        // niebo i pustynia
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, gra.top, 0, gra.bottom,
                new int[]{0xFF5EC8F2, 0xFFBFE8F7, 0xFFF2B266, 0xFFD9843F}, new float[]{0f, 0.45f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(gra, p);
        p.setShader(null);
        // skaly
        p.setColor(0xFFC8693A);
        Path s = new Path();
        float bh = gra.top + gra.height() * 0.5f;
        s.moveTo(gra.left, bh);
        s.lineTo(gra.left + gra.width() * 0.12f, bh - gra.height() * 0.22f);
        s.lineTo(gra.left + gra.width() * 0.25f, bh - gra.height() * 0.18f);
        s.lineTo(gra.left + gra.width() * 0.32f, bh);
        s.close();
        c.drawPath(s, p);
        s.reset();
        s.moveTo(gra.right - gra.width() * 0.35f, bh);
        s.lineTo(gra.right - gra.width() * 0.25f, bh - gra.height() * 0.26f);
        s.lineTo(gra.right - gra.width() * 0.1f, bh - gra.height() * 0.2f);
        s.lineTo(gra.right, bh);
        s.close();
        c.drawPath(s, p);
        // droga
        p.setColor(0xFF4A4C52);
        s.reset();
        s.moveTo(gra.centerX() - gra.width() * 0.05f, bh);
        s.lineTo(gra.centerX() + gra.width() * 0.05f, bh);
        s.lineTo(gra.centerX() + gra.width() * 0.32f, gra.bottom);
        s.lineTo(gra.centerX() - gra.width() * 0.32f, gra.bottom);
        s.close();
        c.drawPath(s, p);
        // auto (czerwone)
        float aw = gra.width() * 0.16f, ah = aw * 0.42f;
        float ax = gra.centerX() - aw / 2, ay = gra.bottom - gra.height() * 0.12f - ah;
        p.setColor(0xFFE53935);   // Zygzak - zawsze czerwony
        c.drawRoundRect(new RectF(ax, ay, ax + aw, ay + ah), ah * 0.4f, ah * 0.4f, p);
        p.setColor(0xFF1A1A1A);
        c.drawCircle(ax + aw * 0.22f, ay + ah, ah * 0.28f, p);
        c.drawCircle(ax + aw * 0.78f, ay + ah, ah * 0.28f, p);
        p.setColor(0xFFBFE8F7);
        c.drawRoundRect(new RectF(ax + aw * 0.3f, ay + ah * 0.12f, ax + aw * 0.7f, ay + ah * 0.5f), 3 * d, 3 * d, p);
        // dymek nad autem (w trybie pelnym lekko przesuniety)
        float przes = tryb == 1 && !zeg ? gra.width() * 0.09f : 0;
        float dw = aw * 0.9f, dh = ah * 0.75f;
        float dx = gra.centerX() - dw / 2 + przes, dy = ay - dh - ah * 0.55f;
        p.setColor(0xFFFFFFFF);
        c.drawRoundRect(new RectF(dx, dy, dx + dw, dy + dh), dh * 0.4f, dh * 0.4f, p);
        s.reset();
        s.moveTo(dx + dw / 2 - dh * 0.25f, dy + dh);
        s.lineTo(dx + dw / 2 + dh * 0.25f, dy + dh);
        s.lineTo(dx + dw / 2, dy + dh * 1.4f);
        s.close();
        c.drawPath(s, p);
        p.setColor(Ui.ZLOTY);
        c.drawCircle(dx + dw / 2, dy + dh / 2, dh * 0.25f, p);
        if (zeg) {   // przyciski gry w rogach: w trybie 1 ucina je tarcza
            float bw = gra.width() * 0.24f, bh2 = gra.width() * 0.085f, od = gra.width() * 0.02f;
            p.setColor(0xFFD32F2F);
            c.drawRect(gra.left + od, gra.bottom - od - bh2, gra.left + od + bw, gra.bottom - od, p);
            p.setColor(0xFF43A047);
            c.drawRect(gra.right - od - bw * 0.8f, gra.bottom - od - bh2, gra.right - od, gra.bottom - od, p);
            p.setColor(0xFFF2F2F2);
            c.drawRect(gra.right - od - bw * 0.6f, gra.top + od, gra.right - od, gra.top + od + bh2, p);
        }
        c.restore();
        // paski po bokach w trybie 16:9
        if (tryb == 0 && !zeg) {
            p.setColor(0xFF000000);
            c.drawRect(ekr.left, ekr.top, gra.left, ekr.bottom, p);
            c.drawRect(gra.right, ekr.top, ekr.right, ekr.bottom, p);
        }
    }
}
