package es.uclm.rental_platform.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Usuario que actúa como inquilino en la plataforma.
 */
@Entity
@DiscriminatorValue("INQUILINO")
public class Inquilino extends Usuario {
}
