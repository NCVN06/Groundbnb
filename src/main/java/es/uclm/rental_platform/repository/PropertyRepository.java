package es.uclm.rental_platform.repository;

import java.util.List;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.PropertyType;
import jakarta.persistence.LockModeType;

/**
 * Proporciona operaciones de persistencia para las entidades {@link Property}.
 *
 * <p>Hereda las operaciones CRUD de {@link JpaRepository}.
 */
public interface PropertyRepository extends JpaRepository<Property, Long> {

    /** Serializa solicitudes simultáneas para una misma propiedad. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select property from Property property where property.id = :propertyId")
    java.util.Optional<Property> findByIdForReservation(@Param("propertyId") Long propertyId);

    List<Property> findByOwner_Id(Long ownerId);

    boolean existsByAddressIgnoreCase(String address);

    /**
     * Busca propiedades cuyo título, descripción, dirección o ciudad contenga el
     * texto indicado, sin distinguir entre mayúsculas y minúsculas.
     *
     * @param query texto buscado en los campos descriptivos y de ubicación
     * @return propiedades que coinciden con alguno de los campos
     */
    @Query("""
            select property from Property property
            where lower(property.title) like lower(concat('%', :query, '%'))
                or lower(property.description) like lower(concat('%', :query, '%'))
                or lower(property.address) like lower(concat('%', :query, '%'))
            """)
    List<Property> searchByText(@Param("query") String query);

    /** Busca propiedades aplicando conjuntamente los criterios opcionales indicados. */
    @Query("""
            select property from Property property
            where (:query is null or lower(property.title) like lower(concat('%', :query, '%'))
                or lower(property.description) like lower(concat('%', :query, '%'))
                or lower(property.address) like lower(concat('%', :query, '%')))
                and (:minPrice is null or property.pricePerNight >= :minPrice)
                and (:maxPrice is null or property.pricePerNight <= :maxPrice)
                and (:type is null or property.type = :type)
                and (:amenities is null or lower(property.amenities) like lower(concat('%', :amenities, '%')))
            """)
    List<Property> searchWithFilters(@Param("query") String query,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("type") PropertyType type,
            @Param("amenities") String amenities);
}
