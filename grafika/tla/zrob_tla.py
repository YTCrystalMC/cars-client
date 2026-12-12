# Zdjecia od YTCrystalMC -> res/drawable-nodpi (karta Start: tlo zalezne od wersji gry; pustynia: "O aplikacji")
import os
from PIL import Image, ImageFilter
K = os.path.dirname(os.path.abspath(__file__)); R = os.path.join(K, '..', '..', 'res', 'drawable-nodpi')
def wez(n): return Image.open(os.path.join(K, n)).convert('RGB')
def zapisz(im, n, q=84):
    f = os.path.join(R, n + '.webp'); im.save(f, 'WEBP', quality=q, method=6); print(n, im.size, os.path.getsize(f))
zapisz(wez('zrodlo_pustynia.jpg'), 'tlo_pustynia')
zapisz(wez('zrodlo_tokio.jpg').crop((0, 0, 1280, 602)), 'tlo_tokio')        # 1.3.x (bez logo w rogu)
zapisz(wez('zrodlo_lod.jpg').crop((0, 0, 1280, 668)), 'tlo_lod')            # 1.2.x (bez znaku wodnego w rogu)
zapisz(wez('zrodlo_swieta.jpg').resize((960, 720), Image.LANCZOS), 'tlo_swieta')   # 1.1.x
m = wez('zrodlo_mcqueen.png')                                              # 1.0.x (oryginal tylko 310x150)
zapisz(m.crop((2, 2, 308, 148)).resize((1224, 584), Image.LANCZOS).filter(ImageFilter.UnsharpMask(3, 60, 2)), 'tlo_jasne', 88)
