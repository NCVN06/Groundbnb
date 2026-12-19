package es.uclm.rental_platform.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.repository.PropertyRepository;

/**
 * Proporciona el listado de inmuebles sin habilitar búsquedas por texto.
 */
@Service
public class PropertyListingService extends AbstractPropertyService {

    public PropertyListingService(PropertyRepository propertyRepository) {
        super(propertyRepository);
    }

    @Transactional(readOnly = true)
    public List<Property> listProperties() {
        return propertyRepository.findAll();
    }

    /**
     * Devuelve únicamente las propiedades registradas por el propietario.
     *
     * @param owner propietario cuyas propiedades se consultan
     * @return propiedades del propietario
     */
    @Transactional(readOnly = true)
    public List<Property> listPropertiesOwnedBy(Propietario owner) {
        if (owner == null || owner.getId() == null) {
            throw new IllegalArgumentException("El propietario debe estar registrado.");
        }
        return propertyRepository.findByOwner_Id(owner.getId());
    }
}
