package com.crystalmc.carsclient;

import java.util.HashMap;

/** Tryb grafiki (19.12.2026): teksty w 32 jezykach Clienta. */
final class TekstyGrafika {
    // 0 tytul, 1 Wydajnosc, 2 Normalna, 3 opis wydajnosci, 4 opis normalnej
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == 5) M.put(kod, s);
    }

    static {
        w("en", "Graphics", "Performance", "Normal", "Fewer cars in town – more FPS (recommended for 64-bit)", "As in the original game");
        w("pl", "Grafika", "Wydajność", "Normalna", "Mniej aut w mieście – więcej klatek (polecane dla 64-bit)", "Jak w oryginalnej grze");
        w("ru", "Графика", "Производительность", "Обычная", "Меньше машин в городе – больше FPS (рекомендуется для 64-бит)", "Как в оригинальной игре");
        w("uk", "Графіка", "Продуктивність", "Звичайна", "Менше машин у місті – більше FPS (рекомендовано для 64-біт)", "Як в оригінальній грі");
        w("de", "Grafik", "Leistung", "Normal", "Weniger Autos in der Stadt – mehr FPS (empfohlen für 64-Bit)", "Wie im Originalspiel");
        w("fr", "Graphismes", "Performances", "Normal", "Moins de voitures en ville – plus d'IPS (conseillé en 64 bits)", "Comme dans le jeu d'origine");
        w("es", "Gráficos", "Rendimiento", "Normal", "Menos coches en la ciudad – más FPS (recomendado para 64 bits)", "Como en el juego original");
        w("it", "Grafica", "Prestazioni", "Normale", "Meno auto in città – più FPS (consigliato per 64 bit)", "Come nel gioco originale");
        w("pt", "Gráficos", "Desempenho", "Normal", "Menos carros na cidade – mais FPS (recomendado para 64 bits)", "Como no jogo original");
        w("tr", "Grafik", "Performans", "Normal", "Şehirde daha az araba – daha fazla FPS (64 bit için önerilir)", "Orijinal oyundaki gibi");
        w("ja", "グラフィック", "パフォーマンス", "標準", "街の車を減らす – FPS向上（64ビット推奨）", "オリジナルのゲームと同じ");
        w("ko", "그래픽", "성능", "보통", "마을의 자동차 감소 – FPS 향상 (64비트 권장)", "원래 게임과 동일");
        w("zh-CN", "画面", "性能", "标准", "减少小镇车辆 – 帧率更高（推荐 64 位）", "与原版游戏相同");
        w("zh-TW", "畫面", "效能", "標準", "減少小鎮車輛 – 幀率更高（建議 64 位元）", "與原版遊戲相同");
        w("ar", "الرسومات", "الأداء", "عادي", "سيارات أقل في المدينة – إطارات أكثر (مُستحسن لـ 64 بت)", "كما في اللعبة الأصلية");
        w("hi", "ग्राफ़िक्स", "परफ़ॉर्मेंस", "सामान्य", "शहर में कम कारें – ज़्यादा FPS (64-बिट के लिए सुझाया गया)", "मूल गेम जैसा");
        w("id", "Grafis", "Performa", "Normal", "Lebih sedikit mobil di kota – FPS lebih tinggi (disarankan untuk 64-bit)", "Seperti game aslinya");
        w("vi", "Đồ họa", "Hiệu năng", "Bình thường", "Ít xe trong thị trấn – FPS cao hơn (khuyên dùng cho 64-bit)", "Như trò chơi gốc");
        w("th", "กราฟิก", "ประสิทธิภาพ", "ปกติ", "รถในเมืองน้อยลง – FPS สูงขึ้น (แนะนำสำหรับ 64 บิต)", "เหมือนเกมต้นฉบับ");
        w("nl", "Graphics", "Prestaties", "Normaal", "Minder auto's in de stad – meer FPS (aanbevolen voor 64-bit)", "Zoals in het originele spel");
        w("cs", "Grafika", "Výkon", "Normální", "Méně aut ve městě – více snímků (doporučeno pro 64 bitů)", "Jako v původní hře");
        w("sk", "Grafika", "Výkon", "Normálna", "Menej áut v meste – viac snímok (odporúčané pre 64 bitov)", "Ako v pôvodnej hre");
        w("hu", "Grafika", "Teljesítmény", "Normál", "Kevesebb autó a városban – több FPS (64 biteshez ajánlott)", "Mint az eredeti játékban");
        w("ro", "Grafică", "Performanță", "Normală", "Mai puține mașini în oraș – mai multe FPS (recomandat pentru 64 de biți)", "Ca în jocul original");
        w("sv", "Grafik", "Prestanda", "Normal", "Färre bilar i staden – fler FPS (rekommenderas för 64-bitars)", "Som i originalspelet");
        w("da", "Grafik", "Ydeevne", "Normal", "Færre biler i byen – flere FPS (anbefales til 64-bit)", "Som i det originale spil");
        w("nb", "Grafikk", "Ytelse", "Normal", "Færre biler i byen – flere FPS (anbefales for 64-bit)", "Som i originalspillet");
        w("fi", "Grafiikka", "Suorituskyky", "Normaali", "Vähemmän autoja kaupungissa – enemmän FPS:ää (suositellaan 64-bittiselle)", "Kuten alkuperäisessä pelissä");
        w("el", "Γραφικά", "Επιδόσεις", "Κανονικά", "Λιγότερα αυτοκίνητα στην πόλη – περισσότερα FPS (προτείνεται για 64-bit)", "Όπως στο αρχικό παιχνίδι");
        w("bg", "Графика", "Производителност", "Нормална", "По-малко коли в града – повече FPS (препоръчва се за 64-битова)", "Както в оригиналната игра");
        w("sr", "Графика", "Перформансе", "Нормална", "Мање аутомобила у граду – више FPS (препоручено за 64-битну)", "Као у оригиналној игри");
        w("hr", "Grafika", "Performanse", "Normalna", "Manje automobila u gradu – više FPS-a (preporučeno za 64-bitnu)", "Kao u originalnoj igri");
    }

    private TekstyGrafika() {}

    static String t(int i) {
        String[] s = Gra.jezyk == null ? null : M.get(Gra.jezyk);
        if (s == null) s = M.get("en");
        return s[i];
    }

    /** Nazwa trybu 0 normalna, 1 wydajnosc. */
    static String nazwa(int tryb) {
        return t(tryb == 1 ? 1 : 2);
    }

    static String opis(int tryb) {
        return t(tryb == 1 ? 3 : 4);
    }
}
