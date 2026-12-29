package com.crystalmc.carsclient;

import java.util.HashMap;

/** Motywy miasta w 32 jezykach (brakujacy jezyk - po angielsku). Nazwy 1.1.0g skladane z czesci. */
final class TekstyMotyw {
    // 0 tytul, 1 kiedy dziala, 2 Zwykle, 3 Boze Narodzenie, 4 Chinski Nowy Rok, 5 Snieg, 6 Noc,
    // 7 Automatyczny, 8 teraz, 9 noc (male), 10 Bez sniegu, 11 domyslny (male), 12 Topniejacy snieg (z 1.2.2b),
    // 13 Neon (jasniejsza noc), 14 Neon w dzien
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == 15) M.put(kod, s);
    }

    static {
        w("en", "Town theme", "applies when the game starts", "Default", "Christmas", "Chinese New Year", "Snow", "Night", "Automatic", "now", "night", "No snow", "default", "Melting snow", "Neon", "Neon by day");
        w("pl", "Motyw miasta", "zmieni się po uruchomieniu gry", "Zwykłe", "Boże Narodzenie", "Chiński Nowy Rok", "Śnieg", "Noc", "Automatyczny", "teraz", "noc", "Bez śniegu", "domyślny", "Topniejący śnieg", "Neon", "Neon w dzień");
        w("ru", "Тема города", "применится при запуске игры", "Обычная", "Рождество", "Китайский Новый год", "Снег", "Ночь", "Автоматически", "сейчас", "ночь", "Без снега", "по умолчанию", "Тающий снег", "Неон", "Неон днём");
        w("uk", "Тема міста", "застосується під час запуску гри", "Звичайна", "Різдво", "Китайський Новий рік", "Сніг", "Ніч", "Автоматично", "зараз", "ніч", "Без снігу", "за замовчуванням", "Танучий сніг", "Неон", "Неон удень");
        w("de", "Stadt-Design", "wird beim Spielstart übernommen", "Standard", "Weihnachten", "Chinesisches Neujahr", "Schnee", "Nacht", "Automatisch", "jetzt", "Nacht", "Ohne Schnee", "Standard", "Schmelzender Schnee", "Neon", "Neon am Tag");
        w("fr", "Thème de la ville", "appliqué au lancement du jeu", "Normal", "Noël", "Nouvel An chinois", "Neige", "Nuit", "Automatique", "maintenant", "nuit", "Sans neige", "par défaut", "Neige fondante", "Néon", "Néon de jour");
        w("es", "Tema de la ciudad", "se aplica al iniciar el juego", "Normal", "Navidad", "Año Nuevo chino", "Nieve", "Noche", "Automático", "ahora", "noche", "Sin nieve", "predeterminado", "Nieve derritiéndose", "Neón", "Neón de día");
        w("it", "Tema della città", "si applica all'avvio del gioco", "Normale", "Natale", "Capodanno cinese", "Neve", "Notte", "Automatico", "ora", "notte", "Senza neve", "predefinito", "Neve che si scioglie", "Neon", "Neon di giorno");
        w("pt", "Tema da cidade", "aplicado ao iniciar o jogo", "Padrão", "Natal", "Ano-Novo Chinês", "Neve", "Noite", "Automático", "agora", "noite", "Sem neve", "padrão", "Neve derretendo", "Néon", "Néon de dia");
        w("tr", "Şehir teması", "oyun başlatıldığında uygulanır", "Normal", "Noel", "Çin Yeni Yılı", "Kar", "Gece", "Otomatik", "şu an", "gece", "Karsız", "varsayılan", "Eriyen kar", "Neon", "Gündüz neon");
        w("ja", "街のテーマ", "ゲーム起動時に適用されます", "通常", "クリスマス", "旧正月", "雪", "夜", "自動", "現在", "夜", "雪なし", "デフォルト", "雪解け", "ネオン", "ネオン（昼）");
        w("ko", "마을 테마", "게임을 시작할 때 적용됩니다", "기본", "크리스마스", "설날", "눈", "밤", "자동", "현재", "밤", "눈 없음", "기본값", "녹는 눈", "네온", "네온 (낮)");
        w("zh-CN", "小镇主题", "将在游戏启动时生效", "普通", "圣诞节", "春节", "雪", "夜晚", "自动", "当前", "夜晚", "无雪", "默认", "融雪", "霓虹", "霓虹（白天）");
        w("zh-TW", "小鎮主題", "將在遊戲啟動時生效", "一般", "聖誕節", "農曆新年", "雪", "夜晚", "自動", "目前", "夜晚", "無雪", "預設", "融雪", "霓虹", "霓虹（白天）");
        w("ar", "سمة المدينة", "تُطبَّق عند تشغيل اللعبة", "عادي", "عيد الميلاد", "رأس السنة الصينية", "ثلج", "ليل", "تلقائي", "الآن", "ليل", "بدون ثلج", "افتراضي", "ثلج ذائب", "نيون", "نيون نهارًا");
        w("hi", "शहर की थीम", "गेम शुरू होने पर लागू होगी", "सामान्य", "क्रिसमस", "चीनी नव वर्ष", "बर्फ़", "रात", "स्वचालित", "अभी", "रात", "बिना बर्फ़", "डिफ़ॉल्ट", "पिघलती बर्फ़", "नियॉन", "दिन में नियॉन");
        w("id", "Tema kota", "diterapkan saat game dimulai", "Normal", "Natal", "Tahun Baru Imlek", "Salju", "Malam", "Otomatis", "sekarang", "malam", "Tanpa salju", "bawaan", "Salju mencair", "Neon", "Neon siang hari");
        w("vi", "Chủ đề thị trấn", "áp dụng khi khởi động trò chơi", "Bình thường", "Giáng sinh", "Tết Nguyên Đán", "Tuyết", "Đêm", "Tự động", "hiện tại", "đêm", "Không tuyết", "mặc định", "Tuyết tan", "Neon", "Neon ban ngày");
        w("th", "ธีมเมือง", "จะใช้เมื่อเริ่มเกม", "ปกติ", "คริสต์มาส", "ตรุษจีน", "หิมะ", "กลางคืน", "อัตโนมัติ", "ตอนนี้", "กลางคืน", "ไม่มีหิมะ", "ค่าเริ่มต้น", "หิมะละลาย", "นีออน", "นีออนตอนกลางวัน");
        w("nl", "Stadsthema", "wordt toegepast bij het starten van het spel", "Standaard", "Kerstmis", "Chinees Nieuwjaar", "Sneeuw", "Nacht", "Automatisch", "nu", "nacht", "Zonder sneeuw", "standaard", "Smeltende sneeuw", "Neon", "Neon overdag");
        w("cs", "Motiv města", "projeví se po spuštění hry", "Běžný", "Vánoce", "Čínský Nový rok", "Sníh", "Noc", "Automatický", "teď", "noc", "Bez sněhu", "výchozí", "Tající sníh", "Neon", "Neon ve dne");
        w("sk", "Motív mesta", "prejaví sa po spustení hry", "Bežný", "Vianoce", "Čínsky Nový rok", "Sneh", "Noc", "Automatický", "teraz", "noc", "Bez snehu", "predvolený", "Topiaci sa sneh", "Neon", "Neon cez deň");
        w("hu", "Város témája", "a játék indításakor lép életbe", "Normál", "Karácsony", "Kínai újév", "Hó", "Éjszaka", "Automatikus", "most", "éjszaka", "Hó nélkül", "alapértelmezett", "Olvadó hó", "Neon", "Neon nappal");
        w("ro", "Tema orașului", "se aplică la pornirea jocului", "Normală", "Crăciun", "Anul Nou Chinezesc", "Zăpadă", "Noapte", "Automată", "acum", "noapte", "Fără zăpadă", "implicită", "Zăpadă care se topește", "Neon", "Neon ziua");
        w("sv", "Stadstema", "används när spelet startar", "Vanligt", "Jul", "Kinesiskt nyår", "Snö", "Natt", "Automatiskt", "nu", "natt", "Utan snö", "standard", "Smältande snö", "Neon", "Neon på dagen");
        w("da", "Bytema", "anvendes, når spillet starter", "Normal", "Jul", "Kinesisk nytår", "Sne", "Nat", "Automatisk", "nu", "nat", "Uden sne", "standard", "Smeltende sne", "Neon", "Neon om dagen");
        w("nb", "Bytema", "brukes når spillet starter", "Vanlig", "Jul", "Kinesisk nyttår", "Snø", "Natt", "Automatisk", "nå", "natt", "Uten snø", "standard", "Smeltende snø", "Neon", "Neon om dagen");
        w("fi", "Kaupungin teema", "otetaan käyttöön, kun peli käynnistyy", "Tavallinen", "Joulu", "Kiinalainen uusivuosi", "Lumi", "Yö", "Automaattinen", "nyt", "yö", "Ilman lunta", "oletus", "Sulava lumi", "Neon", "Neon päivällä");
        w("el", "Θέμα πόλης", "εφαρμόζεται κατά την έναρξη του παιχνιδιού", "Κανονικό", "Χριστούγεννα", "Κινεζική Πρωτοχρονιά", "Χιόνι", "Νύχτα", "Αυτόματο", "τώρα", "νύχτα", "Χωρίς χιόνι", "προεπιλογή", "Χιόνι που λιώνει", "Νέον", "Νέον την ημέρα");
        w("bg", "Тема на града", "прилага се при стартиране на играта", "Обикновена", "Коледа", "Китайска Нова година", "Сняг", "Нощ", "Автоматично", "сега", "нощ", "Без сняг", "по подразбиране", "Топящ се сняг", "Неон", "Неон през деня");
        w("sr", "Тема града", "примењује се при покретању игре", "Обична", "Божић", "Кинеска Нова година", "Снег", "Ноћ", "Аутоматски", "сада", "ноћ", "Без снега", "подразумевано", "Снег који се топи", "Неон", "Неон дању");
        w("hr", "Tema grada", "primjenjuje se pri pokretanju igre", "Obična", "Božić", "Kineska Nova godina", "Snijeg", "Noć", "Automatski", "sada", "noć", "Bez snijega", "zadano", "Snijeg koji se topi", "Neon", "Neon danju");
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
        return Gra.motywyIle;   // mowi gra (starsze bez motywu 6 = topniejacy snieg)
    }

    /** Numery do listy wyboru. W 1.1.0g i 1.2.2b bez nr 2 (swieta bez sniegu - choinki na trawie, usuniete 22.12.2026). */
    static int[] lista(boolean auto) {
        boolean bez2 = g110() || Gra.P122.equals(Gra.PAKIET);
        int[] w = new int[ile() - (bez2 ? 1 : 0) + (auto ? 1 : 0)];
        int k = 0;
        if (auto) w[k++] = Gra.MOTYW_AUTO;
        for (int i = 0; i < ile(); i++) if (!(bez2 && i == 2)) w[k++] = i;
        if (ile() > 7) for (int i = 0; i < w.length; i++) if (w[i] == 5 || w[i] == 6) w[i] = 11 - w[i];   // Noc obok Neonow
        return w;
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
                case 6: return s[12];
                default: return plus(s[5], s[3]) + " (" + s[11] + ")";
            }
        }
        if (Gra.P122.equals(Gra.PAKIET)) {      // wersja_1.2.2/zrob_motywy_122.py
            switch (i) {
                case 1: return s[10];
                case 2: return plus(s[10], s[3]);
                case 3: return plus(s[10], s[4]);
                case 4: return s[5];
                case 5: return plus(s[5], s[3]);
                case 6: return plus(s[5], s[4]);
                default: return s[12] + " (" + s[11] + ")";
            }
        }
        if (Gra.P101.equals(Gra.PAKIET)) {      // wersja_1.0.1/zrob_motywy_101.py
            switch (i) {
                case 1: return plus(s[5], s[3]);
                case 2: return plus(s[5], s[4]);
                case 3: return plus(s[10], s[4]);
                case 4: return s[5];
                case 5: return s[6];      // tylko recznie, Automatyczny w 1.0.1g nie ma nocy
                case 6: return s[12];
                case 7: return s[13];
                case 8: return s[14];
                default: return s[2];
            }
        }
        switch (i) {
            case 0: return s[2];
            case 1: return s[3];
            case 2: return s[4];
            case 3: return plus(s[3], s[4]);
            case 4: return s[5];
            case 6: return s[12];
            case 7: return s[13];
            case 8: return s[14];
            default: return s[6];
        }
    }
}
