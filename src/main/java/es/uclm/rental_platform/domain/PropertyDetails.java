package es.uclm.rental_platform.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.List;

/**
 * Datos inmutables de una propiedad, agrupados para su creación.
 *
 * @param title título visible de la propiedad
 * @param description descripción de la propiedad
 * @param address dirección postal completa de la propiedad, incluida la ciudad
 * @param pricePerNight precio por noche
 * @param amenities descripción de las comodidades de la propiedad
 * @param type tipo de propiedad
 * @param instantBooking indica si se permite la reserva inmediata
 */
public final class PropertyDetails {
    private final String title;
    private final String description;
    private final String address;
    private final BigDecimal pricePerNight;
    private final String amenities;
    private final PropertyType type;
    private final boolean instantBooking;
    private final List<String> imagePaths;

    private PropertyDetails(Builder builder) {
        this.title = builder.title;
        this.description = builder.description;
        this.address = builder.address;
        this.pricePerNight = builder.pricePerNight;
        this.amenities = builder.amenities;
        this.type = Objects.requireNonNull(builder.type, "type must not be null");
        this.instantBooking = builder.instantBooking;
        this.imagePaths = List.copyOf(builder.imagePaths);
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public String address() {
        return address;
    }

    public BigDecimal pricePerNight() {
        return pricePerNight;
    }

    public String amenities() {
        return amenities;
    }

    public PropertyType type() {
        return type;
    }

    public boolean instantBooking() {
        return instantBooking;
    }

    public List<String> imagePaths() {
        return imagePaths;
    }

    /** Crea un builder para construir el comando de forma legible. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builder mutable; el comando construido es inmutable. */
    public static final class Builder {
        private String title;
        private String description;
        private String address;
        private BigDecimal pricePerNight;
        private String amenities;
        private PropertyType type;
        private boolean instantBooking;
        private List<String> imagePaths = List.of();

        private Builder() {
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder pricePerNight(BigDecimal pricePerNight) {
            this.pricePerNight = pricePerNight;
            return this;
        }

        public Builder amenities(String amenities) {
            this.amenities = amenities;
            return this;
        }

        public Builder type(PropertyType type) {
            this.type = type;
            return this;
        }

        public Builder instantBooking(boolean instantBooking) {
            this.instantBooking = instantBooking;
            return this;
        }

        public Builder imagePaths(List<String> imagePaths) {
            this.imagePaths = List.copyOf(imagePaths);
            return this;
        }

        public PropertyDetails build() {
            return new PropertyDetails(this);
        }
    }
}
