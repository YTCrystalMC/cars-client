package com.crystalmc.carsclient;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

/** Wysylanie zapisu do chmury po grze (gra daje znac ChmuraOdbiornik). Tylko wysyla: zapisu gry w tle nigdy nie podmienia. */
public final class ChmuraPraca extends JobService {
    static final int NR = 4101;

    static void zaplanuj(Context c) {
        try {
            JobInfo.Builder b = new JobInfo.Builder(NR, new ComponentName(c, ChmuraPraca.class))
                    .setMinimumLatency(4000).setPersisted(true).setBackoffCriteria(60000, JobInfo.BACKOFF_POLICY_EXPONENTIAL);
            // serwer probny jest na kablu USB - wtedy bez warunku internetu
            if (Dysk.probny(c) == null) b.setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY);
            else b.setOverrideDeadline(15000);
            if (((JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE)).schedule(b.build()) != JobScheduler.RESULT_SUCCESS) DziennikChmury.dopisz(c, "upload could not be planned");
        } catch (Throwable e) {
            DziennikChmury.dopisz(c, "upload could not be planned: " + DziennikChmury.blad(e));
        }
    }

    @Override
    public boolean onStartJob(final JobParameters jp) {
        final Context c = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean jeszcze = false;
                try {
                    Gra.wczytaj(c);
                    if (Chmura.wlaczona(c, Gra.P134) && Dysk.polaczony(c)) Chmura.synchronizuj(c, Gra.P134, null, true);
                } catch (Dysk.Odlaczone e) {     // od razu po wyjsciu z gry: zapis nie poszedl; reszte powie Start i okno przed gra
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                android.widget.Toast.makeText(c, Teksty.t(Gra.jezyk, "cl_off") + "\n" + TekstyGoogle.rozlaczone(true), android.widget.Toast.LENGTH_LONG).show();
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                } catch (Dysk.Pelno e) {         // brak miejsca na koncie: powtarzanie nic nie da, powie o tym Start i okno przed gra
                } catch (Chmura.NaEkranie e) {   // gracz szybko wrocil do gry - gra da znac, gdy znow z niej wyjdzie
                } catch (Throwable e) {
                    DziennikChmury.dopisz(c, "upload after the game will be tried again: " + e.getClass().getSimpleName());
                    jeszcze = true;
                }
                jobFinished(jp, jeszcze);
            }
        }, "cfal-chmura").start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters jp) {
        DziennikChmury.dopisz(getApplicationContext(), "upload stopped by the system" + (android.os.Build.VERSION.SDK_INT >= 31 ? ", reason " + jp.getStopReason() : ""));
        return true;
    }
}
