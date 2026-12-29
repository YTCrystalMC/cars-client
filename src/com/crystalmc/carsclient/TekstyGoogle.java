package com.crystalmc.carsclient;

import java.util.HashMap;

/** 29.12: Google odrzuca logowanie na tym urzadzeniu (np. Android 5 bez wsparcia Uslug Google od 2024). 32 jezyki. */
final class TekstyGoogle {
    private static final HashMap<String, String> M = new HashMap<>();
    private static final HashMap<String, String[]> R = new HashMap<>(), N = new HashMap<>();
    static final int NAPRAW = 0, NIE_SYNCH = 1, ZALOGUJ = 2, OFFLINE = 3, MIMO_TO = 4, LOKALNIE = 5, WYSLE_SIE = 6;

    static {
        N.put("en", new String[]{"Fix", "Not syncing", "Sign in again", "You're offline", "Play anyway", "Play locally", "Your progress will be sent to the cloud when the internet is back."});
        R.put("en", new String[]{"The save can't be sent to the cloud.", "Your progress is safe on this device. Connect the account again."});
        M.put("en", "Google rejected the sign-in on this device.\n\nTry this first: remove the Google account in Android settings, add it again and connect once more.\n\nOn old Android versions Google services may no longer work properly. Your save is safe. You can export it to a ZIP file and move it to another device.");
        N.put("pl", new String[]{"Napraw", "Nie synchronizuje się", "Zaloguj się ponownie", "Jesteś offline", "Zagraj mimo to", "Graj lokalnie", "Postęp wyśle się do chmury, gdy wróci internet."});
        R.put("pl", new String[]{"Nie można przesłać zapisu do chmury.", "Twój postęp jest bezpieczny na tym urządzeniu. Połącz konto ponownie."});
        M.put("pl", "Google odrzucił logowanie na tym urządzeniu.\n\nNajpierw spróbuj tego: usuń konto Google w ustawieniach Androida, dodaj je ponownie i połącz jeszcze raz.\n\nNa starych wersjach Androida usługi Google mogą już nie działać poprawnie. Twój zapis jest bezpieczny. Możesz go wyeksportować do pliku ZIP i przenieść na inne urządzenie.");
        N.put("ru", new String[]{"Исправить", "Не синхронизируется", "Войти снова", "Вы офлайн", "Всё равно играть", "Играть локально", "Прогресс отправится в облако, когда появится интернет."});
        R.put("ru", new String[]{"Сохранение нельзя отправить в облако.", "Ваш прогресс в безопасности на этом устройстве. Подключите аккаунт снова."});
        M.put("ru", "Google отклонил вход на этом устройстве.\n\nСначала попробуйте: удалите аккаунт Google в настройках Android, добавьте его снова и подключитесь ещё раз.\n\nНа старых версиях Android сервисы Google могут больше не работать правильно. Ваше сохранение в безопасности. Его можно экспортировать в ZIP-файл и перенести на другое устройство.");
        N.put("uk", new String[]{"Виправити", "Не синхронізується", "Увійти знову", "Ви офлайн", "Усе одно грати", "Грати локально", "Прогрес надішлеться в хмару, коли з'явиться інтернет."});
        R.put("uk", new String[]{"Збереження не можна надіслати в хмару.", "Ваш прогрес у безпеці на цьому пристрої. Підключіть обліковий запис знову."});
        M.put("uk", "Google відхилив вхід на цьому пристрої.\n\nСпершу спробуйте: видаліть обліковий запис Google у налаштуваннях Android, додайте його знову й підключіться ще раз.\n\nНа старих версіях Android сервіси Google можуть більше не працювати належним чином. Ваше збереження в безпеці. Його можна експортувати у ZIP-файл і перенести на інший пристрій.");
        N.put("de", new String[]{"Beheben", "Wird nicht synchronisiert", "Erneut anmelden", "Du bist offline", "Trotzdem spielen", "Lokal spielen", "Dein Fortschritt wird in die Cloud gesendet, sobald das Internet wieder da ist."});
        R.put("de", new String[]{"Der Spielstand kann nicht in die Cloud gesendet werden.", "Dein Fortschritt ist auf diesem Gerät sicher. Verbinde das Konto erneut."});
        M.put("de", "Google hat die Anmeldung auf diesem Gerät abgelehnt.\n\nVersuche zuerst: Entferne das Google-Konto in den Android-Einstellungen, füge es wieder hinzu und verbinde dich erneut.\n\nAuf alten Android-Versionen funktionieren Google-Dienste möglicherweise nicht mehr richtig. Dein Spielstand ist sicher. Du kannst ihn als ZIP-Datei exportieren und auf ein anderes Gerät übertragen.");
        N.put("fr", new String[]{"Réparer", "Non synchronisée", "Se reconnecter", "Vous êtes hors ligne", "Jouer quand même", "Jouer en local", "Votre progression sera envoyée dans le cloud au retour d'internet."});
        R.put("fr", new String[]{"La sauvegarde ne peut pas être envoyée dans le cloud.", "Votre progression est en sécurité sur cet appareil. Reconnectez le compte."});
        M.put("fr", "Google a refusé la connexion sur cet appareil.\n\nEssayez d'abord ceci : supprimez le compte Google dans les paramètres Android, ajoutez-le à nouveau et reconnectez-vous.\n\nSur les anciennes versions d'Android, les services Google peuvent ne plus fonctionner correctement. Votre sauvegarde est en sécurité. Vous pouvez l'exporter dans un fichier ZIP et la transférer sur un autre appareil.");
        N.put("es", new String[]{"Arreglar", "No se sincroniza", "Volver a iniciar sesión", "Estás sin conexión", "Jugar de todos modos", "Jugar en local", "Tu progreso se enviará a la nube cuando vuelva internet."});
        R.put("es", new String[]{"No se puede enviar la partida a la nube.", "Tu progreso está a salvo en este dispositivo. Vuelve a conectar la cuenta."});
        M.put("es", "Google rechazó el inicio de sesión en este dispositivo.\n\nPrueba primero esto: quita la cuenta de Google en los ajustes de Android, añádela de nuevo y vuelve a conectar.\n\nEn versiones antiguas de Android, los servicios de Google pueden dejar de funcionar bien. Tu partida está a salvo. Puedes exportarla a un archivo ZIP y pasarla a otro dispositivo.");
        N.put("it", new String[]{"Risolvi", "Non sincronizzato", "Accedi di nuovo", "Sei offline", "Gioca comunque", "Gioca in locale", "I progressi saranno inviati al cloud quando tornerà internet."});
        R.put("it", new String[]{"Impossibile inviare il salvataggio al cloud.", "I tuoi progressi sono al sicuro su questo dispositivo. Ricollega l'account."});
        M.put("it", "Google ha rifiutato l'accesso su questo dispositivo.\n\nProva prima così: rimuovi l'account Google nelle impostazioni di Android, aggiungilo di nuovo e riconnettiti.\n\nSulle vecchie versioni di Android i servizi Google potrebbero non funzionare più correttamente. Il tuo salvataggio è al sicuro. Puoi esportarlo in un file ZIP e spostarlo su un altro dispositivo.");
        N.put("pt", new String[]{"Corrigir", "Não está sincronizando", "Entrar novamente", "Você está offline", "Jogar mesmo assim", "Jogar localmente", "Seu progresso será enviado para a nuvem quando a internet voltar."});
        R.put("pt", new String[]{"Não é possível enviar o save para a nuvem.", "Seu progresso está seguro neste dispositivo. Conecte a conta novamente."});
        M.put("pt", "O Google recusou o login neste dispositivo.\n\nTente isto primeiro: remova a conta do Google nas configurações do Android, adicione-a de novo e conecte outra vez.\n\nEm versões antigas do Android, os serviços do Google podem não funcionar mais corretamente. Seu save está seguro. Você pode exportá-lo para um arquivo ZIP e levá-lo para outro dispositivo.");
        N.put("tr", new String[]{"Düzelt", "Eşitlenmiyor", "Yeniden oturum aç", "Çevrimdışısın", "Yine de oyna", "Yerel oyna", "İnternet geri gelince ilerlemen buluta gönderilir."});
        R.put("tr", new String[]{"Kayıt buluta gönderilemiyor.", "İlerlemen bu cihazda güvende. Hesabı yeniden bağla."});
        M.put("tr", "Google bu cihazda oturum açmayı reddetti.\n\nÖnce şunu dene: Android ayarlarından Google hesabını kaldır, yeniden ekle ve tekrar bağlan.\n\nEski Android sürümlerinde Google hizmetleri artık düzgün çalışmayabilir. Kaydın güvende. Onu ZIP dosyasına aktarıp başka bir cihaza taşıyabilirsin.");
        N.put("ja", new String[]{"修復", "同期されていません", "もう一度ログイン", "オフラインです", "このままプレイ", "ローカルでプレイ", "インターネットに戻ると進行状況がクラウドに送信されます。"});
        R.put("ja", new String[]{"セーブデータをクラウドに送信できません。", "進行状況はこのデバイスに保存されています。アカウントを再接続してください。"});
        M.put("ja", "このデバイスでのログインが Google に拒否されました。\n\nまず、Android の設定で Google アカウントを削除し、もう一度追加してから接続し直してください。\n\n古い Android では Google のサービスが正しく動作しないことがあります。セーブデータは無事です。ZIP ファイルに書き出して別のデバイスに移せます。");
        N.put("ko", new String[]{"해결", "동기화되지 않음", "다시 로그인", "오프라인 상태입니다", "그래도 플레이", "로컬로 플레이", "인터넷이 다시 연결되면 진행 상황이 클라우드로 전송됩니다."});
        R.put("ko", new String[]{"저장 데이터를 클라우드로 보낼 수 없습니다.", "진행 상황은 이 기기에 안전하게 있습니다. 계정을 다시 연결하세요."});
        M.put("ko", "Google에서 이 기기의 로그인을 거부했습니다.\n\n먼저 Android 설정에서 Google 계정을 삭제하고 다시 추가한 뒤 다시 연결해 보세요.\n\n오래된 Android 버전에서는 Google 서비스가 더 이상 제대로 작동하지 않을 수 있습니다. 저장 데이터는 안전합니다. ZIP 파일로 내보내 다른 기기로 옮길 수 있습니다.");
        N.put("zh-CN", new String[]{"修复", "未同步", "重新登录", "你已离线", "仍然开始", "本地游玩", "恢复网络后，进度会上传到云端。"});
        R.put("zh-CN", new String[]{"无法将存档上传到云端。", "你的进度安全保存在此设备上。请重新连接账号。"});
        M.put("zh-CN", "Google 拒绝了此设备上的登录。\n\n请先尝试：在 Android 设置中移除 Google 账号，重新添加，然后再次连接。\n\n在旧版 Android 上，Google 服务可能已无法正常工作。你的存档是安全的。你可以将其导出为 ZIP 文件并转移到其他设备。");
        N.put("zh-TW", new String[]{"修復", "未同步", "重新登入", "你已離線", "仍要遊玩", "本機遊玩", "恢復網路後，進度會上傳到雲端。"});
        R.put("zh-TW", new String[]{"無法將存檔上傳到雲端。", "你的進度安全保存在此裝置上。請重新連結帳戶。"});
        M.put("zh-TW", "Google 拒絕了此裝置上的登入。\n\n請先嘗試：在 Android 設定中移除 Google 帳戶，重新新增，然後再次連線。\n\n在舊版 Android 上，Google 服務可能已無法正常運作。你的存檔是安全的。你可以將其匯出為 ZIP 檔案並轉移到其他裝置。");
        N.put("ar", new String[]{"إصلاح", "لا تتم المزامنة", "تسجيل الدخول مرة أخرى", "أنت غير متصل", "العب على أي حال", "العب محليًا", "سيُرسل تقدمك إلى السحابة عند عودة الإنترنت."});
        R.put("ar", new String[]{"لا يمكن إرسال الحفظ إلى السحابة.", "تقدمك آمن على هذا الجهاز. اربط الحساب مرة أخرى."});
        M.put("ar", "رفض Google تسجيل الدخول على هذا الجهاز.\n\nجرّب هذا أولاً: أزل حساب Google من إعدادات Android، ثم أضفه مجددًا واتصل مرة أخرى.\n\nقد لا تعمل خدمات Google بشكل صحيح على إصدارات Android القديمة. حفظك آمن. يمكنك تصديره إلى ملف ZIP ونقله إلى جهاز آخر.");
        N.put("hi", new String[]{"ठीक करें", "सिंक नहीं हो रहा", "फिर से साइन इन करें", "आप ऑफ़लाइन हैं", "फिर भी खेलें", "लोकल खेलें", "इंटरनेट वापस आने पर प्रगति क्लाउड पर भेजी जाएगी।"});
        R.put("hi", new String[]{"सेव को क्लाउड पर नहीं भेजा जा सकता।", "आपकी प्रगति इस डिवाइस पर सुरक्षित है। खाता फिर से कनेक्ट करें।"});
        M.put("hi", "Google ने इस डिवाइस पर साइन-इन अस्वीकार कर दिया।\n\nपहले यह आज़माएँ: Android सेटिंग में Google खाता हटाएँ, उसे फिर से जोड़ें और दोबारा कनेक्ट करें।\n\nपुराने Android वर्शन पर Google सेवाएँ अब ठीक से काम नहीं कर सकतीं। आपका सेव सुरक्षित है। आप इसे ZIP फ़ाइल में निर्यात करके दूसरे डिवाइस पर ले जा सकते हैं।");
        N.put("id", new String[]{"Perbaiki", "Tidak tersinkron", "Masuk lagi", "Kamu offline", "Tetap main", "Main lokal", "Progres akan dikirim ke cloud saat internet kembali."});
        R.put("id", new String[]{"Save tidak bisa dikirim ke cloud.", "Progresmu aman di perangkat ini. Hubungkan lagi akunnya."});
        M.put("id", "Google menolak login di perangkat ini.\n\nCoba ini dulu: hapus akun Google di setelan Android, tambahkan lagi, lalu hubungkan sekali lagi.\n\nPada versi Android lama, layanan Google mungkin tidak lagi berfungsi dengan baik. Save kamu aman. Kamu bisa mengekspornya ke file ZIP dan memindahkannya ke perangkat lain.");
        N.put("vi", new String[]{"Sửa", "Không đồng bộ", "Đăng nhập lại", "Bạn đang ngoại tuyến", "Vẫn chơi", "Chơi cục bộ", "Tiến trình sẽ được gửi lên đám mây khi có mạng trở lại."});
        R.put("vi", new String[]{"Không thể gửi bản lưu lên đám mây.", "Tiến trình của bạn vẫn an toàn trên thiết bị này. Hãy kết nối lại tài khoản."});
        M.put("vi", "Google đã từ chối đăng nhập trên thiết bị này.\n\nHãy thử cách này trước: xóa tài khoản Google trong cài đặt Android, thêm lại rồi kết nối lần nữa.\n\nTrên các phiên bản Android cũ, dịch vụ Google có thể không còn hoạt động đúng. Bản lưu của bạn vẫn an toàn. Bạn có thể xuất ra tệp ZIP và chuyển sang thiết bị khác.");
        N.put("th", new String[]{"แก้ไข", "ไม่ได้ซิงค์", "ลงชื่อเข้าใช้อีกครั้ง", "คุณออฟไลน์อยู่", "เล่นต่อไป", "เล่นในเครื่อง", "ความคืบหน้าจะถูกส่งไปยังคลาวด์เมื่ออินเทอร์เน็ตกลับมา"});
        R.put("th", new String[]{"ส่งเซฟไปยังคลาวด์ไม่ได้", "ความคืบหน้าของคุณปลอดภัยบนอุปกรณ์นี้ เชื่อมต่อบัญชีอีกครั้ง"});
        M.put("th", "Google ปฏิเสธการลงชื่อเข้าใช้บนอุปกรณ์นี้\n\nลองวิธีนี้ก่อน: ลบบัญชี Google ในการตั้งค่า Android เพิ่มใหม่ แล้วเชื่อมต่ออีกครั้ง\n\nบน Android รุ่นเก่า บริการของ Google อาจทำงานไม่ถูกต้องแล้ว เซฟของคุณปลอดภัย คุณสามารถส่งออกเป็นไฟล์ ZIP และย้ายไปยังอุปกรณ์อื่นได้");
        N.put("nl", new String[]{"Oplossen", "Synchroniseert niet", "Opnieuw inloggen", "Je bent offline", "Toch spelen", "Lokaal spelen", "Je voortgang gaat naar de cloud zodra er weer internet is."});
        R.put("nl", new String[]{"De save kan niet naar de cloud worden gestuurd.", "Je voortgang is veilig op dit apparaat. Verbind het account opnieuw."});
        M.put("nl", "Google heeft het inloggen op dit apparaat geweigerd.\n\nProbeer eerst dit: verwijder het Google-account in de Android-instellingen, voeg het opnieuw toe en maak weer verbinding.\n\nOp oude Android-versies werken Google-services mogelijk niet meer goed. Je save is veilig. Je kunt hem exporteren naar een ZIP-bestand en naar een ander apparaat overzetten.");
        N.put("cs", new String[]{"Opravit", "Nesynchronizuje se", "Přihlásit se znovu", "Jsi offline", "Přesto hrát", "Hrát lokálně", "Postup se odešle do cloudu, až bude internet."});
        R.put("cs", new String[]{"Uloženou hru nelze odeslat do cloudu.", "Tvůj postup je v bezpečí na tomto zařízení. Připoj účet znovu."});
        M.put("cs", "Google odmítl přihlášení na tomto zařízení.\n\nNejdřív zkus tohle: odeber účet Google v nastavení Androidu, přidej ho znovu a připoj se ještě jednou.\n\nNa starých verzích Androidu už služby Google nemusí fungovat správně. Tvoje uložená hra je v bezpečí. Můžeš ji exportovat do souboru ZIP a přenést na jiné zařízení.");
        N.put("sk", new String[]{"Opraviť", "Nesynchronizuje sa", "Prihlásiť sa znova", "Si offline", "Aj tak hrať", "Hrať lokálne", "Postup sa odošle do cloudu, keď bude internet."});
        R.put("sk", new String[]{"Uloženú hru nemožno odoslať do cloudu.", "Tvoj postup je v bezpečí na tomto zariadení. Pripoj účet znova."});
        M.put("sk", "Google odmietol prihlásenie na tomto zariadení.\n\nNajprv skús toto: odstráň účet Google v nastaveniach Androidu, pridaj ho znova a pripoj sa ešte raz.\n\nNa starých verziách Androidu už služby Google nemusia fungovať správne. Tvoja uložená hra je v bezpečí. Môžeš ju exportovať do súboru ZIP a preniesť na iné zariadenie.");
        N.put("hu", new String[]{"Javítás", "Nem szinkronizál", "Bejelentkezés újra", "Offline vagy", "Játék mégis", "Helyi játék", "A haladásod a felhőbe kerül, amint újra van internet."});
        R.put("hu", new String[]{"A mentés nem küldhető el a felhőbe.", "A haladásod biztonságban van ezen az eszközön. Csatlakoztasd újra a fiókot."});
        M.put("hu", "A Google elutasította a bejelentkezést ezen az eszközön.\n\nElőször próbáld ezt: távolítsd el a Google-fiókot az Android beállításaiban, add hozzá újra, majd csatlakozz ismét.\n\nRégi Android-verziókon a Google-szolgáltatások már nem biztos, hogy megfelelően működnek. A mentésed biztonságban van. Exportálhatod ZIP-fájlba, és átviheted egy másik eszközre.");
        N.put("ro", new String[]{"Repară", "Nu se sincronizează", "Conectează-te din nou", "Ești offline", "Joacă oricum", "Joacă local", "Progresul va fi trimis în cloud când revine internetul."});
        R.put("ro", new String[]{"Salvarea nu poate fi trimisă în cloud.", "Progresul tău este în siguranță pe acest dispozitiv. Conectează din nou contul."});
        M.put("ro", "Google a respins conectarea pe acest dispozitiv.\n\nÎncearcă mai întâi asta: elimină contul Google din setările Android, adaugă-l din nou și conectează-te iar.\n\nPe versiunile vechi de Android, serviciile Google pot să nu mai funcționeze corect. Salvarea ta este în siguranță. O poți exporta într-un fișier ZIP și muta pe alt dispozitiv.");
        N.put("sv", new String[]{"Åtgärda", "Synkas inte", "Logga in igen", "Du är offline", "Spela ändå", "Spela lokalt", "Dina framsteg skickas till molnet när internet är tillbaka."});
        R.put("sv", new String[]{"Sparfilen kan inte skickas till molnet.", "Dina framsteg är säkra på den här enheten. Anslut kontot igen."});
        M.put("sv", "Google nekade inloggningen på den här enheten.\n\nProva detta först: ta bort Google-kontot i Android-inställningarna, lägg till det igen och anslut på nytt.\n\nPå gamla Android-versioner fungerar Googles tjänster kanske inte längre som de ska. Din sparfil är säker. Du kan exportera den till en ZIP-fil och flytta den till en annan enhet.");
        N.put("da", new String[]{"Ret", "Synkroniseres ikke", "Log ind igen", "Du er offline", "Spil alligevel", "Spil lokalt", "Dine fremskridt sendes til skyen, når internettet er tilbage."});
        R.put("da", new String[]{"Det gemte spil kan ikke sendes til skyen.", "Dine fremskridt er sikre på denne enhed. Tilslut kontoen igen."});
        M.put("da", "Google afviste login på denne enhed.\n\nPrøv dette først: fjern Google-kontoen i Android-indstillingerne, tilføj den igen, og opret forbindelse på ny.\n\nPå gamle Android-versioner virker Googles tjenester måske ikke længere korrekt. Dit gemte spil er sikkert. Du kan eksportere det til en ZIP-fil og flytte det til en anden enhed.");
        N.put("nb", new String[]{"Fiks", "Synkroniseres ikke", "Logg på igjen", "Du er frakoblet", "Spill likevel", "Spill lokalt", "Fremgangen sendes til skyen når internett er tilbake."});
        R.put("nb", new String[]{"Lagringen kan ikke sendes til skyen.", "Fremgangen din er trygg på denne enheten. Koble til kontoen på nytt."});
        M.put("nb", "Google avviste påloggingen på denne enheten.\n\nPrøv dette først: fjern Google-kontoen i Android-innstillingene, legg den til igjen og koble til på nytt.\n\nPå gamle Android-versjoner fungerer kanskje ikke Google-tjenestene riktig lenger. Lagringen din er trygg. Du kan eksportere den til en ZIP-fil og flytte den til en annen enhet.");
        N.put("fi", new String[]{"Korjaa", "Ei synkronoidu", "Kirjaudu uudelleen", "Olet offline-tilassa", "Pelaa silti", "Pelaa paikallisesti", "Edistyminen lähetetään pilveen, kun netti palaa."});
        R.put("fi", new String[]{"Tallennusta ei voi lähettää pilveen.", "Edistymisesi on turvassa tällä laitteella. Yhdistä tili uudelleen."});
        M.put("fi", "Google hylkäsi kirjautumisen tällä laitteella.\n\nKokeile ensin tätä: poista Google-tili Androidin asetuksista, lisää se uudelleen ja yhdistä vielä kerran.\n\nVanhoissa Android-versioissa Googlen palvelut eivät välttämättä enää toimi oikein. Tallennuksesi on turvassa. Voit viedä sen ZIP-tiedostoon ja siirtää toiselle laitteelle.");
        N.put("el", new String[]{"Διόρθωση", "Δεν συγχρονίζεται", "Σύνδεση ξανά", "Είσαι εκτός σύνδεσης", "Παίξε ούτως ή άλλως", "Παίξε τοπικά", "Η πρόοδος θα σταλεί στο cloud όταν επανέλθει το ίντερνετ."});
        R.put("el", new String[]{"Η αποθήκευση δεν μπορεί να σταλεί στο cloud.", "Η πρόοδός σου είναι ασφαλής σε αυτήν τη συσκευή. Σύνδεσε ξανά τον λογαριασμό."});
        M.put("el", "Η Google απέρριψε τη σύνδεση σε αυτήν τη συσκευή.\n\nΔοκίμασε πρώτα αυτό: αφαίρεσε τον λογαριασμό Google στις ρυθμίσεις Android, πρόσθεσέ τον ξανά και συνδέσου πάλι.\n\nΣε παλιές εκδόσεις Android οι υπηρεσίες Google ίσως δεν λειτουργούν πλέον σωστά. Η αποθήκευσή σου είναι ασφαλής. Μπορείς να την εξαγάγεις σε αρχείο ZIP και να τη μεταφέρεις σε άλλη συσκευή.");
        N.put("bg", new String[]{"Поправи", "Не се синхронизира", "Влез отново", "Офлайн си", "Играй въпреки това", "Играй локално", "Напредъкът ще се изпрати в облака, когато има интернет."});
        R.put("bg", new String[]{"Записът не може да се изпрати в облака.", "Напредъкът ти е в безопасност на това устройство. Свържи профила отново."});
        M.put("bg", "Google отхвърли влизането на това устройство.\n\nПърво опитай това: премахни профила в Google от настройките на Android, добави го отново и се свържи пак.\n\nНа стари версии на Android услугите на Google може вече да не работят правилно. Записът ти е в безопасност. Можеш да го експортираш в ZIP файл и да го прехвърлиш на друго устройство.");
        N.put("sr", new String[]{"Поправи", "Не синхронизује се", "Пријави се поново", "Ван мреже си", "Играј ипак", "Играј локално", "Напредак ће бити послат у облак када се интернет врати."});
        R.put("sr", new String[]{"Сачувана игра не може да се пошаље у облак.", "Твој напредак је безбедан на овом уређају. Повежи налог поново."});
        M.put("sr", "Google је одбио пријављивање на овом уређају.\n\nПрво пробај ово: уклони Google налог у подешавањима Android-а, додај га поново и повежи се још једном.\n\nНа старим верзијама Android-а Google услуге можда више не раде исправно. Твој сачувани напредак је безбедан. Можеш да га извезеш у ZIP датотеку и пребациш на други уређај.");
        N.put("hr", new String[]{"Popravi", "Ne sinkronizira se", "Prijavi se ponovno", "Izvan mreže si", "Igraj svejedno", "Igraj lokalno", "Napredak će se poslati u oblak kad se internet vrati."});
        R.put("hr", new String[]{"Spremljena igra ne može se poslati u oblak.", "Tvoj napredak je siguran na ovom uređaju. Ponovno poveži račun."});
        M.put("hr", "Google je odbio prijavu na ovom uređaju.\n\nPrvo pokušaj ovo: ukloni Google račun u postavkama Androida, dodaj ga ponovno i poveži se još jednom.\n\nNa starim verzijama Androida Googleove usluge možda više ne rade ispravno. Tvoja spremljena igra je sigurna. Možeš je izvesti u ZIP datoteku i prebaciti na drugi uređaj.");
    }

    private TekstyGoogle() {}

    static String t(int co) {
        return t(Gra.jezyk, co);
    }

    static String t(String jezyk, int co) {
        String[] s = jezyk == null ? null : N.get(jezyk);
        return (s == null ? N.get("en") : s)[co];
    }

    /** Konto sie rozlaczylo. krotko = samo "nie mozna przeslac zapisu". */
    static String rozlaczone(boolean krotko) {
        String[] s = Gra.jezyk == null ? null : R.get(Gra.jezyk);
        if (s == null) s = R.get("en");
        return krotko ? s[0] : s[0] + " " + s[1];
    }

    static String odrzucone() {
        String s = Gra.jezyk == null ? null : M.get(Gra.jezyk);
        return s == null ? M.get("en") : s;
    }
}
