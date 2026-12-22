package es.uclm.rental_platform.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.PropertyDetails;
import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.repository.PropertyRepository;

/**
 * Carga propiedades de ejemplo cuando la base de datos está vacía.
 */
@Component
public class InitialPropertyDataLoader implements ApplicationRunner {

    private final PropertyRepository propertyRepository;

    public InitialPropertyDataLoader(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (propertyRepository.count() == 0) {
            propertyRepository.saveAll(List.of(
                    new Property(PropertyDetails.builder()
                            .title("Casa junto al mar")
                            .description("Terraza con vistas al Mediterráneo")
                            .address("Calle del Mar 12, Alicante")
                            .pricePerNight(new BigDecimal("120.00"))
                            .amenities("Wi-Fi, terraza")
                            .type(PropertyType.HOME)
                            .instantBooking(true)
                            .imagePaths(List.of("/img/properties/casa_junto_al_mar.png"))
                            .build()),
                    new Property(PropertyDetails.builder()
                            .title("Piso en el centro")
                            .description("Apartamento luminoso cerca de los museos")
                            .address("Calle Mayor 8, Madrid")
                            .pricePerNight(new BigDecimal("95.00"))
                            .amenities("Wi-Fi, ascensor")
                            .type(PropertyType.HOME)
                            .instantBooking(false)
                            .imagePaths(List.of("/img/properties/piso_en_el_centro.jpg"))
                            .build()),
                    new Property(PropertyDetails.builder()
                            .title("Cabaña en la montaña")
                            .description("Alojamiento tranquilo rodeado de naturaleza")
                            .address("Camino del Bosque 3, Cuenca")
                            .pricePerNight(new BigDecimal("80.00"))
                            .amenities("Chimenea, jardín")
                            .type(PropertyType.HOME)
                            .instantBooking(true)
                            .imagePaths(List.of("/img/properties/cabana_en_la_montana.png"))
                            .build()),
                    new Property(PropertyDetails.builder()
                            .title("Casa de campo con jardín")
                            .description("Vivienda rural con un amplio jardín")
                            .address("Avenida de la Estación 21, Valencia")
                            .pricePerNight(new BigDecimal("110.00"))
                            .amenities("Wi-Fi, jardín")
                            .type(PropertyType.HOME)
                            .instantBooking(false)
                            .imagePaths(List.of("/img/properties/casa_de_campo_con_jardin.jpeg"))
                            .build()),
                    new Property(PropertyDetails.builder()
                            .title("Estudio junto al río")
                            .description("Estudio acogedor con cocina equipada")
                            .address("Paseo del Río 5, Toledo")
                            .pricePerNight(new BigDecimal("68.00"))
                            .amenities("Cocina, Wi-Fi")
                            .type(PropertyType.HOME)
                            .instantBooking(true)
                            .imagePaths(List.of("/img/properties/estudio_junto_al_rio.jpg"))
                            .build())));
        }
    }
}
