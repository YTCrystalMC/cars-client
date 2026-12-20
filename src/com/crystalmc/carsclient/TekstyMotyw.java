package com.crystalmc.carsclient;

import java.util.HashMap;

/** Motywy miasta w 32 jezykach (brakujacy jezyk - po angielsku). Nazwy 1.1.0g skladane z czesci. */
final class TekstyMotyw {
    // 0 tytul, 1 kiedy dziala, 2 Zwykle, 3 Boze Narodzenie, 4 Chinski Nowy Rok, 5 Snieg, 6 Noc,
    // 7 Automatyczny, 8 teraz, 9 noc (male), 10 Bez sniegu, 11 domyslny (male)
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == 12) M.put(kod, s);
    }

    static {
        w("en", "Town theme", "applies when the game starts", "Default", "Christmas", "Chinese New Year", "Snow", "Night", "Automatic", "now", "night", "No snow", "default");
        w("pl", "Motyw miasta", "zmieni się po uruchomieniu gry", "Zwykłe", "Boże Narodzenie", "Chiński Nowy Rok", "Śnieg", "Noc", "Automatyczny", "teraz", "noc", "Bez śniegu", "domyślny");
        w("ru", "Тема города", "применится при запуске игры", "Обычная", "Рождество", "Китайский Новый год", "Снег", "Ночь", "Автоматически", "сейчас", "ночь", "Без снега", "по умолчанию");
        w("uk", "Тема міста", "застосується під час запуску гри", "Звичайна", "Різдво", "Китайський Новий рік", "Сніг", "Ніч", "Автоматично", "зараз", "ніч", "Без снігу", "за замовчуванням");
        w("de", "Stadt-Design", "wird beim Spielstart übernommen", "Standard", "Weihnachten", "Chinesisches Neujahr", "Schnee", "Nacht", "Automatisch", "jetzt", "Nacht", "Ohne Schnee", "Standard");
        w("fr", "Thème de la ville", "appliqué au lancement du jeu", "Normal", "Noël", "Nouvel An chinois", "Neige", "Nuit", "Automatique", "maintenant", "nuit", "Sans neige", "par défaut");
        w("es", "Tema de la ciudad", "se aplica al iniciar el juego", "Normal", "Navidad", "Año Nuevo chino", "Nieve", "Noche", "Automático", "ahora", "noche", "Sin nieve", "predeterminado");
        w("it", "Tema della città", "si applica all'avvio del gioco", "Normale", "Natale", "Capodanno cinese", "Neve", "Notte", "Automatico", "ora", "notte", "Senza neve", "predefinito");
        w("pt", "Tema da cidade", "aplicado ao iniciar o jogo", "Padrão", "Natal", "Ano-Novo Chinês", "Neve", "Noite", "Automático", "agora", "noite", "Sem neve", "padrão");
        w("tr", "Şehir teması", "oyun başlatıldığında uygulanır", "Normal", "Noel", "Çin Yeni Yılı", "Kar", "Gece", "Otomatik", "şu an", "gece", "Karsız", "varsayılan");
        w("ja", "街のテーマ", "ゲーム起動時に適用されます", "通常", "クリスマス", "旧正月", "雪", "夜", "自動", "現在", "夜", "雪なし", "デフォルト");
        w("ko", "마을 테마", "게임을 시작할 때 적용됩니다", "기본", "크리스마스", "설날", "눈", "밤", "자동", "현재", "밤", "눈 없음", "기본값");
        w("zh-CN", "小镇主题", "将在游戏启动时生效", "普通", "圣诞节", "春节", "雪", "夜晚", "自动", "当前", "夜晚", "无雪", "默认");
        w("zh-TW", "小鎮主題", "將在遊戲啟動時生效", "一般", "聖誕節", "農曆新年", "雪", "夜晚", "自動", "目前", "夜晚", "無雪", "預設");
        w("ar", "سمة المدينة", "تُطبَّق عند تشغيل اللعبة", "عادي", "عيد الميلاد", "رأس السنة الصينية", "ثلج", "ليل", "تلقائي", "الآن", "ليل", "بدون ثلج", "افتراضي");
        w("hi", "शहर की थीम", "गेम शुरू होने पर लागू होगी", "सामान्य", "क्रिसमस", "चीनी नव वर्ष", "बर्फ़", "रात", "स्वचालित", "अभी", "रात", "बिना बर्फ़", "डिफ़ॉल्ट");
        w("id", "Tema kota", "diterapkan saat game dimulai", "Normal", "Natal", "Tahun Baru Imlek", "Salju", "Malam", "Otomatis", "sekarang", "malam", "Tanpa salju", "bawaan");
        w("vi", "Chủ đề thị trấn", "áp dụng khi khởi động trò chơi", "Bình thường", "Giáng sinh", "Tết Nguyên Đán", "Tuyết", "Đêm", "Tự động", "hiện tại", "đêm", "Không tuyết", "mặc định");
        w("th", "ธีมเมือง", "จะใช้เมื่อเริ่มเกม", "ปกติ", "คริสต์มาส", "ตรุษจีน", "หิมะ", "กลางคืน", "อัตโนมัติ", "ตอนนี้", "กลางคืน", "ไม่มีหิมะ", "ค่าเริ่มต้น");
        w("nl", "Stadsthema", "wordt toegepast bij het starten van het spel", "Standaard", "Kerstmis", "Chinees Nieuwjaar", "Sneeuw", "Nacht", "Automatisch", "nu", "nacht", "Zonder sneeuw", "standaard");
        w("cs", "Motiv města", "projeví se po spuštění hry", "Běžný", "Vánoce", "Čínský Nový rok", "Sníh", "Noc", "Automatický", "teď", "noc", "Bez sněhu", "výchozí");
        w("sk", "Motív mesta", "prejaví sa po spustení hry", "Bežný", "Vianoce", "Čínsky Nový rok", "Sneh", "Noc", "Automatický", "teraz", "noc", "Bez snehu", "predvolený");
        w("hu", "Város témája", "a játék indításakor lép életbe", "Normál", "Karácsony", "Kínai újév", "Hó", "Éjszaka", "Automatikus", "most", "éjszaka", "Hó nélkül", "alapértelmezett");
        w("ro", "Tema orașului", "se aplică la pornirea jocului", "Normală", "Crăciun", "Anul Nou Chinezesc", "Zăpadă", "Noapte", "Automată", "acum", "noapte", "Fără zăpadă", "implicită");
        w("sv", "Stadstema", "används när spelet startar", "Vanligt", "Jul", "Kinesiskt nyår", "Snö", "Natt", "Automatiskt", "nu", "natt", "Utan snö", "standard");
        w("da", "Bytema", "anvendes, når spillet starter", "Normal", "Jul", "Kinesisk nytår", "Sne", "Nat", "Automatisk", "nu", "nat", "Uden sne", "standard");
        w("nb", "Bytema", "brukes når spillet starter", "Vanlig", "Jul", "Kinesisk nyttår", "Snø", "Natt", "Automatisk", "nå", "natt", "Uten snø", "standard");
        w("fi", "Kaupungin teema", "otetaan käyttöön, kun peli käynnistyy", "Tavallinen", "Joulu", "Kiinalainen uusivuosi", "Lumi", "Yö", "Automaattinen", "nyt", "yö", "Ilman lunta", "oletus");
        w("el", "Θέμα πόλης", "εφαρμόζεται κατά την έναρξη του παιχνιδιού", "Κανονικό", "Χριστούγεννα", "Κινεζική Πρωτοχρονιά", "Χιόνι", "Νύχτα", "Αυτόματο", "τώρα", "νύχτα", "Χωρίς χιόνι", "προεπιλογή");
        w("bg", "Тема на града", "прилага се при стартиране на играта", "Обикновена", "Коледа", "Китайска Нова година", "Сняг", "Нощ", "Автоматично", "сега", "нощ", "Без сняг", "по подразбиране");
        w("sr", "Тема града", "примењује се при покретању игре", "Обична", "Божић", "Кинеска Нова година", "Снег", "Ноћ", "Аутоматски", "сада", "ноћ", "Без снега", "подразумевано");
        w("hr", "Tema grada", "primjenjuje se pri pokretanju igre", "Obična", "Božić", "Kineska Nova godina", "Snijeg", "Noć", "Automatski", "sada", "noć", "Bez snijega", "zadano");
    }

    private TekstyMotyw() {}

    private static boolean g110() {
        return Gra.P110.equals(Gra.PAKIET);
    }

    private static String[] j() {
        String[] s = Gra.jezyk == null ? null : M.get(Gra.jezyk);
        return s != null ? s : M.get("en");
    }

    private static String plus(String a, String b) {
        return a + " + " + b;
    }

    static int ile() {
        return 6;   // 1.3.4d: 0-5 (Zwykle..Noc); 1.1.0g: 0-5 jak w wersja_1.1.0/motywy/lista.txt
    }

    /** 0 = tytul, 1 = "zmieni sie po uruchomieniu gry" */
    static String t(int i) {
        return j()[i];
    }

    /** np. "Automatyczny (teraz: Boze Narodzenie, noc)" */
    private static String auto() {
        String[] s = j();
        if (Gra.motywAuto < 0) return s[7];
        return s[7] + " (" + s[8] + ": " + nazwa(Gra.motywAuto) + (Gra.motywAutoNoc ? ", " + s[9] : "") + ")";
    }

    static String nazwa(int motyw) {
        if (motyw == Gra.MOTYW_AUTO) return auto();
        String[] s = j();
        int i = motyw >= 0 && motyw < ile() ? motyw : 0;
        if (g110()) {
            switch (i) {
                case 0: return plus(s[5], s[4]);
                case 1: return s[10];
                case 2: return plus(s[10], s[3]);
                case 3: return plus(s[10], s[4]);
                case 4: return s[5];
                default: return plus(s[5], s[3]) + " (" + s[11] + ")";
            }
        }
        switch (i) {
            case 0: return s[2];
            case 1: return s[3];
            case 2: return s[4];
            case 3: return plus(s[3], s[4]);
            case 4: return s[5];
            default: return s[6];
        }
    }
}
