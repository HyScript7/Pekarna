package io.github.hyscript7;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

public class Student extends Thread {
    private static final Logger log = LoggerFactory.getLogger(Student.class);
    private static final Map<Integer, String> nazvyAkci = Map.of(
            1, "Vem jeden koláč a sněž ho", 4, "Vem jeden koláč sněž ho",
            2, "Přidej ještě jeden koláč k požadovanému počtu",
            3, "Počkej 5 sekund",
            5, "Vymanifestuj nový koláč do vitríny",
            6, "Nic"
    );
    private static final AtomicBoolean kolaceDosli = new AtomicBoolean(false);

    private final String jmeno;
    private final Vitrina vitrina;
    private int kolikKolacuChci;
    private int kolikKolacuJsemJizZval;
    private int pocetPokusu;

    public Student(String jmeno, Vitrina vitrina) {
        super(jmeno);
        setDaemon(true);
        this.jmeno = jmeno;
        this.vitrina = vitrina;
        this.kolikKolacuChci = 3;
        this.kolikKolacuJsemJizZval = 0;
        this.pocetPokusu = 0;
    }

    @Override
    public void run() {
        final Random random = ThreadLocalRandom.current();
        while (kolikKolacuJsemJizZval < kolikKolacuChci && !isInterrupted()) {
            int hodKostkou = random.nextInt(1,7);
            int naZatacku = vitrina.ziskejPocetKolacu();
            switch (hodKostkou) {
                case 1, 4 -> {
                    if (!vitrina.odeberKolace(1)) {
                        log.info("Student {} hodil #1 a dokonal akci 'Vem jeden koláč a sněž ho'. Ve vitríně ale už žádné koláče nebyly. [Pokus #{} - {}/{} koláčů sněženo]", jmeno, pocetPokusu, kolikKolacuJsemJizZval, kolikKolacuChci);
                        kolaceDosli.set(true);
                        return;
                    }
                    kolikKolacuJsemJizZval++;
                    safeSleep(3);
                }
                case 2 -> {
                    kolikKolacuChci++;
                }
                case 3 -> {
                    safeSleep(5);
                }
                case 5 -> {
                    vitrina.pridejKolace(1);
                }
            }
            if (kolaceDosli.get()) {
                return;
            }
            log.info("Student {} hodil #{} a dokonal akci '{}'. Ve vitríně bylo na začátku tahu {} koláčů, aktuálně je tam {} koláčů. [Pokus #{} - {}/{} koláčů sněženo]", jmeno, hodKostkou, nazvyAkci.get(hodKostkou), naZatacku, vitrina.ziskejPocetKolacu(), pocetPokusu, kolikKolacuJsemJizZval, kolikKolacuChci);
            pocetPokusu++;
        }
    }

    public int getPocetPokusu() {
        return pocetPokusu;
    }

    public static boolean dosliKolace() {
        return kolaceDosli.get();
    }

    private void safeSleep(int sekundy) {
        try {
            Thread.sleep(sekundy * 1000L);
        } catch (InterruptedException e) {
            log.error("Spánek byl přerušen", e);
            interrupt();
        }
    }
}
