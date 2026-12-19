package es.uclm.rental_platform.domain;

import java.util.List;

import es.uclm.rental_platform.service.PropertyCreationService;
import es.uclm.rental_platform.service.PropertySearchService;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Representa a un usuario y le permite iniciar búsquedas de propiedades.
 */
@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public class Usuario {

    /** Identificador del usuario generado por la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String login;

    private String pass;

    private String nombre;

    private String apellidos;

    private String direccion;

    @Transient
    private PropertySearchService propertySearchService;

    @Transient
    protected PropertyCreationService propertyCreationService;

    /**
     * Devuelve el identificador generado por la base de datos.
     *
     * @return el identificador, o {@code null} antes de persistir la entidad
     */
    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Usuario() {
    }

    public Usuario(PropertySearchService propertySearchService) {
        this.propertySearchService = propertySearchService;
    }

    public void setPropertySearchService(PropertySearchService propertySearchService) {
        this.propertySearchService = propertySearchService;
    }

    public Usuario(PropertyCreationService propertyCreationService) {
        this.propertyCreationService = propertyCreationService;
    }

    public Usuario(PropertySearchService propertySearchService,
            PropertyCreationService propertyCreationService) {
        this.propertySearchService = propertySearchService;
        this.propertyCreationService = propertyCreationService;
    }

    public Usuario(PropertySearchService propertySearchService, String login, String pass,
            String nombre, String apellidos, String direccion) {
        this.propertySearchService = propertySearchService;
        this.login = login;
        this.pass = pass;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.direccion = direccion;
    }

    public Usuario(PropertyCreationService propertyCreationService, String login, String pass,
            String nombre, String apellidos, String direccion) {
        this.propertyCreationService = propertyCreationService;
        this.login = login;
        this.pass = pass;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.direccion = direccion;
    }

    /**
     * Busca propiedades delegando la consulta en el servicio de propiedades.
     *
     * @param query texto que se buscará en las propiedades
     * @return propiedades que coinciden con la búsqueda
     */
    public List<Property> buscarPropiedades(String query) {
        if (propertySearchService == null) {
            throw new IllegalStateException("El usuario no tiene configurado el servicio de búsqueda.");
        }
        return propertySearchService.searchProperties(query);
    }
}
