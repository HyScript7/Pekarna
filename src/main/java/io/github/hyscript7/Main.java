package io.github.hyscript7;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        Vitrina vitrina = new Vitrina(15);
        List<Student> studenti = Stream.of("Štefan", "Jára", "Kristián", "Honza", "Kuba").map(s -> new Student(s, vitrina)).toList();
        for (Student student : studenti) {
            student.start();
        }
        for (Student student : studenti) {
            try {
                student.join();
            } catch (InterruptedException e) {
                log.error("Přerušení při čekání na studenta {}", student.getName());
            }
        }
        if (Student.dosliKolace()) {
            log.error("Pekárna je prázdná, studenti zůstali hladoví.");
        } else {
            log.info("Všichni studenti získali své koláče.\n\n\nPočet koláčů ve vitríně: {}\nKolik pokusů studenti provedli: {} (Celkem {} pokusů)", vitrina.ziskejPocetKolacu(),
                    studenti.stream().map(s -> "Student{jmeno=" + s.getName() + ", pocetPokusu=" + s.getPocetPokusu() + "}").collect(Collectors.joining(", ")),
                    studenti.stream().mapToInt(Student::getPocetPokusu).sum());
        }
    }
}