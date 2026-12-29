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
        w("en", "Graphics", "Performance", "Normal", "Smoother town and races – fewer cars in town", "As in the original game");
        w("pl", "Grafika", "Wydajność", "Normalna", "Płynniejsze miasto i wyścigi – mniej aut w mieście", "Jak w oryginalnej grze");
        w("ru", "Графика", "Производительность", "Обычная", "Плавнее город и гонки – меньше машин в городе", "Как в оригинальной игре");
        w("uk", "Графіка", "Продуктивність", "Звичайна", "Плавніші місто й перегони – менше машин у місті", "Як в оригінальній грі");
        w("de", "Grafik", "Leistung", "Normal", "Flüssigere Stadt und Rennen – weniger Autos in der Stadt", "Wie im Originalspiel");
        w("fr", "Graphismes", "Performances", "Normal", "Ville et courses plus fluides – moins de voitures en ville", "Comme dans le jeu d'origine");
        w("es", "Gráficos", "Rendimiento", "Normal", "Ciudad y carreras más fluidas – menos coches en la ciudad", "Como en el juego original");
        w("it", "Grafica", "Prestazioni", "Normale", "Città e gare più fluide – meno auto in città", "Come nel gioco originale");
        w("pt", "Gráficos", "Desempenho", "Normal", "Cidade e corridas mais fluidas – menos carros na cidade", "Como no jogo original");
        w("tr", "Grafik", "Performans", "Normal", "Daha akıcı şehir ve yarışlar – şehirde daha az araba", "Orijinal oyundaki gibi");
        w("ja", "グラフィック", "パフォーマンス", "標準", "街もレースもなめらかに – 街の車は少なめ", "オリジナルのゲームと同じ");
        w("ko", "그래픽", "성능", "보통", "마을과 레이스가 더 부드럽게 – 마을의 자동차 감소", "원래 게임과 동일");
        w("zh-CN", "画面", "性能", "标准", "小镇和比赛更流畅 – 小镇车辆更少", "与原版游戏相同");
        w("zh-TW", "畫面", "效能", "標準", "小鎮和比賽更流暢 – 小鎮車輛更少", "與原版遊戲相同");
        w("ar", "الرسومات", "الأداء", "عادي", "مدينة وسباقات أكثر سلاسة – سيارات أقل في المدينة", "كما في اللعبة الأصلية");
        w("hi", "ग्राफ़िक्स", "परफ़ॉर्मेंस", "सामान्य", "शहर और रेस ज़्यादा स्मूद – शहर में कम कारें", "मूल गेम जैसा");
        w("id", "Grafis", "Performa", "Normal", "Kota dan balapan lebih lancar – lebih sedikit mobil di kota", "Seperti game aslinya");
        w("vi", "Đồ họa", "Hiệu năng", "Bình thường", "Thị trấn và cuộc đua mượt hơn – ít xe trong thị trấn hơn", "Như trò chơi gốc");
        w("th", "กราฟิก", "ประสิทธิภาพ", "ปกติ", "เมืองและการแข่งลื่นขึ้น – รถในเมืองน้อยลง", "เหมือนเกมต้นฉบับ");
        w("nl", "Graphics", "Prestaties", "Normaal", "Soepelere stad en races – minder auto's in de stad", "Zoals in het originele spel");
        w("cs", "Grafika", "Výkon", "Normální", "Plynulejší město i závody – méně aut ve městě", "Jako v původní hře");
        w("sk", "Grafika", "Výkon", "Normálna", "Plynulejšie mesto aj preteky – menej áut v meste", "Ako v pôvodnej hre");
        w("hu", "Grafika", "Teljesítmény", "Normál", "Gördülékenyebb város és versenyek – kevesebb autó a városban", "Mint az eredeti játékban");
        w("ro", "Grafică", "Performanță", "Normală", "Oraș și curse mai fluide – mai puține mașini în oraș", "Ca în jocul original");
        w("sv", "Grafik", "Prestanda", "Normal", "Mjukare stad och lopp – färre bilar i staden", "Som i originalspelet");
        w("da", "Grafik", "Ydeevne", "Normal", "Mere flydende by og løb – færre biler i byen", "Som i det originale spil");
        w("nb", "Grafikk", "Ytelse", "Normal", "Jevnere by og løp – færre biler i byen", "Som i originalspillet");
        w("fi", "Grafiikka", "Suorituskyky", "Normaali", "Sulavampi kaupunki ja kisat – vähemmän autoja kaupungissa", "Kuten alkuperäisessä pelissä");
        w("el", "Γραφικά", "Επιδόσεις", "Κανονικά", "Πιο ομαλή πόλη και αγώνες – λιγότερα αυτοκίνητα στην πόλη", "Όπως στο αρχικό παιχνίδι");
        w("bg", "Графика", "Производителност", "Нормална", "По-плавни град и състезания – по-малко коли в града", "Както в оригиналната игра");
        w("sr", "Графика", "Перформансе", "Нормална", "Глађи град и трке – мање аутомобила у граду", "Као у оригиналној игри");
        w("hr", "Grafika", "Performanse", "Normalna", "Glađi grad i utrke – manje automobila u gradu", "Kao u originalnoj igri");
    }

    /** Przelacznik "Wszystkie auta w miescie": 0 nazwa, 1 opis. */
    private static final HashMap<String, String[]> A = new HashMap<>();

    static {
        A.put("en", new String[]{"All cars in town", "More chances for diamonds, but a less smooth town"});
        A.put("pl", new String[]{"Wszystkie auta w mieście", "Więcej okazji na diamenty, ale mniej płynne miasto"});
        A.put("ru", new String[]{"Все машины в городе", "Больше шансов на алмазы, но город менее плавный"});
        A.put("uk", new String[]{"Усі машини в місті", "Більше шансів на діаманти, але місто менш плавне"});
        A.put("de", new String[]{"Alle Autos in der Stadt", "Mehr Chancen auf Diamanten, aber die Stadt läuft weniger flüssig"});
        A.put("fr", new String[]{"Toutes les voitures en ville", "Plus de chances d'obtenir des diamants, mais une ville moins fluide"});
        A.put("es", new String[]{"Todos los coches en la ciudad", "Más posibilidades de diamantes, pero la ciudad va menos fluida"});
        A.put("it", new String[]{"Tutte le auto in città", "Più possibilità di diamanti, ma città meno fluida"});
        A.put("pt", new String[]{"Todos os carros na cidade", "Mais chances de diamantes, mas a cidade fica menos fluida"});
        A.put("tr", new String[]{"Şehirdeki tüm arabalar", "Daha çok elmas şansı, ama şehir daha az akıcı"});
        A.put("ja", new String[]{"街の車をすべて表示", "ダイヤのチャンスは増えますが、街のなめらかさは下がります"});
        A.put("ko", new String[]{"마을의 모든 자동차", "다이아몬드 기회가 늘지만 마을이 덜 부드러워집니다"});
        A.put("zh-CN", new String[]{"显示小镇所有车辆", "获得钻石的机会更多，但小镇流畅度降低"});
        A.put("zh-TW", new String[]{"顯示小鎮所有車輛", "獲得鑽石的機會更多，但小鎮流暢度降低"});
        A.put("ar", new String[]{"كل السيارات في المدينة", "فرص أكثر للحصول على الماس، لكن المدينة أقل سلاسة"});
        A.put("hi", new String[]{"शहर में सभी कारें", "हीरे मिलने के ज़्यादा मौके, लेकिन शहर कम स्मूद"});
        A.put("id", new String[]{"Semua mobil di kota", "Lebih banyak peluang berlian, tetapi kota kurang lancar"});
        A.put("vi", new String[]{"Tất cả xe trong thị trấn", "Nhiều cơ hội nhận kim cương hơn, nhưng thị trấn kém mượt hơn"});
        A.put("th", new String[]{"รถทั้งหมดในเมือง", "มีโอกาสได้เพชรมากขึ้น แต่เมืองลื่นน้อยลง"});
        A.put("nl", new String[]{"Alle auto's in de stad", "Meer kans op diamanten, maar een minder soepele stad"});
        A.put("cs", new String[]{"Všechna auta ve městě", "Více šancí na diamanty, ale méně plynulé město"});
        A.put("sk", new String[]{"Všetky autá v meste", "Viac šancí na diamanty, ale menej plynulé mesto"});
        A.put("hu", new String[]{"Minden autó a városban", "Több esély gyémántra, de kevésbé gördülékeny város"});
        A.put("ro", new String[]{"Toate mașinile în oraș", "Mai multe șanse la diamante, dar un oraș mai puțin fluid"});
        A.put("sv", new String[]{"Alla bilar i staden", "Fler chanser till diamanter, men en mindre mjuk stad"});
        A.put("da", new String[]{"Alle biler i byen", "Flere chancer for diamanter, men en mindre flydende by"});
        A.put("nb", new String[]{"Alle biler i byen", "Flere sjanser til diamanter, men en mindre jevn by"});
        A.put("fi", new String[]{"Kaikki autot kaupungissa", "Enemmän mahdollisuuksia timantteihin, mutta kaupunki on vähemmän sulava"});
        A.put("el", new String[]{"Όλα τα αυτοκίνητα στην πόλη", "Περισσότερες ευκαιρίες για διαμάντια, αλλά λιγότερο ομαλή πόλη"});
        A.put("bg", new String[]{"Всички коли в града", "Повече шансове за диаманти, но по-малко плавен град"});
        A.put("sr", new String[]{"Сви аутомобили у граду", "Више шанси за дијаманте, али мање гладак град"});
        A.put("hr", new String[]{"Svi automobili u gradu", "Više prilika za dijamante, ali manje gladak grad"});
    }

    static String auta(int i) {
        String[] s = Gra.jezyk == null ? null : A.get(Gra.jezyk);
        return (s == null ? A.get("en") : s)[i];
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
        String s = t(tryb == 1 ? 3 : 4);
        int i = tryb == 1 && Gra.auta && Gra.autaJest ? s.indexOf(" – ") : -1;     // "– mniej aut w miescie" przestaje byc prawda
        return i > 0 ? s.substring(0, i) : s;
    }
}
