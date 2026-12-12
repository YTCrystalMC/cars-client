package com.crystalmc.carsclient;

import java.util.HashMap;

/** Przenoszenie zapisu ze starszej wersji gry do nowszej (Zapisy). Brakujace jezyki - po angielsku. */
final class TekstyPrzenies {
    private TekstyPrzenies() {}

    private static final String[] KLUCZE = {"save_move", "save_move_desc", "save_move_confirm", "save_move_done", "save_move_pick"};
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == KLUCZE.length) M.put(kod, s);
    }

    static void dodaj() {
        w("en", "Move save to a newer version",
                "Take your progress from an older Cars to a newer one – like a real game update",
                "Your save from %1$s will replace the save in %2$s.\n\nThe current save of %2$s is first put in its automatic backups. A save from a newer version cannot be moved back to an older one.",
                "Save moved to %s",
                "From which version?");
        w("pl", "Przenieś zapis do nowszej wersji",
                "Przenieś postęp ze starszego Cars do nowszego – jak w prawdziwej aktualizacji gry",
                "Zapis z %1$s zastąpi zapis w %2$s.\n\nObecny zapis %2$s najpierw trafi do jego kopii automatycznych. Zapisu z nowszej wersji nie da się przenieść z powrotem do starszej.",
                "Zapis przeniesiony do %s",
                "Z której wersji?");
        w("ru", "Перенести сохранение в новую версию",
                "Перенесите прогресс из старой версии Cars в новую – как при настоящем обновлении игры",
                "Сохранение из %1$s заменит сохранение в %2$s.\n\nТекущее сохранение %2$s сначала попадёт в его автоматические копии. Сохранение из новой версии нельзя перенести обратно в старую.",
                "Сохранение перенесено в %s",
                "Из какой версии?");
        w("uk", "Перенести збереження в нову версію",
                "Перенесіть прогрес зі старішої версії Cars у новішу – як під час справжнього оновлення гри",
                "Збереження з %1$s замінить збереження в %2$s.\n\nПоточне збереження %2$s спершу потрапить до його автоматичних копій. Збереження з новішої версії не можна перенести назад у старішу.",
                "Збереження перенесено в %s",
                "З якої версії?");
        w("de", "Spielstand in neuere Version übertragen",
                "Übertrage deinen Fortschritt aus einem älteren Cars in ein neueres – wie bei einem echten Update",
                "Der Spielstand aus %1$s ersetzt den Spielstand in %2$s.\n\nDer aktuelle Spielstand von %2$s kommt vorher in dessen automatische Sicherungen. Ein Spielstand aus einer neueren Version kann nicht zurück in eine ältere übertragen werden.",
                "Spielstand übertragen nach %s",
                "Aus welcher Version?");
        w("fr", "Transférer la sauvegarde vers une version plus récente",
                "Transférez votre progression d’un ancien Cars vers un plus récent – comme une vraie mise à jour",
                "La sauvegarde de %1$s remplacera celle de %2$s.\n\nLa sauvegarde actuelle de %2$s est d’abord placée dans ses sauvegardes automatiques. Une sauvegarde d’une version plus récente ne peut pas revenir vers une plus ancienne.",
                "Sauvegarde transférée vers %s",
                "Depuis quelle version ?");
        w("es", "Pasar partida a una versión más nueva",
                "Lleva tu progreso de un Cars antiguo a uno más nuevo, como en una actualización real",
                "La partida de %1$s reemplazará la partida de %2$s.\n\nLa partida actual de %2$s se guarda antes en sus copias automáticas. Una partida de una versión más nueva no se puede pasar a una más antigua.",
                "Partida pasada a %s",
                "¿Desde qué versión?");
        w("it", "Trasferisci salvataggio a una versione più nuova",
                "Porta i tuoi progressi da un Cars più vecchio a uno più nuovo, come in un vero aggiornamento",
                "Il salvataggio di %1$s sostituirà quello di %2$s.\n\nIl salvataggio attuale di %2$s viene prima messo nei suoi backup automatici. Un salvataggio di una versione più nuova non può tornare a una più vecchia.",
                "Salvataggio trasferito in %s",
                "Da quale versione?");
        w("pt", "Transferir progresso para versão mais nova",
                "Leve seu progresso de um Cars mais antigo para um mais novo, como numa atualização de verdade",
                "O progresso de %1$s substituirá o progresso em %2$s.\n\nO progresso atual de %2$s vai antes para os backups automáticos dele. Um progresso de uma versão mais nova não pode voltar para uma mais antiga.",
                "Progresso transferido para %s",
                "De qual versão?");
        w("tr", "Kaydı yeni sürüme taşı",
                "İlerlemeni eski bir Cars sürümünden yenisine taşı – gerçek bir güncelleme gibi",
                "%1$s kaydı, %2$s içindeki kaydın yerini alacak.\n\n%2$s için mevcut kayıt önce otomatik yedeklerine konur. Yeni bir sürümün kaydı eski bir sürüme geri taşınamaz.",
                "Kayıt %s sürümüne taşındı",
                "Hangi sürümden?");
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
