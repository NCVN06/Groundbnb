package es.uclm.rental_platform.web;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.PropertyListingService;
import es.uclm.rental_platform.service.ReservationService;

/** Presenta propiedades y gestiona las acciones de reserva por rol. */
@Controller
public class ReservationController {
    private final PropertyListingService propertyListingService;
    private final ReservationService reservationService;

    public ReservationController(PropertyListingService propertyListingService,
            ReservationService reservationService) {
        this.propertyListingService = propertyListingService;
        this.reservationService = reservationService;
    }

    @GetMapping("/properties/{propertyId}")
    public String propertyDetails(@PathVariable Long propertyId, Model model) {
        Property property = propertyListingService.findProperty(propertyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("property", property);
        model.addAttribute("minimumBookingDate", LocalDate.now().plusDays(1));
        return "property-details";
    }

    @PostMapping("/properties/{propertyId}/reservations")
    public String request(@PathVariable Long propertyId,
            @RequestParam(required = false) LocalDate checkIn,
            @RequestParam(required = false) LocalDate checkOut,
            @RequestParam(required = false) String paymentMethod,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario user,
            RedirectAttributes redirectAttributes) {
        Inquilino tenant = requireTenant(user);
        try {
            reservationService.request(tenant.getId(), propertyId, checkIn, checkOut, paymentMethod);
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("reservationError", exception.getMessage());
            return "redirect:/properties/" + propertyId;
        }
        return "redirect:/payment/success";
    }

    @GetMapping("/properties/{propertyId}/reservations/unavailable")
    @ResponseBody
    public java.util.List<LocalDate> unavailableDates(@PathVariable Long propertyId) {
        return reservationService.unavailableDates(propertyId);
    }

    @GetMapping("/payment/success")
    public String paymentSuccess(
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario user) {
        requireTenant(user);
        return "payment-success";
    }

    @GetMapping("/reservations")
    public String tenantReservations(
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario user,
            Model model) {
        Inquilino tenant = requireTenant(user);
        model.addAttribute("reservations", reservationService.listForTenant(tenant.getId()));
        return "tenant-reservations";
    }

    @GetMapping("/reservations/manage")
    public String manage(@SessionAttribute(name = "authenticatedUser", required = false) Usuario user,
            Model model) {
        Propietario owner = requireOwner(user);
        model.addAttribute("reservations", reservationService.listForOwner(owner.getId()));
        return "reservation-management";
    }

    @PostMapping("/reservations/{reservationId}/decision")
    public String decide(@PathVariable Long reservationId, @RequestParam boolean accept,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario user) {
        Propietario owner = requireOwner(user);
        try {
            reservationService.decide(owner.getId(), reservationId, accept);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        return "redirect:/reservations/manage";
    }

    @PostMapping("/reservations/{reservationId}/cancel")
    public String cancel(@PathVariable Long reservationId,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario user) {
        Propietario owner = requireOwner(user);
        try {
            reservationService.cancel(owner.getId(), reservationId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        return "redirect:/reservations/manage";
    }

    private Inquilino requireTenant(Usuario user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (!(user instanceof Inquilino tenant)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return tenant;
    }

    private Propietario requireOwner(Usuario user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (!(user instanceof Propietario owner)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return owner;
    }
}
