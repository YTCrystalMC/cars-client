package com.crystalmc.carsclient;

import java.util.HashMap;

/** "Zapis w chmurze". Wersja probna: angielski i polski (reszta jezykow po zatwierdzeniu tekstow - do tego czasu angielski). */
final class TekstyChmura {
    private TekstyChmura() {}

    private static final HashMap<String, HashMap<String, String>> M = new HashMap<>();

    static void w(String kod, String... s) {
        HashMap<String, String> m = new HashMap<>();
        for (int i = 0; i + 1 < s.length; i += 2) m.put(s[i], s[i + 1]);
        M.put(kod, m);
    }

    static void dodaj() {
        w("en",
                "cl_name", "Cloud save", "cl_desc", "Play with one save on all your devices (Google Drive)",
                "cl_connect", "Connect Google account", "cl_connect_d", "The save is kept on your Google Drive, in the “Cars Client” folder.", "cl_disconnect", "Disconnect", "cl_nogms", "This device has no Google Play services, so a Google account can't be connected here.",
                "cl_disconnect_q", "Cloud save will be turned off on this device. Your saves stay on your Google Drive.",
                "cl_on", "Connected", "cl_last", "Last sync: %s",
                "cl_sync", "Cloud save in Cars %s", "cl_sync_d", "Off: the game works as before", "cl_sync_on", "On: the save is synced before the game starts",
                "cl_phone", "Save on this device", "cl_cloud", "Save in the cloud", "cl_this", "This device", "cl_used", "In use", "cl_send", "Send to cloud", "cl_get", "Download", "cl_empty", "The cloud is empty", "cl_empty_d", "Send a save from this device to start.",
                "cl_send_q", "The save from this device will become the cloud save on all your devices.", "cl_send_q2", "The current cloud save will stay on your Drive as an older version.",
                "cl_get_q", "The cloud save will replace the save on this device. The current one will go to My backups. Then you can change it and send it back to the cloud.",
                "cl_sent", "Sent to the cloud", "cl_got", "Downloaded to this device",
                "cl_locked", "You are playing the cloud save now. To change it, download it to the device, change it there and send it back to the cloud.",
                "cl_syncing", "Syncing your save…", "cl_checking", "Checking the cloud…", "cl_sending", "Sending to the cloud…", "cl_loading", "Loading the save…", "cl_skip", "Skip",
                "cl_which", "Which save do you want to play?", "cl_pick", "Choose",
                "cl_conflict", "Two different saves", "cl_conflict_d", "Two devices have different progress. Choose one – the other is kept as a backup.", "cl_later", "Decide later",
                "cl_offline", "No connection to the cloud",
                "cl_off", "Google account disconnected", "cl_off_d", "Connect it again in Cars Client → Saves → Cloud save.", "cl_play_now", "Play", "cl_retry", "Try again",
                "cl_open", "Open Cars Client", "cl_back", "Back to the game",
                "cl_head", "One save, all your devices",
                "cl_stays", "The save on this device stays as it is",
                "cl_change", "Change account",
                "cl_played", "Last played: %s",
                "cl_zip", "Import ZIP to cloud",
                "cl_zip_q", "This file will become the cloud save on all your devices. The save on this device will not change.",
                "cl_copies", "Copies on Google Drive",
                "cl_copies_d", "Older copies: %d",
                "cl_keep", "How many older copies to keep",
                "cl_keep_d", "From 0 to 10. A copy is made each time a changed save is sent.",
                "cl_keep_bad", "Enter a number from 0 to 10",
                "cl_keep_q", "Copies over the limit: %d. The oldest ones will be moved to the trash on your Google Drive.",
                "cl_save", "Save",
                "cl_saved", "Saved",
                "cl_current", "Current",
                "cl_restore", "Restore",
                "cl_restore_q", "This copy will become the cloud save on all your devices. The current one will stay as an older copy.",
                "cl_restored", "Restored",
                "cl_delete", "Delete",
                "cl_delete_q", "This copy will be moved to the trash on your Google Drive.",
                "cl_nocopies", "No older copies yet",
                "cl_unav", "Unavailable",
                "cl_nonet", "No internet", "cl_c", "Cloud",
                "cl_select", "Select Save",
                "cl_restart", "The game will restart with the save you choose.",
                "cl_isoff", "Turned off",
                "cl_isoff_d", "Turn on cloud save in Cars Client to play one save on all your devices.",
                "cl_never", "No save yet",
                "cl_today", "Today %s", "cl_local", "Local save", "cl_dev", "Device", "cl_refresh", "Check the cloud now",
                "cl_fresh", "Your save is up to date", "cl_newer", "There is a newer save in the cloud", "cl_newgot", "Newer save downloaded",
                "cl_conf_s", "You will choose one of them when you start the game.",
                "cl_now_c", "Now playing: cloud save", "cl_now_l", "Now playing: save on this device",
                "cl_phone_off", "The cloud save is waiting – you can choose it again when the cloud is available.",
                "saves_info", "Your progress is saved on this device. Export it to a ZIP file to keep a backup or to move it to another device.",
                "export_desc", "Create a file you can copy to another device",
                "cl_par", "Save from a device that was playing at the same time");
        w("pl",
                "cl_name", "Zapis w chmurze", "cl_desc", "Jeden zapis na wszystkich urządzeniach (Dysk Google)",
                "cl_connect", "Połącz konto Google", "cl_connect_d", "Zapis leży na Twoim Dysku Google, w folderze „Cars Client”.", "cl_disconnect", "Odłącz", "cl_nogms", "To urządzenie nie ma Usług Google Play, więc nie można tu połączyć konta Google.",
                "cl_disconnect_q", "Zapis w chmurze zostanie wyłączony na tym urządzeniu. Zapisy zostają na Twoim Dysku Google.",
                "cl_on", "Połączono", "cl_last", "Ostatnia synchronizacja: %s",
                "cl_sync", "Zapis w chmurze w Cars %s", "cl_sync_d", "Wyłączone: gra działa jak dotąd", "cl_sync_on", "Włączone: zapis synchronizuje się przed startem gry",
                "cl_phone", "Zapis na urządzeniu", "cl_cloud", "Zapis w chmurze", "cl_this", "To urządzenie", "cl_used", "Używany", "cl_send", "Wyślij do chmury", "cl_get", "Pobierz", "cl_empty", "Chmura jest pusta", "cl_empty_d", "Wyślij zapis z tego urządzenia, żeby zacząć.",
                "cl_send_q", "Zapis z tego urządzenia stanie się zapisem w chmurze na wszystkich Twoich urządzeniach.", "cl_send_q2", "Obecny zapis z chmury zostanie na Dysku jako starsza wersja.",
                "cl_get_q", "Zapis z chmury zastąpi zapis na tym urządzeniu. Obecny trafi do Moich kopii. Potem możesz go zmienić i wysłać z powrotem do chmury.",
                "cl_sent", "Wysłano do chmury", "cl_got", "Pobrano na urządzenie",
                "cl_locked", "Grasz teraz na zapisie z chmury. Żeby go zmienić, pobierz go na urządzenie, tam zmień i wyślij z powrotem do chmury.",
                "cl_syncing", "Synchronizuję zapis…", "cl_checking", "Sprawdzam chmurę…", "cl_sending", "Wysyłam do chmury…", "cl_loading", "Wczytuję zapis…", "cl_skip", "Pomiń",
                "cl_which", "Którym zapisem grasz?", "cl_pick", "Wybierz",
                "cl_conflict", "Dwa różne zapisy", "cl_conflict_d", "Na dwóch urządzeniach jest inny postęp. Wybierz jeden – drugi zostanie jako kopia.", "cl_later", "Zdecyduję później",
                "cl_offline", "Brak połączenia z chmurą",
                "cl_off", "Konto Google odłączone", "cl_off_d", "Połącz je ponownie: Cars Client → Zapisy → Zapis w chmurze.", "cl_play_now", "Graj", "cl_retry", "Spróbuj ponownie",
                "cl_open", "Otwórz Cars Client", "cl_back", "Wróć do gry",
                "cl_head", "Jeden zapis, wszystkie urządzenia",
                "cl_stays", "Zapis na tym urządzeniu zostaje bez zmian",
                "cl_change", "Zmień konto",
                "cl_played", "Ostatnio grane: %s",
                "cl_zip", "Importuj ZIP do chmury",
                "cl_zip_q", "Ten plik stanie się zapisem w chmurze na wszystkich Twoich urządzeniach. Zapis na urządzeniu się nie zmieni.",
                "cl_copies", "Kopie na Dysku Google",
                "cl_copies_d", "Starsze kopie: %d",
                "cl_keep", "Ile starszych kopii zostawiać",
                "cl_keep_d", "Od 0 do 10. Kopia powstaje przy każdym wysłaniu zmienionego zapisu.",
                "cl_keep_bad", "Wpisz liczbę od 0 do 10",
                "cl_keep_q", "Kopie ponad limit: %d. Najstarsze trafią do kosza na Twoim Dysku Google.",
                "cl_save", "Zapisz",
                "cl_saved", "Zapisano",
                "cl_current", "Obecny",
                "cl_restore", "Przywróć",
                "cl_restore_q", "Ta kopia stanie się zapisem w chmurze na wszystkich Twoich urządzeniach. Obecny zapis zostanie jako starsza kopia.",
                "cl_restored", "Przywrócono",
                "cl_delete", "Usuń",
                "cl_delete_q", "Ta kopia trafi do kosza na Twoim Dysku Google.",
                "cl_nocopies", "Nie ma jeszcze starszych kopii",
                "cl_unav", "Niedostępny",
                "cl_nonet", "Brak internetu", "cl_c", "Chmura",
                "cl_select", "Wybierz zapis",
                "cl_restart", "Gra uruchomi się ponownie z wybranym zapisem.",
                "cl_isoff", "Wyłączony",
                "cl_isoff_d", "Włącz zapis w chmurze w Cars Client, żeby grać jednym zapisem na wszystkich urządzeniach.",
                "cl_never", "Nie ma jeszcze zapisu",
                "cl_today", "Dziś %s", "cl_local", "Lokalny zapis", "cl_dev", "Urządzenie", "cl_refresh", "Sprawdź chmurę teraz",
                "cl_fresh", "Zapis jest aktualny", "cl_newer", "W chmurze jest nowszy zapis", "cl_newgot", "Pobrano nowszy zapis",
                "cl_conf_s", "Wybierzesz jeden z nich przy starcie gry.",
                "cl_now_c", "Grasz teraz: zapis w chmurze", "cl_now_l", "Grasz teraz: zapis na urządzeniu",
                "cl_phone_off", "Zapis z chmury czeka – wybierzesz go znowu, gdy chmura będzie dostępna.",
                "saves_info", "Twój postęp jest zapisany na tym urządzeniu. Wyeksportuj go do pliku ZIP, żeby mieć kopię albo przenieść go na inne urządzenie.",
                "export_desc", "Utwórz plik, który skopiujesz na inne urządzenie",
                "cl_par", "Zapis z urządzenia, na którym grano w tym samym czasie");
        TekstyChmuraSwiat.dodaj();
        HashMap<String, String> en = M.get("en");
        for (String k : en.keySet()) {
            String[] w = new String[Teksty.KODY.length];
            for (int i = 0; i < w.length; i++) {
                HashMap<String, String> m = M.get(Teksty.KODY[i]);
                String s = m == null ? null : m.get(k);
                w[i] = s != null ? s : en.get(k);
            }
            Teksty.d2(k, w);
        }
    }
}
