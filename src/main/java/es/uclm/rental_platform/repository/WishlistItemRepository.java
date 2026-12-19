package es.uclm.rental_platform.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.WishlistItem;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    Optional<WishlistItem> findByInquilino_IdAndProperty_Id(Long userId, Long propertyId);

    @Query("""
            select item.property from WishlistItem item
            where item.inquilino.id = :userId
            order by item.id desc
            """)
    List<Property> findPropertiesByUserId(@Param("userId") Long userId);

    @Query("""
            select item.property.id from WishlistItem item
            where item.inquilino.id = :userId
            """)
    List<Long> findPropertyIdsByUserId(@Param("userId") Long userId);
}
