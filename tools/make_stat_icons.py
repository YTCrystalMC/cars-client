# Ikony statystyk Cars Client (poziom / monety / diamenty) wyciete z grafik gry 1.3.4d.
# Odtworzone 2026-12-12 wg przepisu zatwierdzonego przez uzytkownika (NOTATKI_CLAUDE.md / wiedza\SKALA_I_EKRAN.md):
#   przyciac do alfa > PROG (bez cienia/poswiaty), dluzszy bok skalowac do 96*k (LANCZOS, round), wysrodkowac na 96x96.
#   Sprawdzone 12.12: z domyslnymi k wynik = obecne ikony w res\ co do piksela (roznica 0).
#   gwiazdka k=0.93, moneta k=0.88, diament k=0.94.
# Zrodlo: pliki_gry_czyste_archive_org\...\files\swf_images.bar (to ZIP):
#   Spritesheet_1.png (2048x2048): gwiazdka (1,118,107,225), diament (421,155,488,213)
#   icon_coinlarge.png (128x128) - moneta, ma duzy polprzezroczysty cien w lewym gornym rogu (odcina go prog alfa).
# Uzycie:  python -I zrob_ikony_stat.py <folder_wyjsciowy> [k_poziom k_monety k_diamenty]
#   Domyslnie NIE nadpisuje res\ - podaj folder tymczasowy, porownaj, dopiero potem kopiuj do
#   cars-client\res\drawable-nodpi\ (ik_poziom.png, ik_monety.png, ik_diamenty.png).
import sys, os, io, zipfile
from PIL import Image

BAR = os.environ.get("CFAL_BAR", "swf_images.bar")  # plik z files/ gry; sciezka w zmiennej CFAL_BAR
BOK = 96
PROG = 60
RAMKI = {  # nazwa: (plik w swf_images.bar, ramka (x0,y0,x1,y1) albo None = caly obraz, k)
    "ik_poziom": ("Spritesheet_1.png", (1, 118, 107, 225), 0.93),
    "ik_monety": ("icon_coinlarge.png", None, 0.88),
    "ik_diamenty": ("Spritesheet_1.png", (421, 155, 488, 213), 0.94),
}


def zrob(obraz, k):
    a = obraz.split()[-1].point(lambda v: 255 if v > PROG else 0)
    obraz = obraz.crop(a.getbbox())
    w, h = obraz.size
    s = BOK * k / max(w, h)
    nw, nh = max(1, round(w * s)), max(1, round(h * s))
    obraz = obraz.resize((nw, nh), Image.LANCZOS)
    wyn = Image.new("RGBA", (BOK, BOK), (0, 0, 0, 0))
    # paste BEZ maski (kopiuje tez alfa 1:1) - tak powstaly ikony zatwierdzone 12.12; z maska wychodza inne piksele
    wyn.paste(obraz, ((BOK - nw) // 2, (BOK - nh) // 2))
    return wyn


def main():
    wyj = sys.argv[1]
    ks = [float(x) for x in sys.argv[2:5]] if len(sys.argv) >= 5 else None
    os.makedirs(wyj, exist_ok=True)
    z = zipfile.ZipFile(BAR)
    for i, (nazwa, (plik, ramka, k)) in enumerate(RAMKI.items()):
        if ks: k = ks[i]
        im = Image.open(io.BytesIO(z.read(plik))).convert("RGBA")
        if ramka: im = im.crop(ramka)
        zrob(im, k).save(os.path.join(wyj, nazwa + ".png"), optimize=True)
        print(nazwa, "k =", k)


if __name__ == "__main__":
    main()
