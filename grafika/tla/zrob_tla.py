# Tla kart wersji w Cars Client – od 13.12.2026 z oryginalnych ekranow ladowania gry (gra-cars\ekrany_ladowania\)
# Stara wersja (zdjecia od YTCrystalMC): stare_2026-12-13\
import os
from PIL import Image
K = os.path.dirname(os.path.abspath(__file__)); R = os.path.join(K, '..', '..', 'res', 'drawable-nodpi')
def wez(n): return Image.open(os.path.join(K, n)).convert('RGBA')
def zapisz(im, n, q=90):
    f = os.path.join(R, n + '.webp'); im.convert('RGB').save(f, 'WEBP', quality=q, method=6); print(n, im.size, os.path.getsize(f))
LOGO = wez('zrodlo_gra_logo_512.png'); LOGO = LOGO.crop(LOGO.getchannel('A').getbbox())
def z_logo(im, szer):                     # logo Cars w lewym gornym rogu (jak na starych tlach)
    l = LOGO.resize((szer, round(LOGO.height * szer / LOGO.width)), Image.LANCZOS)
    m = round(im.width * 0.025); im.alpha_composite(l, (m, m)); return im
zapisz(wez('zrodlo_gra_tokio_1136x768.png'), 'tlo_tokio')                                   # 1.3.x – logo juz w obrazie
zapisz(z_logo(wez('zrodlo_gra_lod_1136x768.png'), 300), 'tlo_lod')                         # 1.2.x
zapisz(z_logo(wez('zrodlo_gra_swieta_lustro_1880x692.png'), 270), 'tlo_swieta')   # 1.1.x – oryginal 1024x1024 jest rozciagniety w pionie, sciesniony do 1024x692 i poszerzony lustrzanymi, lekko rozmytymi bokami do 1880x692 (poszerzanie_1.1.0, 14.12)
zapisz(z_logo(wez('zrodlo_gra_pustynia_lustro_1880x692.png'), 270), 'tlo_jasne')   # 1.0.x – poszerzone poszerz.py (14.12)
