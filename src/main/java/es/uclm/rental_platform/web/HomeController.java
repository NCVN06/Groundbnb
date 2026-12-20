package es.uclm.rental_platform.web;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.PropertySearchService;
import es.uclm.rental_platform.service.WishlistService;

/**
 * Gestiona las solicitudes de la página principal de la aplicación.
 */
@Controller
public class HomeController {

    private final PropertySearchService propertySearchService;
    private final WishlistService wishlistService;

    public HomeController(PropertySearchService propertySearchService, WishlistService wishlistService) {
        this.propertySearchService = propertySearchService;
        this.wishlistService = wishlistService;
    }

    /**
     * Muestra el catálogo de propiedades y, si se indica, los resultados de una
     * búsqueda por texto.
     *
     * @param query texto opcional para buscar propiedades
     * @param model modelo que se completa con las propiedades y la consulta
     * @return nombre lógico de la vista de la página principal
     */
    @GetMapping("/")
    public String home(@RequestParam(required = false) String query,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser,
            Model model) {
        if (authenticatedUser instanceof Propietario) {
            return "redirect:/properties/mine";
        }

        boolean searchSubmitted = query != null;
        String searchText;
        if (searchSubmitted) {
            searchText = query;
        } else {
            searchText = "";
        }
        boolean hasQuery = !searchText.isBlank();
        boolean canSearchProperties = authenticatedUser == null || authenticatedUser instanceof Inquilino;

        List<Property> properties;
        if (!canSearchProperties || (searchSubmitted && !hasQuery)) {
            properties = List.of();
        } else {
            properties = searchProperties(authenticatedUser, searchText);
        }
        model.addAttribute("properties", properties);
        model.addAttribute("query", searchText);
        model.addAttribute("searchSubmitted", searchSubmitted);
        model.addAttribute("hasQuery", hasQuery);
        model.addAttribute("canSearchProperties", canSearchProperties);
        model.addAttribute("canViewProperties", canSearchProperties);
        Set<Long> favoritePropertyIds;
        if (authenticatedUser instanceof Inquilino inquilino && inquilino.getId() != null) {
            favoritePropertyIds = wishlistService.listPropertyIds(inquilino.getId());
        } else {
            favoritePropertyIds = Set.of();
        }
        model.addAttribute("favoritePropertyIds", favoritePropertyIds);
        return "home";
    }

    private List<Property> searchProperties(Usuario usuario, String query) {
        if (usuario == null) {
            return propertySearchService.searchProperties(query);
        }
        if (usuario instanceof Inquilino inquilino) {
            return inquilino.buscarPropiedades(query);
        }
        return List.of();
    }
}
