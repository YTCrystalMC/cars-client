package com.crystalmc.carsclient;

import java.util.HashMap;

/** Usuwanie pozostalosci po oryginalnej grze (Pozostalosci.java). Brakujace jezyki - po angielsku. */
final class TekstyPozostalosci {
    private TekstyPozostalosci() {}

    private static final String[] KLUCZE = {"left_title", "left_desc", "left_btn", "left_found", "left_where", "left_copy_yes", "left_copy_no", "left_none", "left_done", "left_ours", "left_pc", "block_app"};
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == KLUCZE.length) M.put(kod, s);
    }

    static void dodaj() {
        w("en", "Remove leftovers of the original game",
                "Finds and removes a hidden copy of the Gameloft game that blocks installing 1.3.4d",
                "Find and remove leftovers",
                "Found the original Cars game. Uninstalling it also deletes its progress from this phone.",
                "It is installed for phone user: %s (0 = main; other = cloned apps, work profile or Secure Folder).",
                "Your save is already copied to Cars Client (%s).",
                "The save of this game has NOT been copied yet. Copy it first if you want to keep it.",
                "No leftovers of the original game found.\n\nIf 1.3.4d still does not install, check Secure Folder and cloned apps on this phone.",
                "The original game is gone. You can now install Cars 1.3.4d.",
                "Cars 1.3.4d by YTCrystalMC is already installed – there is nothing to remove.",
                "Turn on USB debugging, connect the phone to a computer with ADB and run:",
                "Another app blocks the installation: %s");
        w("pl", "Usuń pozostałości po oryginalnej grze",
                "Znajduje i usuwa ukrytą kopię gry Gameloftu, która blokuje instalację 1.3.4d",
                "Znajdź i usuń pozostałości",
                "Znaleziono oryginalną grę Cars. Odinstalowanie usunie też jej postęp z tego telefonu.",
                "Jest zainstalowana u użytkownika telefonu: %s (0 = główny; inny = klon aplikacji, profil służbowy albo Bezpieczny folder).",
                "Twój zapis jest już skopiowany do Cars Client (%s).",
                "Zapis z tej gry NIE został jeszcze skopiowany. Jeśli chcesz go zachować, najpierw go skopiuj.",
                "Nie znaleziono pozostałości po oryginalnej grze.\n\nJeśli 1.3.4d nadal się nie instaluje, sprawdź Bezpieczny folder i klony aplikacji na tym telefonie.",
                "Oryginalna gra usunięta. Możesz teraz zainstalować Cars 1.3.4d.",
                "Cars 1.3.4d od YTCrystalMC jest już zainstalowane – nie ma czego usuwać.",
                "Włącz debugowanie USB, podłącz telefon do komputera z ADB i wpisz:",
                "Instalację blokuje inna aplikacja: %s");
        w("ru", "Удалить остатки оригинальной игры",
                "Находит и удаляет скрытую копию игры Gameloft, которая мешает установить 1.3.4d",
                "Найти и удалить остатки",
                "Найдена оригинальная игра Cars. При удалении сотрётся и её прогресс на этом телефоне.",
                "Установлена у пользователя телефона: %s (0 = основной; другой = клон приложения, рабочий профиль или защищённая папка).",
                "Сохранение уже скопировано в Cars Client (%s).",
                "Сохранение этой игры ещё НЕ скопировано. Если оно нужно, сначала скопируйте его.",
                "Остатков оригинальной игры не найдено.\n\nЕсли 1.3.4d всё равно не устанавливается, проверьте защищённую папку и клоны приложений.",
                "Оригинальная игра удалена. Теперь можно установить Cars 1.3.4d.",
                "Cars 1.3.4d от YTCrystalMC уже установлена — удалять нечего.",
                "Включите отладку по USB, подключите телефон к компьютеру с ADB и выполните:",
                "Установку блокирует другое приложение: %s");
        w("uk", "Видалити залишки оригінальної гри",
                "Знаходить і видаляє приховану копію гри Gameloft, яка заважає встановити 1.3.4d",
                "Знайти й видалити залишки",
                "Знайдено оригінальну гру Cars. Видалення зітре і її прогрес на цьому телефоні.",
                "Встановлена в користувача телефона: %s (0 = основний; інший = клон застосунку, робочий профіль або захищена папка).",
                "Збереження вже скопійовано до Cars Client (%s).",
                "Збереження цієї гри ще НЕ скопійовано. Якщо воно потрібне, спершу скопіюйте його.",
                "Залишків оригінальної гри не знайдено.\n\nЯкщо 1.3.4d усе одно не встановлюється, перевірте захищену папку та клони застосунків.",
                "Оригінальну гру видалено. Тепер можна встановити Cars 1.3.4d.",
                "Cars 1.3.4d від YTCrystalMC уже встановлено — видаляти нічого.",
                "Увімкніть налагодження USB, під’єднайте телефон до комп’ютера з ADB і виконайте:",
                "Встановлення блокує інший застосунок: %s");
        w("de", "Reste des Originalspiels entfernen",
                "Findet und entfernt eine versteckte Kopie des Gameloft-Spiels, die 1.3.4d blockiert",
                "Reste suchen und entfernen",
                "Das originale Cars-Spiel wurde gefunden. Beim Deinstallieren wird auch sein Fortschritt auf diesem Handy gelöscht.",
                "Installiert für Handy-Nutzer: %s (0 = Hauptnutzer; sonst = geklonte App, Arbeitsprofil oder Sicherer Ordner).",
                "Dein Spielstand ist schon in Cars Client kopiert (%s).",
                "Der Spielstand dieses Spiels wurde noch NICHT kopiert. Kopiere ihn zuerst, wenn du ihn behalten willst.",
                "Keine Reste des Originalspiels gefunden.\n\nFalls 1.3.4d sich trotzdem nicht installieren lässt, prüfe den Sicheren Ordner und geklonte Apps.",
                "Das Originalspiel ist entfernt. Du kannst jetzt Cars 1.3.4d installieren.",
                "Cars 1.3.4d von YTCrystalMC ist schon installiert – es gibt nichts zu entfernen.",
                "Schalte USB-Debugging ein, verbinde das Handy mit einem Computer mit ADB und führe aus:",
                "Eine andere App blockiert die Installation: %s");
        w("fr", "Supprimer les restes du jeu d'origine",
                "Trouve et supprime une copie cachée du jeu Gameloft qui bloque l'installation de la 1.3.4d",
                "Trouver et supprimer les restes",
                "Le jeu Cars d'origine a été trouvé. Le désinstaller efface aussi sa progression sur ce téléphone.",
                "Installé pour l'utilisateur du téléphone : %s (0 = principal ; autre = appli clonée, profil pro ou Dossier sécurisé).",
                "Ta sauvegarde est déjà copiée dans Cars Client (%s).",
                "La sauvegarde de ce jeu n'a PAS encore été copiée. Copie-la d'abord si tu veux la garder.",
                "Aucun reste du jeu d'origine trouvé.\n\nSi la 1.3.4d ne s'installe toujours pas, vérifie le Dossier sécurisé et les applis clonées.",
                "Le jeu d'origine est supprimé. Tu peux maintenant installer Cars 1.3.4d.",
                "Cars 1.3.4d de YTCrystalMC est déjà installé – rien à supprimer.",
                "Active le débogage USB, connecte le téléphone à un ordinateur avec ADB et lance :",
                "Une autre appli bloque l'installation : %s");
        w("es", "Eliminar restos del juego original",
                "Busca y elimina una copia oculta del juego de Gameloft que impide instalar la 1.3.4d",
                "Buscar y eliminar restos",
                "Se encontró el juego Cars original. Al desinstalarlo también se borra su progreso en este móvil.",
                "Instalado para el usuario del móvil: %s (0 = principal; otro = app clonada, perfil de trabajo o Carpeta segura).",
                "Tu partida ya está copiada en Cars Client (%s).",
                "La partida de este juego AÚN NO se ha copiado. Cópiala primero si quieres conservarla.",
                "No se encontraron restos del juego original.\n\nSi la 1.3.4d sigue sin instalarse, revisa la Carpeta segura y las apps clonadas.",
                "El juego original se ha eliminado. Ya puedes instalar Cars 1.3.4d.",
                "Cars 1.3.4d de YTCrystalMC ya está instalado: no hay nada que eliminar.",
                "Activa la depuración USB, conecta el móvil a un ordenador con ADB y ejecuta:",
                "Otra app bloquea la instalación: %s");
        w("it", "Rimuovi i resti del gioco originale",
                "Trova e rimuove una copia nascosta del gioco Gameloft che blocca l'installazione della 1.3.4d",
                "Trova e rimuovi i resti",
                "Trovato il gioco Cars originale. Disinstallandolo si cancellano anche i suoi progressi su questo telefono.",
                "Installato per l'utente del telefono: %s (0 = principale; altro = app clonata, profilo di lavoro o Area personale).",
                "Il tuo salvataggio è già copiato in Cars Client (%s).",
                "Il salvataggio di questo gioco NON è ancora stato copiato. Copialo prima, se vuoi tenerlo.",
                "Nessun resto del gioco originale trovato.\n\nSe la 1.3.4d non si installa ancora, controlla l'Area personale e le app clonate.",
                "Il gioco originale è stato rimosso. Ora puoi installare Cars 1.3.4d.",
                "Cars 1.3.4d di YTCrystalMC è già installato: non c'è nulla da rimuovere.",
                "Attiva il debug USB, collega il telefono a un computer con ADB ed esegui:",
                "Un'altra app blocca l'installazione: %s");
        w("pt", "Remover restos do jogo original",
                "Encontra e remove uma cópia oculta do jogo da Gameloft que impede instalar a 1.3.4d",
                "Encontrar e remover restos",
                "O jogo Cars original foi encontrado. Desinstalar também apaga o progresso dele neste celular.",
                "Instalado para o usuário do celular: %s (0 = principal; outro = app clonado, perfil de trabalho ou Pasta Segura).",
                "Seu save já foi copiado para o Cars Client (%s).",
                "O save deste jogo ainda NÃO foi copiado. Copie antes se quiser guardá-lo.",
                "Nenhum resto do jogo original encontrado.\n\nSe a 1.3.4d ainda não instalar, verifique a Pasta Segura e os apps clonados.",
                "O jogo original foi removido. Agora você pode instalar o Cars 1.3.4d.",
                "O Cars 1.3.4d do YTCrystalMC já está instalado – não há nada para remover.",
                "Ative a depuração USB, conecte o celular a um computador com ADB e execute:",
                "Outro app bloqueia a instalação: %s");
        w("tr", "Orijinal oyunun kalıntılarını kaldır",
                "1.3.4d kurulumunu engelleyen gizli Gameloft oyunu kopyasını bulur ve kaldırır",
                "Kalıntıları bul ve kaldır",
                "Orijinal Cars oyunu bulundu. Kaldırmak bu telefondaki ilerlemesini de siler.",
                "Şu telefon kullanıcısında kurulu: %s (0 = ana; diğer = klon uygulama, iş profili veya Güvenli Klasör).",
                "Kaydın zaten Cars Client'a kopyalandı (%s).",
                "Bu oyunun kaydı henüz KOPYALANMADI. Saklamak istiyorsan önce kopyala.",
                "Orijinal oyundan kalıntı bulunamadı.\n\n1.3.4d hâlâ kurulmuyorsa Güvenli Klasör'ü ve klon uygulamaları kontrol et.",
                "Orijinal oyun kaldırıldı. Artık Cars 1.3.4d'yi kurabilirsin.",
                "YTCrystalMC'nin Cars 1.3.4d sürümü zaten kurulu – kaldırılacak bir şey yok.",
                "USB hata ayıklamayı aç, telefonu ADB bulunan bir bilgisayara bağla ve çalıştır:",
                "Kurulumu başka bir uygulama engelliyor: %s");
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
            if (s == null) s = en;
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
