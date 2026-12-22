package es.uclm.rental_platform.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.domain.WishlistItem;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.repository.WishlistItemRepository;

/** Gestiona las propiedades guardadas por los inquilinos. */
@Service
public class WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final UsuarioRepository usuarioRepository;
    private final PropertyRepository propertyRepository;

    public WishlistService(WishlistItemRepository wishlistItemRepository,
            UsuarioRepository usuarioRepository, PropertyRepository propertyRepository) {
        this.wishlistItemRepository = wishlistItemRepository;
        this.usuarioRepository = usuarioRepository;
        this.propertyRepository = propertyRepository;
    }

    /**
     * Anade la propiedad si no estaba guardada o elimina solamente la relacion
     * existente en caso contrario.
     *
     * @return {@code true} si la propiedad queda guardada tras la operacion
     */
    @Transactional
    public boolean toggle(Long userId, Long propertyId) {
        var existingItem = wishlistItemRepository.findByInquilino_IdAndProperty_Id(userId, propertyId);
        if (existingItem.isPresent()) {
            requireTenant(userId);
            wishlistItemRepository.delete(existingItem.get());
            return false;
        }

        Inquilino inquilino = requireTenant(userId);
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la propiedad."));
        wishlistItemRepository.save(new WishlistItem(inquilino, property));
        return true;
    }

    @Transactional(readOnly = true)
    public List<Property> listProperties(Long userId) {
        requireTenant(userId);
        return wishlistItemRepository.findPropertiesByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Set<Long> listPropertyIds(Long userId) {
        requireTenant(userId);
        return Set.copyOf(wishlistItemRepository.findPropertyIdsByUserId(userId));
    }

    private Inquilino requireTenant(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("El inquilino debe estar autenticado.");
        }
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la cuenta."));
        if (!(usuario instanceof Inquilino inquilino)) {
            throw new IllegalArgumentException("Solo los inquilinos pueden utilizar la lista de deseos.");
        }
        return inquilino;
    }
}
