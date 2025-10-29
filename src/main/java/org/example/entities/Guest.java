package org.example.entities;

import org.instancio.Instancio;

import java.util.List;

import static org.instancio.Select.field;

public class Guest {
    private final String name;
    private final String surname;
    private final String passport;

    public Guest(String name, String surname, String passport) {
        this.name = name;
        this.surname = surname;
        this.passport = passport;
    }

    public static List<Guest> generate(int n) {
        return Instancio.ofList(Guest.class)
                .size(n)
                .generate(field(Guest::getName), gen -> gen.oneOf(
                        "James", "Mary", "John", "Patricia", "Robert",
                        "Jennifer", "Michael", "Linda", "William", "Elizabeth",
                        "David", "Barbara", "Richard", "Susan", "Joseph",
                        "Jessica", "Thomas", "Sarah", "Charles", "Karen")
                ).generate(field(Guest::getSurname), gen -> gen.oneOf("Smith", "Johnson", "Williams", "Brown", "Jones",
                        "Garcia", "Miller", "Davis", "Rodriguez", "Martinez",
                        "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson",
                        "Thomas", "Taylor", "Moore", "Jackson", "Martin")
                ).generate(field(Guest::getPassport), gen -> gen.text().pattern("#d#d#d#d #d#d#d#d#d#d"))
                .create();
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getPassport() {
        return passport;
    }
}
