package com.crystalmc.carsclient;

import java.util.HashMap;

/** Nazwy i opisy trybu obrazu. Telefon: Klasyczny 16:9 / Pelny ekran (Teksty), zegarek: Caly obraz / Pelna szerokosc / Na cala tarcze (19.12.2026, 32 jezyki). */
final class TekstyObraz {
    // 0 nazwa trybu 0, 1 nazwa trybu 1, 2 opis trybu 0, 3 opis trybu 1, 4 nazwa trybu 2, 5 opis trybu 2
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        M.put(kod, s);
    }

    static {
        w("en", "Whole picture", "Full dial", "Everything is visible, smaller picture", "Bigger picture, corners are cut off", "Full width", "Slightly bigger, edges of corner buttons are cut off");
        w("pl", "Cały obraz", "Na całą tarczę", "Widać wszystko, obraz jest mniejszy", "Większy obraz, ale rogi są ucięte", "Pełna szerokość", "Trochę większy obraz, brzegi przycisków w rogach są ucięte");
        w("ru", "Весь экран игры", "На весь циферблат", "Видно всё, изображение меньше", "Изображение крупнее, углы обрезаны", "На всю ширину", "Немного крупнее, края угловых кнопок обрезаны");
        w("uk", "Усе зображення", "На весь циферблат", "Видно все, зображення менше", "Зображення більше, кути обрізані", "На всю ширину", "Трохи більше, краї кутових кнопок обрізані");
        w("de", "Ganzes Bild", "Ganzes Display", "Alles sichtbar, kleineres Bild", "Größeres Bild, Ecken abgeschnitten", "Volle Breite", "Etwas größer, Ränder der Ecktasten abgeschnitten");
        w("fr", "Image entière", "Plein cadran", "Tout est visible, image plus petite", "Image plus grande, coins coupés", "Pleine largeur", "Un peu plus grand, bords des boutons d'angle coupés");
        w("es", "Imagen completa", "Toda la esfera", "Se ve todo, imagen más pequeña", "Imagen más grande, esquinas cortadas", "Ancho completo", "Algo más grande, bordes de los botones cortados");
        w("it", "Immagine intera", "Tutto il quadrante", "Si vede tutto, immagine più piccola", "Immagine più grande, angoli tagliati", "Larghezza intera", "Un po' più grande, bordi dei pulsanti tagliati");
        w("pt", "Imagem inteira", "Mostrador inteiro", "Mostra tudo, imagem menor", "Imagem maior, cantos cortados", "Largura total", "Um pouco maior, bordas dos botões cortadas");
        w("tr", "Tüm görüntü", "Tam kadran", "Her şey görünür, görüntü daha küçük", "Daha büyük görüntü, köşeler kesilir", "Tam genişlik", "Biraz daha büyük, köşe düğmelerinin kenarları kesilir");
        w("ja", "全体を表示", "文字盤いっぱい", "すべて見えますが、画面は小さめ", "画面は大きいですが、四隅が切れます", "横幅いっぱい", "少し大きめ、四隅のボタンの端が切れます");
        w("ko", "전체 화면 표시", "다이얼 가득", "모두 보이지만 화면이 작음", "화면이 크지만 모서리가 잘림", "전체 너비", "조금 더 크지만 모서리 버튼 끝이 잘림");
        w("zh-CN", "完整画面", "铺满表盘", "显示全部内容，画面较小", "画面更大，但四角被裁切", "全宽", "画面稍大，角落按钮边缘被裁切");
        w("zh-TW", "完整畫面", "填滿錶面", "顯示全部內容，畫面較小", "畫面較大，但四角被裁切", "全寬", "畫面稍大，角落按鈕邊緣被裁切");
        w("ar", "الصورة كاملة", "ملء الشاشة", "كل شيء ظاهر، الصورة أصغر", "صورة أكبر، الزوايا مقطوعة", "العرض الكامل", "أكبر قليلًا، حواف أزرار الزوايا مقطوعة");
        w("hi", "पूरी तस्वीर", "पूरा डायल", "सब कुछ दिखता है, तस्वीर छोटी", "बड़ी तस्वीर, कोने कटे हुए", "पूरी चौड़ाई", "थोड़ा बड़ा, कोने के बटनों के किनारे कटे हुए");
        w("id", "Gambar utuh", "Layar penuh jam", "Semua terlihat, gambar lebih kecil", "Gambar lebih besar, sudut terpotong", "Lebar penuh", "Sedikit lebih besar, tepi tombol sudut terpotong");
        w("vi", "Toàn bộ hình", "Kín mặt đồng hồ", "Thấy mọi thứ, hình nhỏ hơn", "Hình lớn hơn, góc bị cắt", "Toàn chiều rộng", "Lớn hơn một chút, mép nút ở góc bị cắt");
        w("th", "ภาพทั้งหมด", "เต็มหน้าปัด", "เห็นทุกอย่าง ภาพเล็กลง", "ภาพใหญ่ขึ้น แต่มุมถูกตัด", "เต็มความกว้าง", "ใหญ่ขึ้นเล็กน้อย ขอบปุ่มที่มุมถูกตัด");
        w("nl", "Volledig beeld", "Hele wijzerplaat", "Alles zichtbaar, kleiner beeld", "Groter beeld, hoeken afgesneden", "Volledige breedte", "Iets groter, randen van hoekknoppen afgesneden");
        w("cs", "Celý obraz", "Na celý ciferník", "Vidíte vše, obraz je menší", "Větší obraz, rohy jsou oříznuté", "Celá šířka", "O něco větší, okraje rohových tlačítek jsou oříznuté");
        w("sk", "Celý obraz", "Na celý ciferník", "Vidno všetko, obraz je menší", "Väčší obraz, rohy sú orezané", "Celá šírka", "O niečo väčší, okraje rohových tlačidiel sú orezané");
        w("hu", "Teljes kép", "Teljes számlap", "Minden látszik, kisebb kép", "Nagyobb kép, levágott sarkok", "Teljes szélesség", "Kicsit nagyobb, a sarokgombok széle levágva");
        w("ro", "Imagine întreagă", "Tot cadranul", "Se vede tot, imagine mai mică", "Imagine mai mare, colțuri tăiate", "Lățime completă", "Puțin mai mare, marginile butoanelor din colțuri tăiate");
        w("sv", "Hela bilden", "Hela urtavlan", "Allt syns, mindre bild", "Större bild, hörnen beskärs", "Full bredd", "Lite större, hörnknapparnas kanter beskärs");
        w("da", "Hele billedet", "Hele urskiven", "Alt er synligt, mindre billede", "Større billede, hjørnerne skæres af", "Fuld bredde", "Lidt større, kanterne på hjørneknapperne skæres af");
        w("nb", "Hele bildet", "Hele urskiven", "Alt er synlig, mindre bilde", "Større bilde, hjørnene kuttes", "Full bredde", "Litt større, kantene på hjørneknappene kuttes");
        w("fi", "Koko kuva", "Koko kellotaulu", "Kaikki näkyy, kuva on pienempi", "Suurempi kuva, kulmat leikkautuvat", "Koko leveys", "Hieman suurempi, kulmapainikkeiden reunat leikkautuvat");
        w("el", "Ολόκληρη εικόνα", "Όλο το καντράν", "Φαίνονται όλα, μικρότερη εικόνα", "Μεγαλύτερη εικόνα, κομμένες γωνίες", "Πλήρες πλάτος", "Λίγο μεγαλύτερη, κομμένες άκρες στα κουμπιά των γωνιών");
        w("bg", "Цялата картина", "На целия циферблат", "Вижда се всичко, картината е по-малка", "По-голяма картина, ъглите са отрязани", "Пълна ширина", "Малко по-голяма, краищата на ъгловите бутони са отрязани");
        w("sr", "Цела слика", "Цео бројчаник", "Све се види, слика је мања", "Већа слика, углови су одсечени", "Пуна ширина", "Мало већа, ивице дугмади у угловима су одсечене");
        w("hr", "Cijela slika", "Cijeli brojčanik", "Vidi se sve, slika je manja", "Veća slika, kutovi su odrezani", "Puna širina", "Malo veća, rubovi gumba u kutovima su odrezani");
    }

    private TekstyObraz() {}

    private static String t(int i) {
        String[] s = Gra.jezyk == null ? null : M.get(Gra.jezyk);
        if (s == null) s = M.get("en");
        return s[i];
    }

    static String nazwa(int tryb) {
        if (Ui.prawdziwyZegarek) return t(tryb == 2 ? 4 : tryb);
        return Teksty.t(Gra.jezyk, tryb == 1 ? "full" : "classic");
    }

    static String opis(int tryb) {
        if (Ui.prawdziwyZegarek) return t(tryb == 2 ? 5 : 2 + tryb);
        return Teksty.t(Gra.jezyk, tryb == 1 ? "full_desc" : "classic_desc");
    }
}
