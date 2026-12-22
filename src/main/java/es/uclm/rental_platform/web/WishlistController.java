package es.uclm.rental_platform.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.WishlistService;

/** Gestiona la lista de deseos del inquilino autenticado. */
@Controller
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping("/wishlist")
    public String wishlist(
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser,
            Model model) {
        Inquilino inquilino = requireTenant(authenticatedUser);
        var properties = wishlistService.listProperties(inquilino.getId());
        model.addAttribute("properties", properties);
        model.addAttribute("favoritePropertyIds", wishlistService.listPropertyIds(inquilino.getId()));
        return "wishlist";
    }

    @PostMapping("/wishlist/{propertyId}/toggle")
    public String toggle(@PathVariable Long propertyId,
            @RequestParam(defaultValue = "home") String origin,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser) {
        Inquilino inquilino = requireTenant(authenticatedUser);
        try {
            wishlistService.toggle(inquilino.getId(), propertyId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        }

        if ("wishlist".equals(origin)) {
            return "redirect:/wishlist";
        }
        return "redirect:/#property-" + propertyId;
    }

    private Inquilino requireTenant(Usuario usuario) {
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (!(usuario instanceof Inquilino inquilino)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return inquilino;
    }
}
