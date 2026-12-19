package es.uclm.rental_platform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.repository.PropertyRepository;

/**
 * Proporciona operaciones de negocio para registrar propiedades de alquiler.
 */
@Service
public class PropertyCreationService extends AbstractPropertyService {

    /**
     * Crea el servicio con su dependencia de persistencia.
     *
     * @param propertyRepository repositorio utilizado para almacenar propiedades
     */
    public PropertyCreationService(PropertyRepository propertyRepository) {
        super(propertyRepository);
    }

    /**
     * Crea una propiedad con los datos proporcionados y la almacena.
     *
     * @param command datos necesarios para crear la propiedad
     * @param owner propietario que publica la propiedad
     * @return la propiedad guardada, incluidos los valores generados durante la
     *         persistencia
     * @throws org.springframework.dao.DataAccessException si el repositorio no
     *         puede persistir la propiedad
     */
    @Transactional
    public Property createProperty(CreatePropertyCommand command, Propietario owner) {
        if (owner == null || owner.getId() == null) {
            throw new IllegalArgumentException("La propiedad debe tener un propietario registrado.");
        }
        Property property = new Property(command.title(), command.description(), command.address(),
                command.pricePerNight(), command.amenities(), command.type(), command.instantBooking(), owner);
        return propertyRepository.save(property);
    }

}
