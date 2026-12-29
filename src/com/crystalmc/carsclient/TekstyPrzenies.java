package com.crystalmc.carsclient;

import java.util.HashMap;

/** Przenoszenie zapisu miedzy wersjami gry (Zapisy): starsza -> nowsza oraz 1.3.4d -> 1.3.0v. Brakujace jezyki - po angielsku. */
final class TekstyPrzenies {
    private TekstyPrzenies() {}

    private static final String[] KLUCZE = {"save_move", "save_move_desc", "save_move_confirm", "save_move_done", "save_move_pick"};
    private static final HashMap<String, String[]> M = new HashMap<>();

    private static void w(String kod, String... s) {
        if (s.length == KLUCZE.length) M.put(kod, s);
    }

    static void dodaj() {
        w("en", "Move save between versions",
                "Take your progress from one installed Cars to another",
                "Your save from %1$s will replace the save in %2$s.\n\nThe current save of %2$s is first put in its automatic backups. Moving to an older version works only from 1.3.4d to 1.3.0v.",
                "Save moved to %s",
                "From which version?");
        w("pl", "Przenieś zapis między wersjami",
                "Przenieś postęp z jednej zainstalowanej wersji Cars do drugiej",
                "Zapis z %1$s zastąpi zapis w %2$s.\n\nObecny zapis %2$s najpierw trafi do jego kopii automatycznych. Do starszej wersji można przenieść tylko zapis z 1.3.4d do 1.3.0v.",
                "Zapis przeniesiony do %s",
                "Z której wersji?");
        w("ru", "Перенести сохранение между версиями",
                "Перенесите прогресс из одной установленной версии Cars в другую",
                "Сохранение из %1$s заменит сохранение в %2$s.\n\nТекущее сохранение %2$s сначала попадёт в его автоматические копии. В более старую версию можно перенести только сохранение из 1.3.4d в 1.3.0v.",
                "Сохранение перенесено в %s",
                "Из какой версии?");
        w("uk", "Перенести збереження між версіями",
                "Перенесіть прогрес з однієї встановленої версії Cars до іншої",
                "Збереження з %1$s замінить збереження в %2$s.\n\nПоточне збереження %2$s спершу потрапить до його автоматичних копій. До старішої версії можна перенести лише збереження з 1.3.4d до 1.3.0v.",
                "Збереження перенесено в %s",
                "З якої версії?");
        w("de", "Spielstand zwischen Versionen übertragen",
                "Übertrage deinen Fortschritt von einem installierten Cars in ein anderes",
                "Der Spielstand aus %1$s ersetzt den Spielstand in %2$s.\n\nDer aktuelle Spielstand von %2$s kommt vorher in dessen automatische Sicherungen. In eine ältere Version geht es nur von 1.3.4d nach 1.3.0v.",
                "Spielstand übertragen nach %s",
                "Aus welcher Version?");
        w("fr", "Transférer la sauvegarde entre versions",
                "Transférez votre progression d’un Cars installé vers un autre",
                "La sauvegarde de %1$s remplacera celle de %2$s.\n\nLa sauvegarde actuelle de %2$s est d’abord placée dans ses sauvegardes automatiques. Vers une version plus ancienne, seul le transfert de 1.3.4d vers 1.3.0v est possible.",
                "Sauvegarde transférée vers %s",
                "Depuis quelle version ?");
        w("es", "Pasar partida entre versiones",
                "Lleva tu progreso de un Cars instalado a otro",
                "La partida de %1$s reemplazará la partida de %2$s.\n\nLa partida actual de %2$s se guarda antes en sus copias automáticas. A una versión más antigua solo se puede pasar de 1.3.4d a 1.3.0v.",
                "Partida pasada a %s",
                "¿Desde qué versión?");
        w("it", "Trasferisci salvataggio tra versioni",
                "Porta i tuoi progressi da un Cars installato a un altro",
                "Il salvataggio di %1$s sostituirà quello di %2$s.\n\nIl salvataggio attuale di %2$s viene prima messo nei suoi backup automatici. Verso una versione più vecchia si può trasferire solo da 1.3.4d a 1.3.0v.",
                "Salvataggio trasferito in %s",
                "Da quale versione?");
        w("pt", "Transferir progresso entre versões",
                "Leve seu progresso de um Cars instalado para outro",
                "O progresso de %1$s substituirá o progresso em %2$s.\n\nO progresso atual de %2$s vai antes para os backups automáticos dele. Para uma versão mais antiga, só é possível transferir de 1.3.4d para 1.3.0v.",
                "Progresso transferido para %s",
                "De qual versão?");
        w("tr", "Kaydı sürümler arasında taşı",
                "İlerlemeni yüklü bir Cars sürümünden diğerine taşı",
                "%1$s kaydı, %2$s içindeki kaydın yerini alacak.\n\n%2$s için mevcut kayıt önce otomatik yedeklerine konur. Eski bir sürüme yalnızca 1.3.4d’den 1.3.0v’ye taşınabilir.",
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
