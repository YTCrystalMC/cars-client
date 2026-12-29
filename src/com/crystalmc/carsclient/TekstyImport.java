package com.crystalmc.carsclient;

import java.util.HashMap;

/** Teksty okna "co wczytujesz i dokad" oraz nowych danych zapisu (czas gry, paliwo, pochodzenie) - 32 jezyki. */
final class TekstyImport {
    private TekstyImport() {}

    private static final String[] KLUCZE = {"inf_time", "inf_fuel", "inf_origin", "imp_what", "imp_to", "imp_now", "imp_other", "imp_unknown", "imp_btn"};
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == KLUCZE.length) M.put(kod, s);
    }

    static void dodaj() {
        w("en", "Play time", "Fuel", "Created on", "You are loading", "Into", "Current save (will be replaced):", "This save is from %1$s and you are loading it into %2$s.", "Unknown version", "Replace");
        w("pl", "Czas gry", "Paliwo", "Stworzony na", "Wczytujesz", "Do gry", "Obecny zapis (zostanie zastąpiony):", "Ten zapis jest z %1$s, a wczytujesz go do %2$s.", "Nieznana wersja", "Zastąp");
        w("ru", "Время в игре", "Топливо", "Создано на", "Вы загружаете", "В игру", "Текущее сохранение (будет заменено):", "Это сохранение из %1$s, а вы загружаете его в %2$s.", "Неизвестная версия", "Заменить");
        w("uk", "Час у грі", "Пальне", "Створено на", "Ви завантажуєте", "У гру", "Поточне збереження (буде замінено):", "Це збереження з %1$s, а ви завантажуєте його в %2$s.", "Невідома версія", "Замінити");
        w("de", "Spielzeit", "Benzin", "Erstellt auf", "Du lädst", "In das Spiel", "Aktueller Spielstand (wird ersetzt):", "Dieser Spielstand ist aus %1$s und wird in %2$s geladen.", "Unbekannte Version", "Ersetzen");
        w("fr", "Temps de jeu", "Carburant", "Créé sur", "Vous chargez", "Dans le jeu", "Sauvegarde actuelle (sera remplacée) :", "Cette sauvegarde vient de %1$s et vous la chargez dans %2$s.", "Version inconnue", "Remplacer");
        w("es", "Tiempo de juego", "Combustible", "Creada en", "Vas a cargar", "En el juego", "Partida actual (se reemplazará):", "Esta partida es de %1$s y la vas a cargar en %2$s.", "Versión desconocida", "Reemplazar");
        w("it", "Tempo di gioco", "Carburante", "Creato su", "Stai caricando", "Nel gioco", "Salvataggio attuale (verrà sostituito):", "Questo salvataggio è di %1$s e lo stai caricando in %2$s.", "Versione sconosciuta", "Sostituisci");
        w("pt", "Tempo de jogo", "Combustível", "Criado em", "Você está carregando", "No jogo", "Save atual (será substituído):", "Este save é do %1$s e você vai carregá-lo no %2$s.", "Versão desconhecida", "Substituir");
        w("tr", "Oynama süresi", "Yakıt", "Oluşturulduğu cihaz", "Yüklenen kayıt", "Yükleneceği oyun", "Mevcut kayıt (değiştirilecek):", "Bu kayıt %1$s sürümünden ve %2$s sürümüne yükleniyor.", "Bilinmeyen sürüm", "Değiştir");
        w("ja", "プレイ時間", "燃料", "作成した端末", "読み込むセーブ", "読み込み先", "現在のセーブ（置き換えられます）:", "このセーブは %1$s のものです。%2$s に読み込みます。", "不明なバージョン", "置き換える");
        w("ko", "플레이 시간", "연료", "처음 만든 기기", "불러올 저장 데이터", "대상 게임", "현재 저장 데이터(교체됨):", "이 저장 데이터는 %1$s의 것이며 %2$s에 불러옵니다.", "알 수 없는 버전", "교체");
        w("zh-CN", "游戏时间", "燃料", "创建设备", "要载入的存档", "载入到", "当前存档（将被替换）：", "此存档来自 %1$s，将载入到 %2$s。", "未知版本", "替换");
        w("zh-TW", "遊戲時間", "燃料", "建立裝置", "要載入的存檔", "載入到", "目前的存檔（將被取代）：", "此存檔來自 %1$s，將載入到 %2$s。", "未知版本", "取代");
        w("ar", "وقت اللعب", "الوقود", "أُنشئ على", "الحفظ الذي تحمّله", "إلى اللعبة", "الحفظ الحالي (سيتم استبداله):", "هذا الحفظ من %1$s وستحمّله في %2$s.", "إصدار غير معروف", "استبدال");
        w("hi", "खेलने का समय", "ईंधन", "इस पर बनाया गया", "आप लोड कर रहे हैं", "इस गेम में", "मौजूदा सेव (बदल दिया जाएगा):", "यह सेव %1$s का है और आप इसे %2$s में लोड कर रहे हैं।", "अज्ञात संस्करण", "बदलें");
        w("id", "Waktu bermain", "Bahan bakar", "Dibuat di", "Yang dimuat", "Ke game", "Simpanan saat ini (akan diganti):", "Simpanan ini dari %1$s dan akan dimuat ke %2$s.", "Versi tidak diketahui", "Ganti");
        w("vi", "Thời gian chơi", "Nhiên liệu", "Tạo trên", "Bạn đang tải", "Vào trò chơi", "Bản lưu hiện tại (sẽ bị thay thế):", "Bản lưu này từ %1$s và sẽ được tải vào %2$s.", "Phiên bản không rõ", "Thay thế");
        w("th", "เวลาเล่น", "เชื้อเพลิง", "สร้างบน", "กำลังโหลด", "ไปยังเกม", "เซฟปัจจุบัน (จะถูกแทนที่):", "เซฟนี้มาจาก %1$s และจะโหลดไปยัง %2$s", "ไม่ทราบเวอร์ชัน", "แทนที่");
        w("nl", "Speeltijd", "Brandstof", "Gemaakt op", "Je laadt", "In het spel", "Huidige save (wordt vervangen):", "Deze save komt uit %1$s en je laadt hem in %2$s.", "Onbekende versie", "Vervangen");
        w("cs", "Herní doba", "Palivo", "Vytvořeno na", "Načítáš", "Do hry", "Současná uložená hra (bude nahrazena):", "Tato uložená hra je z %1$s a načítáš ji do %2$s.", "Neznámá verze", "Nahradit");
        w("sk", "Herný čas", "Palivo", "Vytvorené na", "Načítavaš", "Do hry", "Súčasná uložená hra (bude nahradená):", "Táto uložená hra je z %1$s a načítavaš ju do %2$s.", "Neznáma verzia", "Nahradiť");
        w("hu", "Játékidő", "Üzemanyag", "Itt készült", "Ezt töltöd be", "Ebbe a játékba", "Jelenlegi mentés (felülíródik):", "Ez a mentés innen van: %1$s, és ide töltöd be: %2$s.", "Ismeretlen verzió", "Csere");
        w("ro", "Timp de joc", "Combustibil", "Creat pe", "Încarci", "În jocul", "Salvarea actuală (va fi înlocuită):", "Această salvare este din %1$s și o încarci în %2$s.", "Versiune necunoscută", "Înlocuiește");
        w("sv", "Speltid", "Bränsle", "Skapad på", "Du läser in", "Till spelet", "Nuvarande sparfil (ersätts):", "Den här sparfilen är från %1$s och läses in i %2$s.", "Okänd version", "Ersätt");
        w("da", "Spilletid", "Brændstof", "Oprettet på", "Du indlæser", "I spillet", "Nuværende gemte spil (erstattes):", "Dette gemte spil er fra %1$s og indlæses i %2$s.", "Ukendt version", "Erstat");
        w("nb", "Spilletid", "Drivstoff", "Opprettet på", "Du laster inn", "Til spillet", "Nåværende lagring (erstattes):", "Denne lagringen er fra %1$s og lastes inn i %2$s.", "Ukjent versjon", "Erstatt");
        w("fi", "Peliaika", "Polttoaine", "Luotu laitteella", "Ladattava tallennus", "Peliin", "Nykyinen tallennus (korvataan):", "Tämä tallennus on versiosta %1$s, ja se ladataan versioon %2$s.", "Tuntematon versio", "Korvaa");
        w("el", "Χρόνος παιχνιδιού", "Καύσιμα", "Δημιουργήθηκε στο", "Φορτώνεις", "Στο παιχνίδι", "Τρέχουσα αποθήκευση (θα αντικατασταθεί):", "Αυτή η αποθήκευση είναι από το %1$s και τη φορτώνεις στο %2$s.", "Άγνωστη έκδοση", "Αντικατάσταση");
        w("bg", "Време в играта", "Гориво", "Създаден на", "Зареждаш", "В играта", "Текущ запис (ще бъде заменен):", "Този запис е от %1$s, а го зареждаш в %2$s.", "Неизвестна версия", "Замени");
        w("sr", "Време играња", "Гориво", "Направљено на", "Учитаваш", "У игру", "Тренутна сачувана игра (биће замењена):", "Ова сачувана игра је из %1$s, а учитаваш је у %2$s.", "Непозната верзија", "Замени");
        w("hr", "Vrijeme igranja", "Gorivo", "Stvoreno na", "Učitavaš", "U igru", "Trenutačno spremljena igra (bit će zamijenjena):", "Ova spremljena igra je iz %1$s, a učitavaš je u %2$s.", "Nepoznata verzija", "Zamijeni");

        String[] en = M.get("en");
        for (int k = 0; k < KLUCZE.length; k++) {
            String[] baza = new String[10];
            for (int i = 0; i < 10; i++) {
                String[] s = M.get(Teksty.KODY[i]);
                baza[i] = s != null ? s[k] : en[k];
            }
            Teksty.d2(KLUCZE[k], baza);
        }
        for (int i = 10; i < Teksty.KODY.length; i++) {
            String[] s = M.get(Teksty.KODY[i]);
            if (s == null) continue;
            String[] kv = new String[KLUCZE.length * 2];
            for (int k = 0; k < KLUCZE.length; k++) {
                kv[k * 2] = KLUCZE[k];
                kv[k * 2 + 1] = s[k];
            }
            Teksty.j2(Teksty.KODY[i], kv);
        }
        M.clear();
    }
}
