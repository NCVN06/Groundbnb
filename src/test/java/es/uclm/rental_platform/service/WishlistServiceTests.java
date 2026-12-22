package es.uclm.rental_platform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.domain.WishlistItem;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.repository.WishlistItemRepository;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;
import es.uclm.rental_platform.service.WishlistService;

@SpringBootTest
class WishlistServiceTests {

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private WishlistItemRepository wishlistItemRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AccountService accountService;

    @BeforeEach
    void clearWishlistData() {
        wishlistItemRepository.deleteAll();
        propertyRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @Test
    void tenantCanAddPropertyToWishlist() {
        Inquilino tenant = tenant("tenant-add");
        Property property = property("Casa junto al lago");

        boolean favorite = wishlistService.toggle(tenant.getId(), property.getId());

        assertThat(favorite).isTrue();
        assertThat(wishlistService.listProperties(tenant.getId()))
                .extracting(Property::getId)
                .containsExactly(property.getId());
        assertThat(wishlistItemRepository.count()).isEqualTo(1);
    }

    @Test
    void togglingFavoriteAgainRemovesOnlyWishlistItem() {
        Inquilino tenant = tenant("tenant-remove");
        Property property = property("Casa para conservar");
        wishlistService.toggle(tenant.getId(), property.getId());

        boolean favorite = wishlistService.toggle(tenant.getId(), property.getId());

        assertThat(favorite).isFalse();
        assertThat(wishlistItemRepository.count()).isZero();
        assertThat(propertyRepository.findById(property.getId())).isPresent();
        assertThat(usuarioRepository.findById(tenant.getId())).isPresent();
    }

    @Test
    void wishlistsAreIsolatedBetweenTenants() {
        Inquilino firstTenant = tenant("tenant-one");
        Inquilino secondTenant = tenant("tenant-two");
        Property firstProperty = property("Casa del primer inquilino");
        Property secondProperty = property("Casa del segundo inquilino");
        wishlistService.toggle(firstTenant.getId(), firstProperty.getId());
        wishlistService.toggle(secondTenant.getId(), secondProperty.getId());

        assertThat(wishlistService.listPropertyIds(firstTenant.getId()))
                .containsExactly(firstProperty.getId());
        assertThat(wishlistService.listPropertyIds(secondTenant.getId()))
                .containsExactly(secondProperty.getId());
    }

    @Test
    void ownerCannotUseWishlistService() {
        var owner = accountService.createAccount(AccountType.PROPIETARIO, "wishlist-owner", "secret",
                "Nombre", "Apellidos", "Dirección");

        assertThatThrownBy(() -> wishlistService.listProperties(owner.getId()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Solo los inquilinos pueden utilizar la lista de deseos.");
        assertThat(wishlistItemRepository.count()).isZero();
    }

    @Test
    void deletingPropertyRemovesItsWishlistItems() {
        Inquilino tenant = tenant("tenant-orphan");
        Property property = property("Casa que se elimina");
        wishlistService.toggle(tenant.getId(), property.getId());

        propertyRepository.deleteById(property.getId());
        propertyRepository.flush();

        assertThat(wishlistItemRepository.count()).isZero();
        assertThat(wishlistService.listProperties(tenant.getId())).isEmpty();
        assertThat(usuarioRepository.findById(tenant.getId())).isPresent();
    }

    @Test
    void missingPropertyCannotBeAdded() {
        Inquilino tenant = tenant("tenant-missing-property");

        assertThatThrownBy(() -> wishlistService.toggle(tenant.getId(), Long.MAX_VALUE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No se ha encontrado la propiedad.");
        assertThat(wishlistItemRepository.count()).isZero();
    }

    @Test
    void duplicateUserPropertyCombinationCannotBePersisted() {
        Inquilino tenant = tenant("tenant-duplicate");
        Property property = property("Casa sin duplicados");
        wishlistItemRepository.saveAndFlush(new WishlistItem(tenant, property));

        assertThatThrownBy(() -> wishlistItemRepository.saveAndFlush(new WishlistItem(tenant, property)))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(wishlistItemRepository.count()).isEqualTo(1);
    }

    private Inquilino tenant(String login) {
        return (Inquilino) accountService.createAccount(AccountType.INQUILINO, login, "secret",
                "Nombre", "Apellidos", "Dirección");
    }

    private Property property(String title) {
        return propertyRepository.save(new Property(title, "Descripción", "Calle Mayor 1, Toledo",
                new BigDecimal("95.00"), "Wi-Fi", PropertyType.HOME, false));
    }
}
