"""Poszerza obraz do proporcji karty Start: ostry srodek, boki = lustro brzegow, rozmycie narastajace plynnie.
Uzycie: python -I poszerz.py wejscie.png wyjscie.png [szerokosc=1880]   (metoda z 14.12, tlo 1.1.0 i 1.0.1)"""
import sys
from PIL import Image, ImageFilter, ImageOps
im = Image.open(sys.argv[1]).convert('RGB'); w, h = im.size
W = int(sys.argv[3]) if len(sys.argv) > 3 else round(h * 1880 / 692); x0 = (W - w) // 2
base = Image.new('RGB', (W, h)); base.paste(im, (x0, 0))
base.paste(ImageOps.mirror(im.crop((0, 0, x0, h))), (0, 0))
base.paste(ImageOps.mirror(im.crop((w - (W - x0 - w), 0, w, h))), (x0 + w, 0))
def maska(a, b):          # 255 przy odleglosci od srodka <= a, 0 przy >= b
    m = Image.new('L', (W, 1))
    for x in range(W):
        d = max(x0 - x, x - (x0 + w - 1))
        m.putpixel((x, 0), max(0, min(255, int(255 * (b - d) / (b - a)))))
    return m.resize((W, h))
wynik = base.filter(ImageFilter.GaussianBlur(26))
wynik.paste(base.filter(ImageFilter.GaussianBlur(12)), (0, 0), maska(40, 260))
wynik.paste(base.filter(ImageFilter.GaussianBlur(5)), (0, 0), maska(-40, 120))
wynik.paste(base, (0, 0), maska(-120, 20))
wynik.save(sys.argv[2]); print(sys.argv[2], wynik.size)
