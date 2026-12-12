package com.crystalmc.carsclient;

import java.util.HashMap;

/** Teksty folderow kopii i okna "Informacje o zapisie" - wszystkie 32 jezyki (dodatkowe: tlumaczenia maszynowe). */
final class TekstyInfo {
    private TekstyInfo() {}

    private static final String[] KLUCZE = {"info", "folder_new", "folder_name", "folder_move", "folder_rename", "folder_delete",
            "folder_delete_q", "folder_empty", "folder_count", "inf_version", "inf_date", "inf_races", "inf_wins", "inf_missions",
            "inf_buildings", "inf_nick", "inf_device", "inf_size", "inf_error", "inf_official"};
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == KLUCZE.length) M.put(kod, s);
    }

    static void dodaj() {
        w("en", "Save info", "New folder", "Folder name", "Move to folder", "Rename folder", "Delete folder",
                "Delete the folder “%s”?\nIts backups will be moved back to “My backups”.", "This folder is empty.", "Backups: %d",
                "Game version", "Date", "Races", "Races won", "Missions completed", "Buildings in town", "Nickname", "Phone", "Size",
                "The details of this save could not be read.", "Official game");
        w("pl", "Informacje o zapisie", "Nowy folder", "Nazwa folderu", "Przenieś do folderu", "Zmień nazwę folderu", "Usuń folder",
                "Usunąć folder „%s”?\nKopie z niego wrócą do „Moich kopii”.", "Ten folder jest pusty.", "Kopie: %d",
                "Wersja gry", "Data", "Wyścigi", "Wygrane wyścigi", "Ukończone misje", "Budynki w mieście", "Nick", "Telefon", "Rozmiar",
                "Nie udało się odczytać szczegółów tego zapisu.", "Oficjalna gra");
        w("ru", "Информация о сохранении", "Новая папка", "Название папки", "Переместить в папку", "Переименовать папку", "Удалить папку",
                "Удалить папку «%s»?\nКопии из неё вернутся в «Мои копии».", "Эта папка пуста.", "Копий: %d",
                "Версия игры", "Дата", "Гонки", "Выигранные гонки", "Выполненные задания", "Здания в городе", "Ник", "Телефон", "Размер",
                "Не удалось прочитать данные этого сохранения.", "Официальная игра");
        w("uk", "Інформація про збереження", "Нова папка", "Назва папки", "Перемістити в папку", "Перейменувати папку", "Видалити папку",
                "Видалити папку «%s»?\nКопії з неї повернуться до «Моїх копій».", "Ця папка порожня.", "Копій: %d",
                "Версія гри", "Дата", "Перегони", "Виграні перегони", "Виконані завдання", "Будівлі в місті", "Нік", "Телефон", "Розмір",
                "Не вдалося прочитати дані цього збереження.", "Офіційна гра");
        w("de", "Infos zum Spielstand", "Neuer Ordner", "Ordnername", "In Ordner verschieben", "Ordner umbenennen", "Ordner löschen",
                "Ordner „%s“ löschen?\nDie Sicherungen darin kommen zurück zu „Meine Sicherungen“.", "Dieser Ordner ist leer.", "Sicherungen: %d",
                "Spielversion", "Datum", "Rennen", "Gewonnene Rennen", "Abgeschlossene Missionen", "Gebäude in der Stadt", "Spitzname", "Handy", "Größe",
                "Die Details dieses Spielstands konnten nicht gelesen werden.", "Offizielles Spiel");
        w("fr", "Infos sur la sauvegarde", "Nouveau dossier", "Nom du dossier", "Déplacer vers un dossier", "Renommer le dossier", "Supprimer le dossier",
                "Supprimer le dossier « %s » ?\nSes sauvegardes reviendront dans « Mes sauvegardes ».", "Ce dossier est vide.", "Sauvegardes : %d",
                "Version du jeu", "Date", "Courses", "Courses gagnées", "Missions terminées", "Bâtiments en ville", "Pseudo", "Téléphone", "Taille",
                "Impossible de lire les détails de cette sauvegarde.", "Jeu officiel");
        w("es", "Información de la partida", "Nueva carpeta", "Nombre de la carpeta", "Mover a carpeta", "Cambiar nombre de la carpeta", "Eliminar carpeta",
                "¿Eliminar la carpeta «%s»?\nSus copias volverán a «Mis copias».", "Esta carpeta está vacía.", "Copias: %d",
                "Versión del juego", "Fecha", "Carreras", "Carreras ganadas", "Misiones completadas", "Edificios en la ciudad", "Apodo", "Teléfono", "Tamaño",
                "No se pudieron leer los detalles de esta partida.", "Juego oficial");
        w("it", "Info sul salvataggio", "Nuova cartella", "Nome della cartella", "Sposta nella cartella", "Rinomina cartella", "Elimina cartella",
                "Eliminare la cartella «%s»?\nI suoi backup torneranno in «I miei backup».", "Questa cartella è vuota.", "Backup: %d",
                "Versione del gioco", "Data", "Gare", "Gare vinte", "Missioni completate", "Edifici in città", "Nickname", "Telefono", "Dimensioni",
                "Impossibile leggere i dettagli di questo salvataggio.", "Gioco ufficiale");
        w("pt", "Informações do save", "Nova pasta", "Nome da pasta", "Mover para pasta", "Renomear pasta", "Excluir pasta",
                "Excluir a pasta “%s”?\nOs backups dela voltarão para “Meus backups”.", "Esta pasta está vazia.", "Backups: %d",
                "Versão do jogo", "Data", "Corridas", "Corridas vencidas", "Missões concluídas", "Construções na cidade", "Apelido", "Celular", "Tamanho",
                "Não foi possível ler os detalhes deste save.", "Jogo oficial");
        w("tr", "Kayıt bilgileri", "Yeni klasör", "Klasör adı", "Klasöre taşı", "Klasörü yeniden adlandır", "Klasörü sil",
                "“%s” klasörü silinsin mi?\nİçindeki yedekler “Yedeklerim”e geri taşınır.", "Bu klasör boş.", "Yedek: %d",
                "Oyun sürümü", "Tarih", "Yarışlar", "Kazanılan yarışlar", "Tamamlanan görevler", "Kasabadaki binalar", "Takma ad", "Telefon", "Boyut",
                "Bu kaydın ayrıntıları okunamadı.", "Resmî oyun");
        w("ja", "セーブの情報", "新しいフォルダ", "フォルダ名", "フォルダに移動", "フォルダ名を変更", "フォルダを削除",
                "フォルダ「%s」を削除しますか？\n中のバックアップは「マイバックアップ」に戻ります。", "このフォルダは空です。", "バックアップ: %d",
                "ゲームのバージョン", "日付", "レース", "勝ったレース", "達成したミッション", "町の建物", "ニックネーム", "スマホ", "サイズ",
                "このセーブの詳細を読み取れませんでした。", "公式ゲーム");
        w("ko", "저장 정보", "새 폴더", "폴더 이름", "폴더로 이동", "폴더 이름 변경", "폴더 삭제",
                "폴더 \"%s\"을(를) 삭제할까요?\n안에 있는 백업은 \"내 백업\"으로 돌아갑니다.", "이 폴더는 비어 있습니다.", "백업: %d",
                "게임 버전", "날짜", "레이스", "이긴 레이스", "완료한 미션", "마을 건물", "닉네임", "휴대폰", "크기",
                "이 저장의 세부 정보를 읽을 수 없습니다.", "공식 게임");
        w("zh-CN", "存档信息", "新建文件夹", "文件夹名称", "移动到文件夹", "重命名文件夹", "删除文件夹",
                "删除文件夹“%s”？\n其中的备份会移回“我的备份”。", "此文件夹为空。", "备份：%d",
                "游戏版本", "日期", "比赛", "获胜的比赛", "已完成任务", "城镇建筑", "昵称", "手机", "大小",
                "无法读取此存档的详细信息。", "官方游戏");
        w("zh-TW", "存檔資訊", "新增資料夾", "資料夾名稱", "移動到資料夾", "重新命名資料夾", "刪除資料夾",
                "刪除資料夾「%s」？\n其中的備份會移回「我的備份」。", "此資料夾是空的。", "備份：%d",
                "遊戲版本", "日期", "比賽", "獲勝的比賽", "已完成任務", "城鎮建築", "暱稱", "手機", "大小",
                "無法讀取此存檔的詳細資訊。", "官方遊戲");
        w("ar", "معلومات الحفظ", "مجلد جديد", "اسم المجلد", "نقل إلى مجلد", "إعادة تسمية المجلد", "حذف المجلد",
                "هل تريد حذف المجلد \"%s\"؟\nستعود نسخه الاحتياطية إلى \"نسخي الاحتياطية\".", "هذا المجلد فارغ.", "النسخ: %d",
                "إصدار اللعبة", "التاريخ", "السباقات", "السباقات التي فزت بها", "المهام المكتملة", "مباني المدينة", "الاسم المستعار", "الهاتف", "الحجم",
                "تعذّرت قراءة تفاصيل هذا الحفظ.", "اللعبة الرسمية");
        w("hi", "सेव की जानकारी", "नया फ़ोल्डर", "फ़ोल्डर का नाम", "फ़ोल्डर में ले जाएँ", "फ़ोल्डर का नाम बदलें", "फ़ोल्डर हटाएँ",
                "फ़ोल्डर “%s” हटाएँ?\nइसके बैकअप “मेरे बैकअप” में वापस आ जाएँगे।", "यह फ़ोल्डर खाली है।", "बैकअप: %d",
                "गेम का संस्करण", "तारीख", "रेस", "जीती हुई रेस", "पूरे किए मिशन", "शहर की इमारतें", "उपनाम", "फ़ोन", "आकार",
                "इस सेव का विवरण पढ़ा नहीं जा सका।", "आधिकारिक गेम");
        w("id", "Info simpanan", "Folder baru", "Nama folder", "Pindahkan ke folder", "Ganti nama folder", "Hapus folder",
                "Hapus folder “%s”?\nCadangannya akan dikembalikan ke “Cadangan saya”.", "Folder ini kosong.", "Cadangan: %d",
                "Versi game", "Tanggal", "Balapan", "Balapan dimenangkan", "Misi selesai", "Bangunan di kota", "Nama panggilan", "Ponsel", "Ukuran",
                "Detail simpanan ini tidak dapat dibaca.", "Game resmi");
        w("vi", "Thông tin bản lưu", "Thư mục mới", "Tên thư mục", "Chuyển vào thư mục", "Đổi tên thư mục", "Xóa thư mục",
                "Xóa thư mục “%s”?\nCác bản sao lưu sẽ được chuyển về “Bản sao lưu của tôi”.", "Thư mục này trống.", "Bản sao lưu: %d",
                "Phiên bản game", "Ngày", "Cuộc đua", "Cuộc đua thắng", "Nhiệm vụ hoàn thành", "Công trình trong thị trấn", "Biệt danh", "Điện thoại", "Kích thước",
                "Không đọc được chi tiết của bản lưu này.", "Game chính thức");
        w("th", "ข้อมูลเซฟ", "โฟลเดอร์ใหม่", "ชื่อโฟลเดอร์", "ย้ายไปยังโฟลเดอร์", "เปลี่ยนชื่อโฟลเดอร์", "ลบโฟลเดอร์",
                "ลบโฟลเดอร์ “%s” หรือไม่?\nข้อมูลสำรองจะถูกย้ายกลับไปที่รายการหลัก", "โฟลเดอร์นี้ว่างเปล่า", "ข้อมูลสำรอง: %d",
                "เวอร์ชันเกม", "วันที่", "การแข่งขัน", "การแข่งขันที่ชนะ", "ภารกิจที่สำเร็จ", "อาคารในเมือง", "ชื่อเล่น", "โทรศัพท์", "ขนาด",
                "ไม่สามารถอ่านรายละเอียดของเซฟนี้ได้", "เกมทางการ");
        w("nl", "Info over opslag", "Nieuwe map", "Mapnaam", "Verplaatsen naar map", "Map hernoemen", "Map verwijderen",
                "Map “%s” verwijderen?\nDe back-ups erin gaan terug naar “Mijn back-ups”.", "Deze map is leeg.", "Back-ups: %d",
                "Spelversie", "Datum", "Races", "Gewonnen races", "Voltooide missies", "Gebouwen in de stad", "Bijnaam", "Telefoon", "Grootte",
                "De details van deze opslag konden niet worden gelezen.", "Officieel spel");
        w("cs", "Informace o uložené hře", "Nová složka", "Název složky", "Přesunout do složky", "Přejmenovat složku", "Smazat složku",
                "Smazat složku „%s“?\nZálohy z ní se vrátí do „Mých záloh“.", "Tato složka je prázdná.", "Zálohy: %d",
                "Verze hry", "Datum", "Závody", "Vyhrané závody", "Splněné mise", "Budovy ve městě", "Přezdívka", "Telefon", "Velikost",
                "Podrobnosti této uložené hry se nepodařilo načíst.", "Oficiální hra");
        w("sk", "Informácie o uloženej hre", "Nový priečinok", "Názov priečinka", "Presunúť do priečinka", "Premenovať priečinok", "Odstrániť priečinok",
                "Odstrániť priečinok „%s“?\nZálohy z neho sa vrátia do „Mojich záloh“.", "Tento priečinok je prázdny.", "Zálohy: %d",
                "Verzia hry", "Dátum", "Preteky", "Vyhrané preteky", "Splnené misie", "Budovy v meste", "Prezývka", "Telefón", "Veľkosť",
                "Podrobnosti tejto uloženej hry sa nepodarilo načítať.", "Oficiálna hra");
        w("hu", "Mentés adatai", "Új mappa", "Mappa neve", "Áthelyezés mappába", "Mappa átnevezése", "Mappa törlése",
                "Törlöd a(z) „%s” mappát?\nA benne lévő mentések visszakerülnek a saját mentések közé.", "Ez a mappa üres.", "Mentések: %d",
                "Játékverzió", "Dátum", "Versenyek", "Megnyert versenyek", "Teljesített küldetések", "Épületek a városban", "Becenév", "Telefon", "Méret",
                "A mentés részleteit nem sikerült beolvasni.", "Hivatalos játék");
        w("ro", "Informații despre salvare", "Dosar nou", "Numele dosarului", "Mută în dosar", "Redenumește dosarul", "Șterge dosarul",
                "Ștergi dosarul „%s”?\nCopiile din el vor reveni la copiile tale.", "Acest dosar este gol.", "Copii: %d",
                "Versiunea jocului", "Data", "Curse", "Curse câștigate", "Misiuni finalizate", "Clădiri în oraș", "Poreclă", "Telefon", "Dimensiune",
                "Detaliile acestei salvări nu au putut fi citite.", "Jocul oficial");
        w("sv", "Info om sparfilen", "Ny mapp", "Mappnamn", "Flytta till mapp", "Byt namn på mappen", "Ta bort mappen",
                "Ta bort mappen ”%s”?\nSäkerhetskopiorna i den flyttas tillbaka till dina kopior.", "Mappen är tom.", "Kopior: %d",
                "Spelversion", "Datum", "Lopp", "Vunna lopp", "Slutförda uppdrag", "Byggnader i staden", "Smeknamn", "Telefon", "Storlek",
                "Det gick inte att läsa sparfilens detaljer.", "Officiella spelet");
        w("da", "Info om gemt spil", "Ny mappe", "Mappenavn", "Flyt til mappe", "Omdøb mappe", "Slet mappe",
                "Slet mappen “%s”?\nSikkerhedskopierne i den flyttes tilbage til dine kopier.", "Mappen er tom.", "Kopier: %d",
                "Spilversion", "Dato", "Løb", "Vundne løb", "Fuldførte missioner", "Bygninger i byen", "Kaldenavn", "Telefon", "Størrelse",
                "Oplysningerne om dette gemte spil kunne ikke læses.", "Officielt spil");
        w("nb", "Info om lagringen", "Ny mappe", "Mappenavn", "Flytt til mappe", "Gi mappen nytt navn", "Slett mappen",
                "Slette mappen «%s»?\nSikkerhetskopiene i den flyttes tilbake til dine kopier.", "Mappen er tom.", "Kopier: %d",
                "Spillversjon", "Dato", "Løp", "Vunne løp", "Fullførte oppdrag", "Bygninger i byen", "Kallenavn", "Telefon", "Størrelse",
                "Kunne ikke lese detaljene i denne lagringen.", "Offisielt spill");
        w("fi", "Tallennuksen tiedot", "Uusi kansio", "Kansion nimi", "Siirrä kansioon", "Nimeä kansio uudelleen", "Poista kansio",
                "Poistetaanko kansio ”%s”?\nSen varmuuskopiot siirretään takaisin omiin kopioihin.", "Tämä kansio on tyhjä.", "Kopioita: %d",
                "Pelin versio", "Päiväys", "Kilpailut", "Voitetut kilpailut", "Suoritetut tehtävät", "Rakennukset kaupungissa", "Nimimerkki", "Puhelin", "Koko",
                "Tämän tallennuksen tietoja ei voitu lukea.", "Virallinen peli");
        w("el", "Πληροφορίες αποθήκευσης", "Νέος φάκελος", "Όνομα φακέλου", "Μετακίνηση σε φάκελο", "Μετονομασία φακέλου", "Διαγραφή φακέλου",
                "Διαγραφή του φακέλου «%s»;\nΤα αντίγραφά του θα επιστρέψουν στα αντίγραφά σου.", "Ο φάκελος είναι κενός.", "Αντίγραφα: %d",
                "Έκδοση παιχνιδιού", "Ημερομηνία", "Αγώνες", "Νίκες σε αγώνες", "Ολοκληρωμένες αποστολές", "Κτίρια στην πόλη", "Ψευδώνυμο", "Τηλέφωνο", "Μέγεθος",
                "Δεν ήταν δυνατή η ανάγνωση των στοιχείων της αποθήκευσης.", "Επίσημο παιχνίδι");
        w("bg", "Информация за записа", "Нова папка", "Име на папката", "Премести в папка", "Преименувай папката", "Изтрий папката",
                "Да се изтрие ли папката „%s“?\nКопията от нея ще се върнат при твоите копия.", "Тази папка е празна.", "Копия: %d",
                "Версия на играта", "Дата", "Състезания", "Спечелени състезания", "Изпълнени мисии", "Сгради в града", "Прякор", "Телефон", "Размер",
                "Данните за този запис не можаха да бъдат прочетени.", "Официална игра");
        w("sr", "Информације о сачуваној игри", "Нова фасцикла", "Име фасцикле", "Премести у фасциклу", "Преименуј фасциклу", "Обриши фасциклу",
                "Обрисати фасциклу „%s“?\nКопије из ње вратиће се међу твоје копије.", "Ова фасцикла је празна.", "Копије: %d",
                "Верзија игре", "Датум", "Трке", "Добијене трке", "Завршене мисије", "Зграде у граду", "Надимак", "Телефон", "Величина",
                "Није могуће прочитати детаље ове сачуване игре.", "Званична игра");
        w("hr", "Informacije o spremljenoj igri", "Nova mapa", "Naziv mape", "Premjesti u mapu", "Preimenuj mapu", "Izbriši mapu",
                "Izbrisati mapu „%s”?\nKopije iz nje vratit će se među tvoje kopije.", "Ova mapa je prazna.", "Kopije: %d",
                "Verzija igre", "Datum", "Utrke", "Pobjede u utrkama", "Dovršene misije", "Zgrade u gradu", "Nadimak", "Telefon", "Veličina",
                "Nije moguće pročitati pojedinosti ove spremljene igre.", "Službena igra");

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
