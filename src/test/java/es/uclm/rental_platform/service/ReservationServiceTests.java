package es.uclm.rental_platform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.PropertyDetails;
import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.domain.ReservationStatus;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.ReservationRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;
import es.uclm.rental_platform.service.PropertyCreationService;
import es.uclm.rental_platform.service.ReservationService;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationServiceTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ReservationService reservationService;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private PropertyRepository propertyRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private AccountService accountService;
    @Autowired private PropertyCreationService propertyCreationService;

    @BeforeEach
    void clearData() {
        reservationRepository.deleteAll();
        propertyRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @AfterEach
    void removeReservationsForOtherIntegrationTests() {
        reservationRepository.deleteAll();
    }

    @Test
    void immediateBookingIsConfirmedAndUsesNightlyPrice() {
        Usuario tenant = account(AccountType.INQUILINO, "reserve-tenant");
        Property property = property("reserve-owner", true);
        LocalDate start = LocalDate.now().plusDays(5);

        var reservation = reservationService.request(tenant.getId(), property.getId(),
                start, start.plusDays(2), "CARD");

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(reservation.getAmount()).isEqualByComparingTo("190.00");
        assertThat(reservation.getPaymentMethod()).isEqualTo("CARD");
    }

    @Test
    void pendingRequestBlocksOverlappingDatesAndRejectionRefundsPayment() {
        Usuario tenant = account(AccountType.INQUILINO, "reserve-tenant-pending");
        Usuario owner = account(AccountType.PROPIETARIO, "reserve-owner-pending");
        Property property = createProperty(owner, false);
        LocalDate start = LocalDate.now().plusDays(10);
        var reservation = reservationService.request(tenant.getId(), property.getId(),
                start, start.plusDays(2), "PAYPAL");

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThatThrownBy(() -> reservationService.request(tenant.getId(), property.getId(),
                start.plusDays(1), start.plusDays(3), "CARD"))
                .isInstanceOf(IllegalArgumentException.class);

        reservationService.decide(owner.getId(), reservation.getId(), false);
        var rejected = reservationRepository.findById(reservation.getId()).orElseThrow();
        assertThat(rejected.getStatus()).isEqualTo(ReservationStatus.REJECTED);
        assertThat(rejected.isRefunded()).isTrue();
        var replacement = reservationService.request(tenant.getId(), property.getId(),
                start, start.plusDays(2), "CARD");
        assertThat(replacement.getStatus()).isEqualTo(ReservationStatus.PENDING);
    }

    @Test
    void tenantCanOpenPropertyDetailsAndOwnerCanOpenReservationManagement() throws Exception {
        Usuario tenant = account(AccountType.INQUILINO, "reserve-web-tenant");
        Usuario owner = account(AccountType.PROPIETARIO, "reserve-web-owner");
        Property property = createProperty(owner, false);
        MockHttpSession tenantSession = session(tenant);
        MockHttpSession ownerSession = session(owner);
        LocalDate checkIn = LocalDate.now().plusDays(10);
        reservationService.request(tenant.getId(), property.getId(), checkIn, checkIn.plusDays(2), "PAYPAL");

        mockMvc.perform(get("/properties/{id}", property.getId()).session(tenantSession))
                .andExpect(status().isOk())
                .andExpect(view().name("property-details"))
                .andExpect(content().string(containsString("Vivienda completa")))
                .andExpect(content().string(containsString("Volver a alojamientos")))
                .andExpect(content().string(not(containsString("Volver a mis propiedades"))))
                .andExpect(content().string(containsString("Reservar este alojamiento")))
                .andExpect(content().string(containsString("paymentMethod")))
                .andExpect(content().string(not(containsString("(simulación)"))));

        mockMvc.perform(get("/properties/{id}", property.getId()).session(ownerSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Volver a mis propiedades")))
                .andExpect(content().string(containsString("aria-current=\"page\"")));

        mockMvc.perform(get("/reservations/manage").session(ownerSession))
                .andExpect(status().isOk())
                .andExpect(view().name("reservation-management"))
                .andExpect(content().string(containsString("Pendiente de confirmación")))
                .andExpect(content().string(containsString("PayPal")))
                .andExpect(content().string(not(containsString("PENDING"))))
                .andExpect(content().string(not(containsString("PAYPAL"))));
    }

    @Test
    void checkoutDateBeforeCheckinReturnsToFormWithErrorMessage() throws Exception {
        Usuario tenant = account(AccountType.INQUILINO, "reserve-invalid-date-tenant");
        Property property = property("reserve-invalid-date-owner", false);
        LocalDate checkIn = LocalDate.now().plusDays(8);
        LocalDate checkOut = checkIn.minusDays(1);

        mockMvc.perform(post("/properties/{id}/reservations", property.getId())
                .session(session(tenant))
                .param("checkIn", checkIn.toString())
                .param("checkOut", checkOut.toString())
                .param("paymentMethod", "CARD"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties/" + property.getId()))
                .andExpect(flash().attribute("reservationError",
                        "La fecha de salida debe ser posterior a la fecha de entrada."));

        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    void validReservationReturnsToPropertyDetailsWithSuccessMessage() throws Exception {
        Usuario tenant = account(AccountType.INQUILINO, "reserve-valid-web-tenant");
        Property property = property("reserve-valid-web-owner", false);
        LocalDate checkIn = LocalDate.now().plusDays(12);

        mockMvc.perform(post("/properties/{id}/reservations", property.getId())
                .session(session(tenant))
                .param("checkIn", checkIn.toString())
                .param("checkOut", checkIn.plusDays(2).toString())
                .param("paymentMethod", "CARD"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/payment/success"));

        assertThat(reservationRepository.count()).isEqualTo(1);
        mockMvc.perform(get("/payment/success").session(session(tenant)))
                .andExpect(status().isOk())
                .andExpect(view().name("payment-success"))
                .andExpect(content().string(containsString("Todo ha ido bien con el pago")));
        mockMvc.perform(get("/reservations").session(session(tenant)))
                .andExpect(status().isOk())
                .andExpect(view().name("tenant-reservations"))
                .andExpect(content().string(containsString("Casa reservable")));
        mockMvc.perform(get("/reservations").session(session(account(AccountType.PROPIETARIO,
                "reserve-list-owner-denied"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void reservedDatesAreReturnedAsUnavailable() throws Exception {
        Usuario tenant = account(AccountType.INQUILINO, "reserve-calendar-tenant");
        Property property = property("reserve-calendar-owner", false);
        LocalDate checkIn = LocalDate.now().plusDays(20);
        reservationService.request(tenant.getId(), property.getId(), checkIn,
                checkIn.plusDays(2), "CARD");

        mockMvc.perform(get("/properties/{id}/reservations/unavailable", property.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(checkIn.toString())))
                .andExpect(content().string(containsString(checkIn.plusDays(1).toString())))
                .andExpect(content().string(not(containsString(checkIn.plusDays(2).toString()))));
    }

    private Usuario account(AccountType type, String login) {
        return accountService.createAccount(type, login, "secret", "Nombre", "Apellidos", "Dirección");
    }

    private Property property(String ownerLogin, boolean instantBooking) {
        return createProperty(account(AccountType.PROPIETARIO, ownerLogin), instantBooking);
    }

    private Property createProperty(Usuario owner, boolean instantBooking) {
        PropertyDetails details = PropertyDetails.builder().title("Casa reservable")
                .description("Descripción").address("Toledo").pricePerNight(new BigDecimal("95.00"))
                .amenities("Wi-Fi").type(PropertyType.HOME).instantBooking(instantBooking).build();
        return propertyCreationService.createProperty(details, (es.uclm.rental_platform.domain.Propietario) owner);
    }

    private MockHttpSession session(Usuario user) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("authenticatedUser", user);
        return session;
    }
}
