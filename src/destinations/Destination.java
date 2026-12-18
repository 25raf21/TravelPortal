package destinations;

import java.util.Objects;

public final class Destination {
    private final String code;
    private final String city;
    private final String country;

    public Destination(String code, String city, String country) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Airport code cannot be blank.");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City cannot be blank.");
        }
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Country cannot be blank.");
        }
        this.code = code.trim().toUpperCase();
        this.city = city.trim();
        this.country = country.trim();
    }

    public String getCode() {
        return code;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    @Override
    public String toString() {
        return city + ", " + code + ", " + country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Destination that)) return false;
        return code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
