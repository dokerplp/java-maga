package org.example.entities;

import org.instancio.Instancio;

import java.util.List;
import java.util.Map;

import static org.instancio.Select.all;

public class Hotel {
    private final String name;
    private final String address;

    public Hotel(String name, String address) {
        this.name = name;
        this.address = address;
    }

    private static final Map<String, String> HOTEL_ADDRESSES = Map.ofEntries(
            Map.entry("Grand Plaza Hotel", "123 Broadway, New York, NY 10001"),
            Map.entry("Oceanview Resort", "456 5th Avenue, New York, NY 10018"),
            Map.entry("Mountain Peak Inn", "789 Park Avenue, New York, NY 10021"),
            Map.entry("Sunset Boulevard Hotel", "321 Lexington Avenue, New York, NY 10016"),
            Map.entry("Royal Garden Resort", "654 Madison Avenue, New York, NY 10022"),
            Map.entry("Seaside Paradise Hotel", "987 6th Avenue, New York, NY 10011"),
            Map.entry("Urban Boutique Hotel", "147 Central Park West, New York, NY 10023"),
            Map.entry("Lakeside Retreat", "258 Riverside Drive, New York, NY 10025"),
            Map.entry("Historic Central Hotel", "369 Amsterdam Avenue, New York, NY 10024"),
            Map.entry("Skyline Luxury Resort", "753 West End Avenue, New York, NY 10025"),
            Map.entry("Palm Tree Inn", "159 East 42nd Street, New York, NY 10017"),
            Map.entry("Metropolitan Hotel", "357 East 34th Street, New York, NY 10016"),
            Map.entry("Tranquil Bay Resort", "246 West 23rd Street, New York, NY 10011"),
            Map.entry("City Center Hotel", "135 West 12th Street, New York, NY 10014"),
            Map.entry("Golden Sands Resort", "246 East 67th Street, New York, NY 10065"),
            Map.entry("Heritage Manor Hotel", "159 West 86th Street, New York, NY 10024"),
            Map.entry("Blue Lagoon Inn", "357 East 102nd Street, New York, NY 10029"),
            Map.entry("Downtown Plaza Hotel", "468 Columbus Avenue, New York, NY 10024"),
            Map.entry("Scenic Valley Resort", "579 Amsterdam Avenue, New York, NY 10024"),
            Map.entry("Elegant Suites Hotel", "680 1st Avenue, New York, NY 10016")
    );

    public static Hotel generate() {
        List<Hotel> hotels = HOTEL_ADDRESSES.entrySet().stream()
                .map(entry -> new Hotel(entry.getKey(), entry.getValue()))
                .toList();

        return Instancio.of(Hotel.class)
                .supply(all(Hotel.class), gen -> gen.oneOf(hotels))
                .create();
    }

    public String getAddress() {
        return address;
    }

    public String getName() {
        return name;
    }
}
