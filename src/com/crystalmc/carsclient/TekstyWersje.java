package com.crystalmc.carsclient;

import java.util.HashMap;

/** Ustawienia "Pokazuj inne wersje 32/64-bit" i "Wylacz calkowicie cheaty" - wszystkie 32 jezyki (dodatkowe: tlumaczenia maszynowe). */
final class TekstyWersje {
    private TekstyWersje() {}

    private static final String[] KLUCZE = {"all_bits", "all_bits_desc", "ch_hide", "ch_hide_d"};
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == KLUCZE.length) M.put(kod, s);
    }

    static void dodaj() {
        w("en", "Show other 32/64-bit versions", "In Versions, also show the versions that are not recommended or not supported on this phone", "Turn off cheats completely", "Cheats disappear from the Start screen and from Settings");
        w("pl", "Pokazuj inne wersje 32/64-bit", "W Wersjach pokazuj też wersje niezalecane lub niewspierane na tym telefonie", "Wyłącz całkowicie cheaty", "Cheaty znikną z ekranu Start i z Ustawień");
        w("ru", "Показывать другие версии 32/64-bit", "В «Версиях» показывать и версии, не рекомендуемые или не поддерживаемые на этом телефоне", "Полностью отключить читы", "Читы исчезнут с главного экрана и из настроек");
        w("uk", "Показувати інші версії 32/64-bit", "У «Версіях» показувати й версії, не рекомендовані або не підтримувані на цьому телефоні", "Повністю вимкнути чити", "Чити зникнуть з головного екрана та з налаштувань");
        w("de", "Andere 32/64-Bit-Versionen zeigen", "Unter „Versionen“ auch Versionen zeigen, die für dieses Handy nicht empfohlen oder nicht unterstützt sind", "Cheats komplett ausschalten", "Cheats verschwinden vom Startbildschirm und aus den Einstellungen");
        w("fr", "Afficher les autres versions 32/64 bits", "Dans Versions, afficher aussi les versions non recommandées ou non prises en charge sur ce téléphone", "Désactiver complètement la triche", "La triche disparaît de l'écran d'accueil et des paramètres");
        w("es", "Mostrar otras versiones de 32/64 bits", "En Versiones, mostrar también las versiones no recomendadas o no compatibles con este teléfono", "Desactivar los trucos por completo", "Los trucos desaparecen de la pantalla de inicio y de los ajustes");
        w("it", "Mostra altre versioni a 32/64 bit", "In Versioni, mostra anche le versioni non consigliate o non supportate su questo telefono", "Disattiva completamente i trucchi", "I trucchi spariscono dalla schermata iniziale e dalle impostazioni");
        w("pt", "Mostrar outras versões de 32/64 bits", "Em Versões, mostrar também as versões não recomendadas ou não compatíveis com este celular", "Desativar as trapaças por completo", "As trapaças somem da tela inicial e das configurações");
        w("tr", "Diğer 32/64 bit sürümleri göster", "Sürümler'de bu telefon için önerilmeyen veya desteklenmeyen sürümleri de göster", "Hileleri tamamen kapat", "Hileler başlangıç ekranından ve ayarlardan kaldırılır");
        w("ja", "他の32/64ビット版を表示", "「バージョン」に、この端末でおすすめでない・非対応のバージョンも表示します", "チートを完全にオフにする", "スタート画面と設定からチートが表示されなくなります");
        w("ko", "다른 32/64비트 버전 표시", "버전 목록에 이 휴대폰에서 권장되지 않거나 지원되지 않는 버전도 표시합니다", "치트 완전히 끄기", "시작 화면과 설정에서 치트가 사라집니다");
        w("zh-CN", "显示其他 32/64 位版本", "在“版本”中也显示此手机不推荐或不支持的版本", "完全关闭作弊", "作弊将从开始界面和设置中消失");
        w("zh-TW", "顯示其他 32/64 位元版本", "在「版本」中也顯示此手機不建議或不支援的版本", "完全關閉作弊", "作弊將從開始畫面和設定中消失");
        w("ar", "إظهار إصدارات 32/64 بت الأخرى", "إظهار الإصدارات غير الموصى بها أو غير المدعومة على هذا الهاتف أيضًا في قائمة الإصدارات", "إيقاف الغش نهائيًا", "يختفي الغش من شاشة البداية ومن الإعدادات");
        w("hi", "अन्य 32/64-बिट संस्करण दिखाएँ", "संस्करणों में वे संस्करण भी दिखाएँ जो इस फ़ोन के लिए सुझाए नहीं गए या समर्थित नहीं हैं", "चीट्स पूरी तरह बंद करें", "चीट्स स्टार्ट स्क्रीन और सेटिंग्स से हट जाएँगे");
        w("id", "Tampilkan versi 32/64-bit lainnya", "Di Versi, tampilkan juga versi yang tidak disarankan atau tidak didukung di ponsel ini", "Matikan cheat sepenuhnya", "Cheat hilang dari layar awal dan dari pengaturan");
        w("vi", "Hiện các phiên bản 32/64-bit khác", "Trong Phiên bản, hiện cả các bản không được đề xuất hoặc không hỗ trợ trên điện thoại này", "Tắt hoàn toàn gian lận", "Mục gian lận sẽ biến mất khỏi màn hình chính và phần cài đặt");
        w("th", "แสดงเวอร์ชัน 32/64 บิตอื่น", "ในหน้าเวอร์ชัน แสดงเวอร์ชันที่ไม่แนะนำหรือไม่รองรับบนโทรศัพท์นี้ด้วย", "ปิดสูตรโกงทั้งหมด", "สูตรโกงจะหายไปจากหน้าเริ่มต้นและการตั้งค่า");
        w("nl", "Andere 32/64-bitversies tonen", "Bij Versies ook versies tonen die niet aanbevolen of niet ondersteund zijn op deze telefoon", "Cheats volledig uitschakelen", "Cheats verdwijnen van het startscherm en uit de instellingen");
        w("cs", "Zobrazit jiné verze 32/64 bit", "Ve Verzích zobrazit i verze nedoporučené nebo nepodporované v tomto telefonu", "Úplně vypnout cheaty", "Cheaty zmizí z úvodní obrazovky i z nastavení");
        w("sk", "Zobraziť iné verzie 32/64 bit", "Vo Verziách zobraziť aj verzie neodporúčané alebo nepodporované v tomto telefóne", "Úplne vypnúť cheaty", "Cheaty zmiznú z úvodnej obrazovky aj z nastavení");
        w("hu", "Más 32/64 bites verziók mutatása", "A Verziók között a telefonon nem ajánlott vagy nem támogatott verziók is látszanak", "Csalások teljes kikapcsolása", "A csalások eltűnnek a kezdőképernyőről és a beállításokból");
        w("ro", "Arată alte versiuni pe 32/64 de biți", "În Versiuni, arată și versiunile nerecomandate sau neacceptate pe acest telefon", "Dezactivează complet trișatul", "Trișatul dispare din ecranul de start și din setări");
        w("sv", "Visa andra 32/64-bitarsversioner", "Visa även versioner som inte rekommenderas eller inte stöds på den här telefonen under Versioner", "Stäng av fusk helt", "Fusk försvinner från startskärmen och inställningarna");
        w("da", "Vis andre 32/64-bit-versioner", "Vis også versioner, der ikke anbefales eller ikke understøttes på denne telefon, under Versioner", "Slå snyd helt fra", "Snyd forsvinder fra startskærmen og indstillingerne");
        w("nb", "Vis andre 32/64-biters versjoner", "Vis også versjoner som ikke anbefales eller ikke støttes på denne telefonen, under Versjoner", "Slå juks helt av", "Juks forsvinner fra startskjermen og innstillingene");
        w("fi", "Näytä muut 32/64-bittiset versiot", "Näytä Versioissa myös versiot, joita ei suositella tai tueta tässä puhelimessa", "Poista huijaukset kokonaan käytöstä", "Huijaukset katoavat aloitusnäytöltä ja asetuksista");
        w("el", "Εμφάνιση άλλων εκδόσεων 32/64-bit", "Στις Εκδόσεις εμφανίζονται και εκδόσεις που δεν προτείνονται ή δεν υποστηρίζονται σε αυτό το κινητό", "Πλήρης απενεργοποίηση κόλπων", "Τα κόλπα εξαφανίζονται από την αρχική οθόνη και τις ρυθμίσεις");
        w("bg", "Показване на други версии 32/64-bit", "Във „Версии“ се показват и версии, непрепоръчани или неподдържани на този телефон", "Пълно изключване на чийтовете", "Чийтовете изчезват от началния екран и от настройките");
        w("sr", "Prikaži druge verzije 32/64-bit", "U Verzijama prikaži i verzije koje nisu preporučene ili nisu podržane na ovom telefonu", "Потпуно искључи чит", "Чит нестаје са почетног екрана и из подешавања");
        w("hr", "Prikaži druge verzije 32/64-bit", "U Verzijama prikaži i verzije koje nisu preporučene ili nisu podržane na ovom telefonu", "Potpuno isključi varanje", "Varanje nestaje s početnog zaslona i iz postavki");
        // 10 pierwszych jezykow - tabela glowna (bez niej t() zwraca sam klucz), reszta - dodatkowe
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
