package es.uclm.rental_platform.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import es.uclm.rental_platform.domain.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByLogin(String login);

    Optional<Usuario> findByLogin(String login);
}
