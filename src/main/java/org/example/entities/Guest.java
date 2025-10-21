package org.example.entities;

import lombok.With;
import org.instancio.Instancio;

import java.util.List;

import static org.instancio.Select.field;

@With
public record Guest(String name, String surname, String passport) {
    public static List<Guest> generate(int n) {
        return Instancio.ofList(Guest.class)
                .size(n)
                .generate(field(Guest::name), gen -> gen.oneOf(
                        "James", "Mary", "John", "Patricia", "Robert",
                        "Jennifer", "Michael", "Linda", "William", "Elizabeth",
                        "David", "Barbara", "Richard", "Susan", "Joseph",
                        "Jessica", "Thomas", "Sarah", "Charles", "Karen")
                ).generate(field(Guest::surname), gen -> gen.oneOf("Smith", "Johnson", "Williams", "Brown", "Jones",
                        "Garcia", "Miller", "Davis", "Rodriguez", "Martinez",
                        "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson",
                        "Thomas", "Taylor", "Moore", "Jackson", "Martin")
                ).generate(field(Guest::passport), gen -> gen.text().pattern("#d#d#d#d #d#d#d#d#d#d"))
                .create();
    }
}
