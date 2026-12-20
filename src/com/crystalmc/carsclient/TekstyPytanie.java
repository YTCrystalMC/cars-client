package com.crystalmc.carsclient;

import java.util.HashMap;

/** Jednorazowe pytanie o motyw miasta po aktualizacji (MainActivity.pytanieMotyw), 32 jezyki, brakujacy - po angielsku. */
final class TekstyPytanie {
    // 0 tytul, 1 wstep, 2 Domyslny, 3 jego opis, 4 Nowosc, 5 opis Automatycznego, 6 "Pozniej zmienisz to tutaj:"
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        M.put(kod, s);
    }

    static {
        w("en", "Choose the town theme", "You can now change how the town looks. Which theme do you want?", "Default", "Looks like the original game", "New", "Snow, holidays and night, based on your device's date and time", "You can change it later:");
        w("pl", "Wybierz motyw miasta", "Możesz teraz zmienić wygląd miasta. Jaki motyw chcesz mieć?", "Domyślny", "Wygląda jak w oryginalnej grze", "Nowość", "Śnieg, święta i noc według daty i godziny urządzenia", "Później zmienisz to tutaj:");
        w("ru", "Выберите тему города", "Теперь можно изменить вид города. Какую тему выбрать?", "По умолчанию", "Как в оригинальной игре", "Новое", "Снег, праздники и ночь по дате и времени устройства", "Изменить позже можно здесь:");
        w("uk", "Виберіть тему міста", "Тепер можна змінити вигляд міста. Яку тему вибрати?", "За замовчуванням", "Як в оригінальній грі", "Нове", "Сніг, свята й ніч за датою та часом пристрою", "Змінити пізніше можна тут:");
        w("de", "Stadt-Design wählen", "Du kannst jetzt das Aussehen der Stadt ändern. Welches Design möchtest du?", "Standard", "Sieht aus wie im Originalspiel", "Neu", "Schnee, Feiertage und Nacht nach Datum und Uhrzeit des Geräts", "Später ändern unter:");
        w("fr", "Choisis le thème de la ville", "Tu peux maintenant changer l'apparence de la ville. Quel thème veux-tu ?", "Par défaut", "Comme dans le jeu d'origine", "Nouveau", "Neige, fêtes et nuit selon la date et l'heure de l'appareil", "Modifiable plus tard ici :");
        w("es", "Elige el tema de la ciudad", "Ahora puedes cambiar el aspecto de la ciudad. ¿Qué tema quieres?", "Predeterminado", "Como en el juego original", "Nuevo", "Nieve, fiestas y noche según la fecha y la hora del dispositivo", "Puedes cambiarlo después en:");
        w("it", "Scegli il tema della città", "Ora puoi cambiare l'aspetto della città. Quale tema vuoi?", "Predefinito", "Come nel gioco originale", "Novità", "Neve, feste e notte in base a data e ora del dispositivo", "Puoi cambiarlo dopo qui:");
        w("pt", "Escolha o tema da cidade", "Agora você pode mudar o visual da cidade. Qual tema você quer?", "Padrão", "Como no jogo original", "Novo", "Neve, festas e noite conforme a data e a hora do aparelho", "Você pode mudar depois em:");
        w("tr", "Şehir temasını seç", "Artık şehrin görünümünü değiştirebilirsin. Hangi temayı istersin?", "Varsayılan", "Orijinal oyundaki gibi", "Yeni", "Cihazın tarih ve saatine göre kar, bayramlar ve gece", "Daha sonra buradan değiştirebilirsin:");
        w("ja", "街のテーマを選択", "街の見た目を変更できるようになりました。どのテーマにしますか？", "デフォルト", "元のゲームと同じ見た目", "新機能", "端末の日付と時刻に合わせて雪・イベント・夜に変化", "後から変更できます：");
        w("ko", "마을 테마 선택", "이제 마을 모습을 바꿀 수 있습니다. 어떤 테마를 사용할까요?", "기본값", "원래 게임과 같은 모습", "새 기능", "기기의 날짜와 시간에 따라 눈, 명절, 밤으로 변경", "나중에 여기에서 변경할 수 있습니다:");
        w("zh-CN", "选择小镇主题", "现在可以更改小镇的外观。你想使用哪个主题？", "默认", "与原版游戏相同", "新功能", "根据设备的日期和时间显示雪景、节日和夜晚", "以后可在此处更改：");
        w("zh-TW", "選擇小鎮主題", "現在可以變更小鎮的外觀。你想使用哪個主題？", "預設", "與原版遊戲相同", "新功能", "依裝置的日期和時間顯示雪景、節日和夜晚", "之後可在此處變更：");
        w("ar", "اختر سمة المدينة", "يمكنك الآن تغيير مظهر المدينة. أي سمة تريد؟", "افتراضي", "كما في اللعبة الأصلية", "جديد", "ثلج وأعياد وليل حسب تاريخ الجهاز ووقته", "يمكنك تغييرها لاحقًا من هنا:");
        w("hi", "शहर की थीम चुनें", "अब आप शहर का रूप बदल सकते हैं। आपको कौन-सी थीम चाहिए?", "डिफ़ॉल्ट", "मूल गेम जैसा", "नया", "डिवाइस की तारीख और समय के अनुसार बर्फ़, त्योहार और रात", "बाद में यहाँ बदल सकते हैं:");
        w("id", "Pilih tema kota", "Sekarang kamu bisa mengubah tampilan kota. Tema mana yang kamu mau?", "Bawaan", "Seperti di game asli", "Baru", "Salju, hari raya, dan malam sesuai tanggal dan jam perangkat", "Bisa diubah nanti di:");
        w("vi", "Chọn chủ đề thị trấn", "Giờ bạn có thể đổi giao diện thị trấn. Bạn muốn chủ đề nào?", "Mặc định", "Giống trò chơi gốc", "Mới", "Tuyết, ngày lễ và ban đêm theo ngày giờ của thiết bị", "Bạn có thể đổi sau tại:");
        w("th", "เลือกธีมเมือง", "ตอนนี้คุณเปลี่ยนรูปลักษณ์ของเมืองได้แล้ว ต้องการธีมไหน?", "ค่าเริ่มต้น", "เหมือนเกมต้นฉบับ", "ใหม่", "หิมะ เทศกาล และกลางคืน ตามวันที่และเวลาของอุปกรณ์", "เปลี่ยนภายหลังได้ที่:");
        w("nl", "Kies het stadsthema", "Je kunt nu het uiterlijk van de stad wijzigen. Welk thema wil je?", "Standaard", "Zoals in het originele spel", "Nieuw", "Sneeuw, feestdagen en nacht op basis van datum en tijd van je apparaat", "Later wijzigen via:");
        w("cs", "Vyber motiv města", "Teď můžeš změnit vzhled města. Jaký motiv chceš?", "Výchozí", "Jako v původní hře", "Novinka", "Sníh, svátky a noc podle data a času zařízení", "Později to změníš zde:");
        w("sk", "Vyber motív mesta", "Teraz môžeš zmeniť vzhľad mesta. Aký motív chceš?", "Predvolený", "Ako v pôvodnej hre", "Novinka", "Sneh, sviatky a noc podľa dátumu a času zariadenia", "Neskôr to zmeníš tu:");
        w("hu", "Válaszd ki a város témáját", "Mostantól megváltoztathatod a város kinézetét. Melyik témát szeretnéd?", "Alapértelmezett", "Mint az eredeti játékban", "Új", "Hó, ünnepek és éjszaka az eszköz dátuma és ideje szerint", "Később itt módosíthatod:");
        w("ro", "Alege tema orașului", "Acum poți schimba aspectul orașului. Ce temă vrei?", "Implicită", "Ca în jocul original", "Nou", "Zăpadă, sărbători și noapte, după data și ora dispozitivului", "O poți schimba mai târziu aici:");
        w("sv", "Välj stadstema", "Nu kan du ändra hur staden ser ut. Vilket tema vill du ha?", "Standard", "Som i originalspelet", "Nytt", "Snö, högtider och natt efter enhetens datum och tid", "Du kan ändra det senare här:");
        w("da", "Vælg bytema", "Du kan nu ændre byens udseende. Hvilket tema vil du have?", "Standard", "Som i det originale spil", "Nyt", "Sne, højtider og nat efter enhedens dato og tid", "Du kan ændre det senere her:");
        w("nb", "Velg bytema", "Nå kan du endre utseendet på byen. Hvilket tema vil du ha?", "Standard", "Som i originalspillet", "Nytt", "Snø, høytider og natt etter enhetens dato og tid", "Du kan endre det senere her:");
        w("fi", "Valitse kaupungin teema", "Voit nyt muuttaa kaupungin ulkoasua. Minkä teeman haluat?", "Oletus", "Kuten alkuperäisessä pelissä", "Uutta", "Lumi, juhlat ja yö laitteen päivämäärän ja kellonajan mukaan", "Voit vaihtaa sen myöhemmin täällä:");
        w("el", "Επίλεξε θέμα πόλης", "Τώρα μπορείς να αλλάξεις την εμφάνιση της πόλης. Ποιο θέμα θέλεις;", "Προεπιλογή", "Όπως στο αρχικό παιχνίδι", "Νέο", "Χιόνι, γιορτές και νύχτα με βάση την ημερομηνία και την ώρα της συσκευής", "Μπορείς να το αλλάξεις αργότερα εδώ:");
        w("bg", "Избери тема на града", "Вече можеш да промениш вида на града. Коя тема искаш?", "По подразбиране", "Както в оригиналната игра", "Ново", "Сняг, празници и нощ според датата и часа на устройството", "По-късно можеш да я смениш тук:");
        w("sr", "Изабери тему града", "Сада можеш да промениш изглед града. Коју тему желиш?", "Подразумевано", "Као у оригиналној игри", "Ново", "Снег, празници и ноћ према датуму и времену уређаја", "Касније можеш да је промениш овде:");
        w("hr", "Odaberi temu grada", "Sada možeš promijeniti izgled grada. Koju temu želiš?", "Zadano", "Kao u originalnoj igri", "Novo", "Snijeg, blagdani i noć prema datumu i vremenu uređaja", "Kasnije to možeš promijeniti ovdje:");
    }

    private TekstyPytanie() {}

    static String t(int i) {
        String[] s = Gra.jezyk == null ? null : M.get(Gra.jezyk);
        return (s != null ? s : M.get("en"))[i];
    }
}
