package es.uclm.rental_platform.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Reservation;
import es.uclm.rental_platform.domain.ReservationStatus;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.ReservationRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;

/** Aplica las reglas de negocio y persiste reservas con pago simulado. */
@Service
public class ReservationService {
    private static final List<ReservationStatus> BLOCKING_STATUSES =
            List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
    private static final Set<String> PAYMENT_METHODS = Set.of("CARD", "PAYPAL", "BANK_TRANSFER");
    private final ReservationRepository reservationRepository;
    private final PropertyRepository propertyRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservationService(ReservationRepository reservationRepository,
            PropertyRepository propertyRepository, UsuarioRepository usuarioRepository) {
        this.reservationRepository = reservationRepository;
        this.propertyRepository = propertyRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Reservation request(Long tenantId, Long propertyId, LocalDate checkIn,
            LocalDate checkOut, String paymentMethod) {
        if (checkIn == null || !checkIn.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de entrada debe ser posterior a hoy.");
        }
        if (checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("La fecha de salida debe ser posterior a la fecha de entrada.");
        }
        if (paymentMethod == null || !PAYMENT_METHODS.contains(paymentMethod)) {
            throw new IllegalArgumentException("Selecciona un método de pago válido.");
        }
        if (reservationRepository.existsOverlapping(propertyId, checkIn, checkOut, BLOCKING_STATUSES)) {
            throw new IllegalArgumentException("La propiedad ya está reservada en esas fechas.");
        }
        Property property = propertyRepository.findByIdForReservation(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la propiedad."));
        BigDecimal amount = property.getPricePerNight()
                .multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(checkIn, checkOut)));
        ReservationStatus status;
        if (property.isInstantBooking()) {
            status = ReservationStatus.CONFIRMED;
        } else {
            status = ReservationStatus.PENDING;
        }
        Inquilino tenant = requireTenant(tenantId);
        return reservationRepository.save(new Reservation(property, tenant, checkIn,
                checkOut, amount, paymentMethod, status));
    }

    @Transactional(readOnly = true)
    public List<Reservation> listForOwner(Long ownerId) {
        requireOwner(ownerId);
        return reservationRepository.findByProperty_Owner_IdOrderByCheckInAsc(ownerId);
    }

    @Transactional(readOnly = true)
    public List<Reservation> listForTenant(Long tenantId) {
        requireTenant(tenantId);
        return reservationRepository.findByTenant_IdOrderByCheckInDesc(tenantId);
    }

    @Transactional(readOnly = true)
    public List<LocalDate> unavailableDates(Long propertyId) {
        if (!propertyRepository.existsById(propertyId)) {
            throw new IllegalArgumentException("No se ha encontrado la propiedad.");
        }
        List<LocalDate> dates = new ArrayList<>();
        for (Reservation reservation : reservationRepository.findByProperty_IdAndStatusIn(
                propertyId, BLOCKING_STATUSES)) {
            LocalDate occupied;
            if (reservation.getCheckIn().isBefore(LocalDate.now().plusDays(1))) {
                occupied = LocalDate.now().plusDays(1);
            } else {
                occupied = reservation.getCheckIn();
            }
            LocalDate end = reservation.getCheckOut();
            while (occupied.isBefore(end)) {
                dates.add(occupied);
                occupied = occupied.plusDays(1);
            }
        }
        return dates.stream().distinct().sorted().toList();
    }

    @Transactional
    public void decide(Long ownerId, Long reservationId, boolean accept) {
        Propietario owner = requireOwner(ownerId);
        Reservation reservation = requireReservation(reservationId);
        checkOwner(owner, reservation);
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalArgumentException("Solo se pueden gestionar solicitudes pendientes.");
        }
        if (accept) {
            reservation.setStatus(ReservationStatus.CONFIRMED);
        } else {
            reservation.setStatus(ReservationStatus.REJECTED);
        }
        if (!accept) {
            reservation.refund();
        }
    }

    @Transactional
    public void cancel(Long ownerId, Long reservationId) {
        Propietario owner = requireOwner(ownerId);
        Reservation reservation = requireReservation(reservationId);
        checkOwner(owner, reservation);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new IllegalArgumentException("Solo se pueden cancelar reservas confirmadas.");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.refund();
    }

    private Reservation requireReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la reserva."));
    }

    private void checkOwner(Propietario owner, Reservation reservation) {
        if (reservation.getProperty().getOwner() == null
                || !owner.getId().equals(reservation.getProperty().getOwner().getId())) {
            throw new IllegalArgumentException("La reserva no pertenece a una propiedad tuya.");
        }
    }

    private Inquilino requireTenant(Long userId) {
        Usuario user = usuarioRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la cuenta."));
        if (!(user instanceof Inquilino tenant)) {
            throw new IllegalArgumentException("Solo un inquilino puede reservar propiedades.");
        }
        return tenant;
    }

    private Propietario requireOwner(Long userId) {
        Usuario user = usuarioRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("No se ha encontrado la cuenta."));
        if (!(user instanceof Propietario owner)) {
            throw new IllegalArgumentException("Solo el propietario puede gestionar reservas.");
        }
        return owner;
    }
}
