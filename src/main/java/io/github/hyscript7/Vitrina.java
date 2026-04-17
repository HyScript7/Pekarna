package io.github.hyscript7;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Vitrina {
    private static final Logger log = LoggerFactory.getLogger(Vitrina.class);

    private int pocetKolacu;

    public Vitrina(int pocetKolacu) {
        this.pocetKolacu = pocetKolacu;
    }

    public synchronized boolean odeberKolace(int pocetKolacu) {
        if (this.pocetKolacu < pocetKolacu) {
            log.debug("Vlákno {} se pokusilo odebrat {} koláčů ({})", Thread.currentThread().getName(), pocetKolacu, this.pocetKolacu);
            return false;
        }
        log.debug("Vlákno {} odebralo {} koláčů ({} -> {})", Thread.currentThread().getName(), pocetKolacu, this.pocetKolacu, this.pocetKolacu - pocetKolacu);
        this.pocetKolacu -= pocetKolacu;
        return true;
    }

    public synchronized void pridejKolace(int pocetKolacu) {
        log.debug("Vlákno {} přidalo {} koláčů ({} -> {})", Thread.currentThread().getName(), pocetKolacu, this.pocetKolacu, this.pocetKolacu + pocetKolacu);
        this.pocetKolacu += pocetKolacu;
    }

    public synchronized int ziskejPocetKolacu() {
        return pocetKolacu;
    }
}
