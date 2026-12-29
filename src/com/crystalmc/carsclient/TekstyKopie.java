package com.crystalmc.carsclient;

/**
 * LATKA 10b: teksty Kopii zapasowych i kopii z komputera (ADB) - 10 podstawowych jezykow
 * (kolejnosc jak w Teksty.d: en, pl, ru, uk, de, fr, es, it, pt, tr). Pozostale jezyki: TekstyKopieSwiat.
 * Zastepuje tez official_desc, shizuku_old i import_confirm (nowa metoda ADB, nowy ekran kopii).
 */
final class TekstyKopie {
    private TekstyKopie() {}

    static void dodaj() {
        Teksty.d2("backups", "Backups", "Kopie zapasowe", "Резервные копии", "Резервні копії", "Sicherungen", "Sauvegardes",
                "Copias de seguridad", "Backup", "Backups", "Yedekler");
        Teksty.d2("backups_desc", "Create, restore or delete backups of your progress", "Twórz, przywracaj i usuwaj kopie postępu",
                "Создание, восстановление и удаление копий прогресса", "Створення, відновлення та видалення копій прогресу",
                "Sicherungen deines Fortschritts erstellen, wiederherstellen oder löschen", "Créer, restaurer ou supprimer des sauvegardes de ta progression",
                "Crea, restaura o elimina copias de tu progreso", "Crea, ripristina o elimina i backup dei tuoi progressi",
                "Crie, restaure ou apague backups do seu progresso", "İlerlemenin yedeklerini oluştur, geri yükle veya sil");
        Teksty.d2("backups_info",
                "“My backups” are kept in Cars Client, so they stay even if you uninstall the game. Creating a backup closes the game for a moment to save your latest progress.",
                "„Moje kopie” są przechowywane w Cars Client, więc zostają nawet po odinstalowaniu gry. Tworzenie kopii na chwilę zamyka grę, żeby zapisać najnowszy postęp.",
                "«Мои копии» хранятся в Cars Client и остаются даже после удаления игры. При создании копии игра ненадолго закрывается, чтобы сохранить последний прогресс.",
                "«Мої копії» зберігаються в Cars Client і залишаються навіть після видалення гри. Під час створення копії гра ненадовго закривається, щоб зберегти останній прогрес.",
                "„Meine Sicherungen“ werden in Cars Client gespeichert und bleiben auch nach dem Deinstallieren des Spiels erhalten. Beim Erstellen wird das Spiel kurz geschlossen, damit der neueste Fortschritt gespeichert wird.",
                "« Mes sauvegardes » sont conservées dans Cars Client : elles restent même si tu désinstalles le jeu. Créer une sauvegarde ferme le jeu un instant pour enregistrer ta dernière progression.",
                "«Mis copias» se guardan en Cars Client, así que se conservan aunque desinstales el juego. Al crear una copia, el juego se cierra un momento para guardar tu último progreso.",
                "«I miei backup» sono conservati in Cars Client, quindi restano anche se disinstalli il gioco. Creare un backup chiude il gioco per un attimo per salvare i progressi più recenti.",
                "“Meus backups” ficam guardados no Cars Client, então continuam mesmo se você desinstalar o jogo. Criar um backup fecha o jogo por um momento para salvar seu progresso mais recente.",
                "“Yedeklerim” Cars Client içinde saklanır, oyunu kaldırsan bile kalır. Yedek oluşturmak en son ilerlemeni kaydetmek için oyunu kısa süreliğine kapatır.");
        Teksty.d2("backup_create", "Create backup now", "Utwórz kopię teraz", "Создать копию сейчас", "Створити копію зараз", "Jetzt sichern",
                "Créer une sauvegarde maintenant", "Crear copia ahora", "Crea backup ora", "Criar backup agora", "Şimdi yedek oluştur");
        Teksty.d2("backup_create_desc", "Saves your current progress as a new backup. You can give it a name.",
                "Zapisuje obecny postęp jako nową kopię. Możesz nadać jej nazwę.",
                "Сохраняет текущий прогресс как новую копию. Можно дать ей название.",
                "Зберігає поточний прогрес як нову копію. Можна дати їй назву.",
                "Speichert deinen aktuellen Fortschritt als neue Sicherung. Du kannst ihr einen Namen geben.",
                "Enregistre ta progression actuelle dans une nouvelle sauvegarde. Tu peux lui donner un nom.",
                "Guarda tu progreso actual como una copia nueva. Puedes ponerle un nombre.",
                "Salva i progressi attuali come nuovo backup. Puoi dargli un nome.",
                "Salva seu progresso atual como um novo backup. Você pode dar um nome a ele.",
                "Mevcut ilerlemeni yeni bir yedek olarak kaydeder. Ona bir ad verebilirsin.");
        Teksty.d2("backup_name_hint", "Name (optional)", "Nazwa (opcjonalnie)", "Название (необязательно)", "Назва (необов’язково)", "Name (optional)",
                "Nom (facultatif)", "Nombre (opcional)", "Nome (facoltativo)", "Nome (opcional)", "Ad (isteğe bağlı)");
        Teksty.d2("backup_created", "Backup created (%d files).", "Kopia utworzona (plików: %d).", "Копия создана (файлов: %d).",
                "Копію створено (файлів: %d).", "Sicherung erstellt (%d Dateien).", "Sauvegarde créée (%d fichiers).", "Copia creada (%d archivos).",
                "Backup creato (%d file).", "Backup criado (%d arquivos).", "Yedek oluşturuldu (%d dosya).");
        Teksty.d2("my_backups", "My backups", "Moje kopie", "Мои копии", "Мої копії", "Meine Sicherungen", "Mes sauvegardes", "Mis copias",
                "I miei backup", "Meus backups", "Yedeklerim");
        Teksty.d2("no_my_backups", "No backups yet. Tap “Create backup now”.", "Nie ma jeszcze kopii. Stuknij „Utwórz kopię teraz”.",
                "Копий пока нет. Нажмите «Создать копию сейчас».", "Копій поки немає. Натисніть «Створити копію зараз».",
                "Noch keine Sicherungen. Tippe auf „Jetzt sichern“.", "Aucune sauvegarde pour l'instant. Touche « Créer une sauvegarde maintenant ».",
                "Aún no hay copias. Toca «Crear copia ahora».", "Ancora nessun backup. Tocca «Crea backup ora».",
                "Ainda não há backups. Toque em “Criar backup agora”.", "Henüz yedek yok. “Şimdi yedek oluştur”a dokun.");
        Teksty.d2("auto_backups", "Automatic backups (in the game)", "Automatyczne kopie (w grze)", "Автокопии (в игре)", "Автокопії (у грі)",
                "Automatische Sicherungen (im Spiel)", "Sauvegardes automatiques (dans le jeu)", "Copias automáticas (en el juego)",
                "Backup automatici (nel gioco)", "Backups automáticos (no jogo)", "Otomatik yedekler (oyunda)");
        Teksty.d2("auto_backups_desc", "Made before every import or replace. The game keeps the last 5.",
                "Powstają przed każdym importem lub zastąpieniem. Gra trzyma 5 ostatnich.",
                "Создаются перед каждым импортом или заменой. Игра хранит 5 последних.",
                "Створюються перед кожним імпортом або заміною. Гра зберігає 5 останніх.",
                "Werden vor jedem Import oder Ersetzen erstellt. Das Spiel behält die letzten 5.",
                "Créées avant chaque import ou remplacement. Le jeu garde les 5 dernières.",
                "Se crean antes de cada importación o reemplazo. El juego guarda las 5 últimas.",
                "Creati prima di ogni importazione o sostituzione. Il gioco conserva gli ultimi 5.",
                "Feitos antes de cada importação ou substituição. O jogo guarda os 5 últimos.",
                "Her içe aktarma veya değiştirmeden önce alınır. Oyun son 5 tanesini saklar.");
        Teksty.d2("auto_before_import", "Before import", "Przed importem", "Перед импортом", "Перед імпортом", "Vor dem Import", "Avant l'import",
                "Antes de importar", "Prima dell'importazione", "Antes da importação", "İçe aktarmadan önce");
        Teksty.d2("auto_before_restore", "Before replace", "Przed zastąpieniem", "Перед заменой", "Перед заміною", "Vor dem Ersetzen",
                "Avant le remplacement", "Antes de reemplazar", "Prima della sostituzione", "Antes da substituição", "Değiştirmeden önce");
        Teksty.d2("files_count", "%d files", "plików: %d", "файлов: %d", "файлів: %d", "%d Dateien", "%d fichiers", "%d archivos", "%d file",
                "%d arquivos", "%d dosya");
        Teksty.d2("replace", "Replace current game with this backup", "Zastąp obecną grę tą kopią", "Заменить текущую игру этой копией",
                "Замінити поточну гру цією копією", "Aktuelles Spiel durch diese Sicherung ersetzen", "Remplacer le jeu actuel par cette sauvegarde",
                "Reemplazar el juego actual con esta copia", "Sostituisci il gioco attuale con questo backup", "Substituir o jogo atual por este backup",
                "Mevcut oyunu bu yedekle değiştir");
        Teksty.d2("backup_delete", "Delete backup", "Usuń kopię", "Удалить копию", "Видалити копію", "Sicherung löschen", "Supprimer la sauvegarde",
                "Eliminar copia", "Elimina backup", "Apagar backup", "Yedeği sil");
        Teksty.d2("backup_delete_confirm", "Delete the backup “%s”?\nThis cannot be undone.", "Usunąć kopię „%s”?\nTego nie da się cofnąć.",
                "Удалить копию «%s»?\nЭто нельзя отменить.", "Видалити копію «%s»?\nЦе не можна скасувати.",
                "Sicherung „%s“ löschen?\nDas kann nicht rückgängig gemacht werden.", "Supprimer la sauvegarde « %s » ?\nCette action est définitive.",
                "¿Eliminar la copia «%s»?\nNo se puede deshacer.", "Eliminare il backup «%s»?\nNon si può annullare.",
                "Apagar o backup “%s”?\nIsso não pode ser desfeito.", "“%s” yedeği silinsin mi?\nBu işlem geri alınamaz.");
        Teksty.d2("backup_deleted", "Backup deleted.", "Kopia usunięta.", "Копия удалена.", "Копію видалено.", "Sicherung gelöscht.",
                "Sauvegarde supprimée.", "Copia eliminada.", "Backup eliminato.", "Backup apagado.", "Yedek silindi.");
        Teksty.d2("save_to_mine", "Copy to My backups", "Skopiuj do Moich kopii", "Скопировать в «Мои копии»", "Скопіювати в «Мої копії»",
                "In „Meine Sicherungen“ kopieren", "Copier dans Mes sauvegardes", "Copiar a Mis copias", "Copia nei Miei backup",
                "Copiar para Meus backups", "Yedeklerime kopyala");
        Teksty.d2("copied_to_mine", "Copied to My backups.", "Skopiowano do Moich kopii.", "Скопировано в «Мои копии».", "Скопійовано в «Мої копії».",
                "In „Meine Sicherungen“ kopiert.", "Copiée dans Mes sauvegardes.", "Copiada a Mis copias.", "Copiato nei Miei backup.",
                "Copiado para Meus backups.", "Yedeklerime kopyalandı.");
        Teksty.d2("replace_title1", "Replace current game?", "Zastąpić obecną grę?", "Заменить текущую игру?", "Замінити поточну гру?",
                "Aktuelles Spiel ersetzen?", "Remplacer le jeu actuel ?", "¿Reemplazar el juego actual?", "Sostituire il gioco attuale?",
                "Substituir o jogo atual?", "Mevcut oyun değiştirilsin mi?");
        Teksty.d2("replace_step1",
                "Your current progress in the game will be replaced with the backup “%s”.\n\nBefore that, the game automatically keeps a copy of your current progress (Automatic backups).",
                "Obecny postęp w grze zostanie zastąpiony kopią „%s”.\n\nWcześniej gra automatycznie zachowa kopię obecnego postępu (Automatyczne kopie).",
                "Текущий прогресс в игре будет заменён копией «%s».\n\nПеред этим игра автоматически сохранит копию текущего прогресса (Автокопии).",
                "Поточний прогрес у грі буде замінено копією «%s».\n\nПеред цим гра автоматично збереже копію поточного прогресу (Автокопії).",
                "Dein aktueller Spielfortschritt wird durch die Sicherung „%s“ ersetzt.\n\nVorher behält das Spiel automatisch eine Kopie deines aktuellen Fortschritts (Automatische Sicherungen).",
                "Ta progression actuelle sera remplacée par la sauvegarde « %s ».\n\nAvant cela, le jeu garde automatiquement une copie de ta progression actuelle (Sauvegardes automatiques).",
                "Tu progreso actual se reemplazará con la copia «%s».\n\nAntes, el juego guarda automáticamente una copia de tu progreso actual (Copias automáticas).",
                "I progressi attuali saranno sostituiti dal backup «%s».\n\nPrima, il gioco conserva automaticamente una copia dei progressi attuali (Backup automatici).",
                "Seu progresso atual será substituído pelo backup “%s”.\n\nAntes disso, o jogo guarda automaticamente uma cópia do progresso atual (Backups automáticos).",
                "Oyundaki mevcut ilerlemen “%s” yedeğiyle değiştirilecek.\n\nÖnce oyun mevcut ilerlemenin bir kopyasını otomatik olarak saklar (Otomatik yedekler).");
        Teksty.d2("replace_title2", "Are you sure?", "Czy na pewno?", "Вы уверены?", "Ви впевнені?", "Bist du sicher?", "Tu es sûr ?",
                "¿Estás seguro?", "Sei sicuro?", "Tem certeza?", "Emin misin?");
        Teksty.d2("replace_step2",
                "Last warning: your current game progress will be overwritten.\nIf the game is running, it will be closed.\n\nDo you really want to do this?",
                "Ostatnie ostrzeżenie: obecny postęp w grze zostanie nadpisany.\nJeśli gra działa, zostanie zamknięta.\n\nNa pewno chcesz to zrobić?",
                "Последнее предупреждение: текущий прогресс игры будет перезаписан.\nЕсли игра запущена, она будет закрыта.\n\nВы действительно хотите это сделать?",
                "Останнє попередження: поточний прогрес гри буде перезаписано.\nЯкщо гра запущена, її буде закрито.\n\nВи справді хочете це зробити?",
                "Letzte Warnung: Dein aktueller Spielfortschritt wird überschrieben.\nLäuft das Spiel, wird es geschlossen.\n\nWillst du das wirklich tun?",
                "Dernier avertissement : ta progression actuelle sera écrasée.\nSi le jeu est ouvert, il sera fermé.\n\nVeux-tu vraiment continuer ?",
                "Último aviso: tu progreso actual se sobrescribirá.\nSi el juego está abierto, se cerrará.\n\n¿De verdad quieres hacerlo?",
                "Ultimo avviso: i progressi attuali verranno sovrascritti.\nSe il gioco è aperto, verrà chiuso.\n\nVuoi davvero farlo?",
                "Último aviso: seu progresso atual será sobrescrito.\nSe o jogo estiver aberto, ele será fechado.\n\nQuer mesmo fazer isso?",
                "Son uyarı: mevcut oyun ilerlemenin üzerine yazılacak.\nOyun açıksa kapatılacak.\n\nBunu gerçekten yapmak istiyor musun?");
        Teksty.d2("next", "Next", "Dalej", "Далее", "Далі", "Weiter", "Suivant", "Siguiente", "Avanti", "Próximo", "İleri");
        Teksty.d2("replace_yes", "Yes, replace", "Tak, zastąp", "Да, заменить", "Так, замінити", "Ja, ersetzen", "Oui, remplacer", "Sí, reemplazar",
                "Sì, sostituisci", "Sim, substituir", "Evet, değiştir");
        Teksty.d2("replaced", "Done! The game now has the progress from the backup (%d files).",
                "Gotowe! Gra ma teraz postęp z kopii (plików: %d).", "Готово! Теперь в игре прогресс из копии (файлов: %d).",
                "Готово! Тепер у грі прогрес із копії (файлів: %d).", "Fertig! Das Spiel hat jetzt den Fortschritt aus der Sicherung (%d Dateien).",
                "C'est fait ! Le jeu a maintenant la progression de la sauvegarde (%d fichiers).",
                "¡Listo! El juego tiene ahora el progreso de la copia (%d archivos).", "Fatto! Il gioco ora ha i progressi del backup (%d file).",
                "Pronto! O jogo agora tem o progresso do backup (%d arquivos).", "Tamam! Oyunda artık yedekteki ilerleme var (%d dosya).");

        // ---- kopia z oficjalnej gry przez komputer (ADB)
        Teksty.d2("method_pc", "Computer (ADB) – no root needed", "Komputer (ADB) – bez roota", "Компьютер (ADB) – без root",
                "Комп’ютер (ADB) – без root", "Computer (ADB) – ohne Root", "Ordinateur (ADB) – sans root", "Ordenador (ADB) – sin root",
                "Computer (ADB) – senza root", "Computador (ADB) – sem root", "Bilgisayar (ADB) – root gerekmez");
        Teksty.d2("pc_steps",
                "1. On this phone turn on USB debugging (Settings → Developer options).\n2. Connect the phone with a cable to a computer that has ADB (Android SDK Platform-Tools).\n3. On the computer open the command prompt (cmd) in the ADB folder and type:\n%s\n4. A backup window appears on the phone: leave the password empty and tap “Back up my data”.\n\nCars Client waits here and continues by itself.",
                "1. Na tym telefonie włącz Debugowanie USB (Ustawienia → Opcje programisty).\n2. Podłącz telefon kablem do komputera z ADB (Android SDK Platform-Tools).\n3. Na komputerze otwórz wiersz poleceń (cmd) w folderze z ADB i wpisz:\n%s\n4. Na telefonie pojawi się okno kopii zapasowej: zostaw puste hasło i stuknij „Utwórz kopię zapasową danych”.\n\nCars Client czeka tutaj i samo przejdzie dalej.",
                "1. На этом телефоне включите отладку по USB (Настройки → Для разработчиков).\n2. Подключите телефон кабелем к компьютеру с ADB (Android SDK Platform-Tools).\n3. На компьютере откройте командную строку (cmd) в папке ADB и введите:\n%s\n4. На телефоне появится окно резервного копирования: оставьте пароль пустым и нажмите «Создать резервную копию».\n\nCars Client ждёт здесь и продолжит само.",
                "1. На цьому телефоні увімкніть налагодження USB (Налаштування → Для розробників).\n2. Підключіть телефон кабелем до комп’ютера з ADB (Android SDK Platform-Tools).\n3. На комп’ютері відкрийте командний рядок (cmd) у папці ADB і введіть:\n%s\n4. На телефоні з’явиться вікно резервного копіювання: залиште пароль порожнім і натисніть «Створити резервну копію».\n\nCars Client чекає тут і продовжить саме.",
                "1. Aktiviere auf diesem Handy USB-Debugging (Einstellungen → Entwickleroptionen).\n2. Verbinde das Handy per Kabel mit einem Computer mit ADB (Android SDK Platform-Tools).\n3. Öffne am Computer die Eingabeaufforderung (cmd) im ADB-Ordner und gib ein:\n%s\n4. Auf dem Handy erscheint ein Sicherungsfenster: Lass das Passwort leer und tippe auf „Meine Daten sichern“.\n\nCars Client wartet hier und macht dann selbst weiter.",
                "1. Sur ce téléphone, active le débogage USB (Paramètres → Options pour les développeurs).\n2. Branche le téléphone avec un câble à un ordinateur qui a ADB (Android SDK Platform-Tools).\n3. Sur l'ordinateur, ouvre l'invite de commandes (cmd) dans le dossier d'ADB et tape :\n%s\n4. Une fenêtre de sauvegarde s'affiche sur le téléphone : laisse le mot de passe vide et touche « Sauvegarder mes données ».\n\nCars Client attend ici et continue tout seul.",
                "1. En este teléfono activa la depuración USB (Ajustes → Opciones de desarrollador).\n2. Conecta el teléfono con un cable a un ordenador con ADB (Android SDK Platform-Tools).\n3. En el ordenador abre el símbolo del sistema (cmd) en la carpeta de ADB y escribe:\n%s\n4. En el teléfono aparecerá una ventana de copia de seguridad: deja la contraseña vacía y toca «Crear copia de seguridad».\n\nCars Client espera aquí y continúa solo.",
                "1. Su questo telefono attiva il debug USB (Impostazioni → Opzioni sviluppatore).\n2. Collega il telefono con un cavo a un computer con ADB (Android SDK Platform-Tools).\n3. Sul computer apri il prompt dei comandi (cmd) nella cartella di ADB e digita:\n%s\n4. Sul telefono appare una finestra di backup: lascia la password vuota e tocca «Esegui backup dei dati».\n\nCars Client aspetta qui e prosegue da solo.",
                "1. Neste celular ative a depuração USB (Configurações → Opções do desenvolvedor).\n2. Conecte o celular com um cabo a um computador com ADB (Android SDK Platform-Tools).\n3. No computador abra o prompt de comando (cmd) na pasta do ADB e digite:\n%s\n4. Uma janela de backup vai aparecer no celular: deixe a senha vazia e toque em “Fazer backup dos meus dados”.\n\nO Cars Client espera aqui e continua sozinho.",
                "1. Bu telefonda USB hata ayıklamayı aç (Ayarlar → Geliştirici seçenekleri).\n2. Telefonu kabloyla ADB yüklü bir bilgisayara bağla (Android SDK Platform-Tools).\n3. Bilgisayarda ADB klasöründe komut istemini (cmd) aç ve şunu yaz:\n%s\n4. Telefonda bir yedekleme penceresi açılacak: şifreyi boş bırak ve “Verilerimi yedekle”ye dokun.\n\nCars Client burada bekler ve kendiliğinden devam eder.");
        Teksty.d2("pc_waiting", "⏳ Waiting for the command from the computer…", "⏳ Czekam na polecenie z komputera…", "⏳ Жду команду с компьютера…",
                "⏳ Чекаю на команду з комп’ютера…", "⏳ Warte auf den Befehl vom Computer…", "⏳ En attente de la commande depuis l'ordinateur…",
                "⏳ Esperando el comando del ordenador…", "⏳ In attesa del comando dal computer…", "⏳ Aguardando o comando do computador…",
                "⏳ Bilgisayardan komut bekleniyor…");
        Teksty.d2("pc_working", "⏳ Copying… confirm the backup window on the phone.", "⏳ Kopiowanie… potwierdź okno kopii zapasowej na telefonie.",
                "⏳ Копирование… подтвердите окно резервного копирования на телефоне.", "⏳ Копіювання… підтвердіть вікно резервного копіювання на телефоні.",
                "⏳ Kopiere… bestätige das Sicherungsfenster auf dem Handy.", "⏳ Copie… confirme la fenêtre de sauvegarde sur le téléphone.",
                "⏳ Copiando… confirma la ventana de copia en el teléfono.", "⏳ Copia in corso… conferma la finestra di backup sul telefono.",
                "⏳ Copiando… confirme a janela de backup no celular.", "⏳ Kopyalanıyor… telefondaki yedekleme penceresini onayla.");
        Teksty.d2("pc_copy", "Copy command", "Kopiuj polecenie", "Копировать команду", "Копіювати команду", "Befehl kopieren", "Copier la commande",
                "Copiar comando", "Copia comando", "Copiar comando", "Komutu kopyala");
        Teksty.d2("pc_copied", "Command copied.", "Polecenie skopiowane.", "Команда скопирована.", "Команду скопійовано.", "Befehl kopiert.",
                "Commande copiée.", "Comando copiado.", "Comando copiato.", "Comando copiado.", "Komut kopyalandı.");
        Teksty.d2("pc_error", "The command on the computer reported an error: %s", "Polecenie na komputerze zgłosiło błąd: %s",
                "Команда на компьютере сообщила об ошибке: %s", "Команда на комп’ютері повідомила про помилку: %s",
                "Der Befehl am Computer meldete einen Fehler: %s", "La commande sur l'ordinateur a signalé une erreur : %s",
                "El comando del ordenador informó de un error: %s", "Il comando sul computer ha segnalato un errore: %s",
                "O comando no computador informou um erro: %s", "Bilgisayardaki komut bir hata bildirdi: %s");

        // ---- zmienione stare teksty
        Teksty.d2("official_desc", "From the Gameloft version (root, Shizuku or computer)", "Z wersji Gameloft (root, Shizuku lub komputer)",
                "Из версии Gameloft (root, Shizuku или компьютер)", "З версії Gameloft (root, Shizuku або комп’ютер)",
                "Aus der Gameloft-Version (Root, Shizuku oder Computer)", "Depuis la version Gameloft (root, Shizuku ou ordinateur)",
                "Desde la versión de Gameloft (root, Shizuku u ordenador)", "Dalla versione Gameloft (root, Shizuku o computer)",
                "Da versão da Gameloft (root, Shizuku ou computador)", "Gameloft sürümünden (root, Shizuku veya bilgisayar)");
        Teksty.d2("shizuku_old", "Shizuku needs Android 7 or newer. Use Root or Computer (ADB).",
                "Shizuku wymaga Androida 7 lub nowszego. Użyj roota albo Komputera (ADB).",
                "Shizuku требует Android 7 или новее. Используйте root или «Компьютер (ADB)».",
                "Shizuku потребує Android 7 або новіший. Використайте root або «Комп’ютер (ADB)».",
                "Shizuku benötigt Android 7 oder neuer. Nutze Root oder Computer (ADB).",
                "Shizuku nécessite Android 7 ou plus récent. Utilise le root ou Ordinateur (ADB).",
                "Shizuku requiere Android 7 o superior. Usa root u Ordenador (ADB).",
                "Shizuku richiede Android 7 o superiore. Usa il root o Computer (ADB).",
                "O Shizuku exige Android 7 ou mais recente. Use root ou Computador (ADB).",
                "Shizuku için Android 7 veya üstü gerekir. Root veya Bilgisayar (ADB) kullan.");
        Teksty.d2("import_confirm",
                "Your current progress will be replaced with the save from this file.\nA backup of the current save is kept automatically (Backups → Automatic backups).\n\nContinue?",
                "Obecny postęp zostanie zastąpiony zapisem z tego pliku.\nKopia obecnego zapisu zostanie zachowana automatycznie (Kopie zapasowe → Automatyczne kopie).\n\nKontynuować?",
                "Текущий прогресс будет заменён сохранением из этого файла.\nКопия текущего сохранения создаётся автоматически (Резервные копии → Автокопии).\n\nПродолжить?",
                "Поточний прогрес буде замінено збереженням з цього файлу.\nКопія поточного збереження створюється автоматично (Резервні копії → Автокопії).\n\nПродовжити?",
                "Dein aktueller Fortschritt wird durch den Spielstand aus dieser Datei ersetzt.\nEine Sicherung wird automatisch behalten (Sicherungen → Automatische Sicherungen).\n\nFortfahren?",
                "Ta progression actuelle sera remplacée par la sauvegarde de ce fichier.\nUne copie est conservée automatiquement (Sauvegardes → Sauvegardes automatiques).\n\nContinuer ?",
                "Tu progreso actual se reemplazará por la partida de este archivo.\nSe guarda una copia automáticamente (Copias de seguridad → Copias automáticas).\n\n¿Continuar?",
                "I progressi attuali saranno sostituiti dal salvataggio di questo file.\nUna copia viene conservata automaticamente (Backup → Backup automatici).\n\nContinuare?",
                "Seu progresso atual será substituído pelo save deste arquivo.\nUma cópia é guardada automaticamente (Backups → Backups automáticos).\n\nContinuar?",
                "Mevcut ilerlemen bu dosyadaki kayıtla değiştirilecek.\nMevcut kaydın yedeği otomatik saklanır (Yedekler → Otomatik yedekler).\n\nDevam edilsin mi?");

        // LATKA 10b: pomiary 07.12 - nizsza rozdzielczosc NIE daje FPS (gra ograniczona procesorem)
        Teksty.d2("experimental",
                "EXPERIMENTAL – may be unstable.\nA lower resolution does NOT improve FPS: the game is limited by the processor, not the graphics (measured: the same FPS at 1080p and 360p). On some phones it is even slower. Recommended: Native.",
                "EKSPERYMENT – może działać niestabilnie.\nNiższa rozdzielczość NIE poprawia FPS: grę ogranicza procesor, a nie grafika (zmierzone: tyle samo FPS przy 1080p i 360p). Na niektórych telefonach jest nawet wolniej. Zalecane: Natywna.",
                "ЭКСПЕРИМЕНТ – может работать нестабильно.\nБолее низкое разрешение НЕ повышает FPS: игру ограничивает процессор, а не графика (измерено: одинаковый FPS при 1080p и 360p). На некоторых телефонах даже медленнее. Рекомендуется: Родное.",
                "ЕКСПЕРИМЕНТ – може працювати нестабільно.\nНижча роздільна здатність НЕ підвищує FPS: гру обмежує процесор, а не графіка (виміряно: однаковий FPS при 1080p і 360p). На деяких телефонах навіть повільніше. Рекомендовано: Рідна.",
                "EXPERIMENTELL – kann instabil sein.\nEine niedrigere Auflösung verbessert die FPS NICHT: Das Spiel wird vom Prozessor begrenzt, nicht von der Grafik (gemessen: gleiche FPS bei 1080p und 360p). Auf manchen Handys ist es sogar langsamer. Empfohlen: Nativ.",
                "EXPÉRIMENTAL – peut être instable.\nUne résolution plus basse n’améliore PAS les FPS : le jeu est limité par le processeur, pas par la carte graphique (mesuré : mêmes FPS en 1080p et en 360p). Sur certains téléphones, c’est même plus lent. Recommandé : Native.",
                "EXPERIMENTAL – puede ser inestable.\nUna resolución más baja NO mejora los FPS: el juego está limitado por el procesador, no por los gráficos (medido: mismos FPS a 1080p y a 360p). En algunos teléfonos incluso va más lento. Recomendado: Nativa.",
                "SPERIMENTALE – può essere instabile.\nUna risoluzione più bassa NON migliora gli FPS: il gioco è limitato dal processore, non dalla grafica (misurato: stessi FPS a 1080p e a 360p). Su alcuni telefoni è persino più lento. Consigliato: Nativa.",
                "EXPERIMENTAL – pode ser instável.\nUma resolução mais baixa NÃO melhora o FPS: o jogo é limitado pelo processador, não pelos gráficos (medido: mesmo FPS em 1080p e 360p). Em alguns telefones fica até mais lento. Recomendado: Nativa.",
                "DENEYSEL – kararsız olabilir.\nDüşük çözünürlük FPS’i ARTIRMAZ: oyunu grafik değil işlemci sınırlar (ölçüldü: 1080p ve 360p’de aynı FPS). Bazı telefonlarda daha da yavaş. Önerilen: Yerel.");

        Teksty.d2("advanced_desc",
                "Render resolution (experimental – does not improve FPS)",
                "Rozdzielczość renderowania (eksperyment – nie poprawia FPS)",
                "Разрешение рендеринга (эксперимент – не повышает FPS)",
                "Роздільна здатність рендерингу (експеримент – не підвищує FPS)",
                "Render-Auflösung (experimentell – verbessert die FPS nicht)",
                "Résolution de rendu (expérimental – n’améliore pas les FPS)",
                "Resolución de renderizado (experimental – no mejora los FPS)",
                "Risoluzione di rendering (sperimentale – non migliora gli FPS)",
                "Resolução de renderização (experimental – não melhora o FPS)",
                "İşleme çözünürlüğü (deneysel – FPS’i artırmaz)");

        // kody bledow kopii oficjalnej gry (PC / Shizuku): "cancelled" i "nosave"
        Teksty.d2("backup_cancelled",
                "The copy was cancelled on the phone – nothing was copied.\nTry again and tap “Back up my data” (leave the password empty).",
                "Kopia została anulowana na telefonie – nic nie skopiowano.\nSpróbuj jeszcze raz i stuknij „Utwórz kopię zapasową danych” (hasło zostaw puste).",
                "Копирование отменено на телефоне – ничего не скопировано.\nПопробуй ещё раз и нажми «Создать резервную копию» (пароль оставь пустым).",
                "Копіювання скасовано на телефоні – нічого не скопійовано.\nСпробуй ще раз і натисни «Створити резервну копію» (пароль залиш порожнім).",
                "Die Kopie wurde auf dem Handy abgebrochen – nichts wurde kopiert.\nVersuche es erneut und tippe auf „Meine Daten sichern“ (Passwort leer lassen).",
                "La copie a été annulée sur le téléphone – rien n’a été copié.\nRéessaie et appuie sur « Sauvegarder mes données » (laisse le mot de passe vide).",
                "La copia se canceló en el teléfono: no se copió nada.\nInténtalo de nuevo y toca «Crear copia de seguridad» (deja la contraseña vacía).",
                "La copia è stata annullata sul telefono – non è stato copiato nulla.\nRiprova e tocca «Esegui backup dei dati» (lascia vuota la password).",
                "A cópia foi cancelada no telefone – nada foi copiado.\nTente de novo e toque em “Fazer backup dos meus dados” (deixe a senha vazia).",
                "Kopyalama telefonda iptal edildi – hiçbir şey kopyalanmadı.\nTekrar dene ve “Verilerimi yedekle”ye dokun (şifreyi boş bırak).");
        Teksty.d2("backup_no_save",
                "The backup of the official game contains no save.\nOpen the official game, play for a moment, close it and try again.",
                "Kopia oficjalnej gry nie zawiera zapisu.\nOtwórz oficjalną grę, pograj chwilę, zamknij ją i spróbuj ponownie.",
                "В копии официальной игры нет сохранения.\nОткрой официальную игру, поиграй немного, закрой её и попробуй снова.",
                "У копії офіційної гри немає збереження.\nВідкрий офіційну гру, пограй трохи, закрий її і спробуй ще раз.",
                "Die Sicherung des offiziellen Spiels enthält keinen Spielstand.\nÖffne das offizielle Spiel, spiele kurz, schließe es und versuche es erneut.",
                "La copie du jeu officiel ne contient aucune sauvegarde.\nOuvre le jeu officiel, joue un moment, ferme-le et réessaie.",
                "La copia del juego oficial no contiene ninguna partida.\nAbre el juego oficial, juega un momento, ciérralo y vuelve a intentarlo.",
                "La copia del gioco ufficiale non contiene salvataggi.\nApri il gioco ufficiale, gioca un po’, chiudilo e riprova.",
                "A cópia do jogo oficial não contém save.\nAbra o jogo oficial, jogue um pouco, feche-o e tente de novo.",
                "Resmi oyunun yedeğinde kayıt yok.\nResmi oyunu aç, biraz oyna, kapat ve tekrar dene.");
    }
}
