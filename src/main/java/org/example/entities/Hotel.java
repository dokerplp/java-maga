package org.example.entities;

import org.instancio.Instancio;

import static org.instancio.Select.field;

public record Hotel(String name, String address) {

    public static Hotel generate() {
        return Instancio.of(Hotel.class)
                .generate(field(Hotel::name), gen -> gen.oneOf(
                        "Grand Plaza Hotel",
                        "Oceanview Resort",
                        "Mountain Peak Inn",
                        "Sunset Boulevard Hotel",
                        "Royal Garden Resort",
                        "Seaside Paradise Hotel",
                        "Urban Boutique Hotel",
                        "Lakeside Retreat",
                        "Historic Central Hotel",
                        "Skyline Luxury Resort",
                        "Palm Tree Inn",
                        "Metropolitan Hotel",
                        "Tranquil Bay Resort",
                        "City Center Hotel",
                        "Golden Sands Resort",
                        "Heritage Manor Hotel",
                        "Blue Lagoon Inn",
                        "Downtown Plaza Hotel",
                        "Scenic Valley Resort",
                        "Elegant Suites Hotel")
                ).generate(field(Hotel::address), gen -> gen.oneOf(
                        "123 Broadway, New York, NY 10001",
                        "456 5th Avenue, New York, NY 10018",
                        "789 Park Avenue, New York, NY 10021",
                        "321 Lexington Avenue, New York, NY 10016",
                        "654 Madison Avenue, New York, NY 10022",
                        "987 6th Avenue, New York, NY 10011",
                        "147 Central Park West, New York, NY 10023",
                        "258 Riverside Drive, New York, NY 10025",
                        "369 Amsterdam Avenue, New York, NY 10024",
                        "753 West End Avenue, New York, NY 10025",
                        "159 East 42nd Street, New York, NY 10017",
                        "357 East 34th Street, New York, NY 10016",
                        "246 West 23rd Street, New York, NY 10011",
                        "135 West 12th Street, New York, NY 10014",
                        "246 East 67th Street, New York, NY 10065",
                        "159 West 86th Street, New York, NY 10024",
                        "357 East 102nd Street, New York, NY 10029",
                        "468 Columbus Avenue, New York, NY 10024",
                        "579 Amsterdam Avenue, New York, NY 10024",
                        "680 1st Avenue, New York, NY 10016")
                ).create();
    }

}
