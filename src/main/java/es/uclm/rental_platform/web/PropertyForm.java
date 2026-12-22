package es.uclm.rental_platform.web;

import java.math.BigDecimal;
import java.util.StringJoiner;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

import es.uclm.rental_platform.domain.PropertyType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Objeto de formulario que contiene y valida los valores enviados al registrar
 * una propiedad.
 *
 * <p>Las restricciones de validación de los campos se aplican al vincular una
 * solicitud con este objeto.
 */
public class PropertyForm {

    /** Título visible de la propiedad; no puede estar vacío. */
    @NotBlank
    private String title;

    /** Texto descriptivo de la propiedad; no puede estar vacío. */
    @NotBlank
    private String description;

    /** Tipo de vía elegido en el desplegable. */
    @NotBlank
    @Pattern(regexp = "Calle|Avenida|Plaza|Paseo|Carretera|Camino|Traves[ií]a|Otro",
            message = "Selecciona un tipo de vía válido.")
    private String streetType;

    /** Nombre de la calle o vía; no puede estar vacío. */
    @NotBlank
    @Size(max = 150)
    private String streetName;

    /** Número del inmueble; admite valores como «s/n» o «12 bis». */
    @NotBlank
    @Size(max = 20)
    private String number;

    /** Portal del inmueble; puede no estar indicado. */
    @Size(max = 20)
    private String portal;

    /** Piso o planta; puede no estar indicado. */
    @Size(max = 20)
    private String floor;

    /** Puerta; puede no estar indicada. */
    @Size(max = 20)
    private String door;

    /** Código postal; no puede estar vacío. */
    @NotBlank
    @Pattern(regexp = "\\d{5}", message = "Introduce un código postal de 5 dígitos.")
    private String postalCode;

    /** Ciudad donde se encuentra la propiedad; no puede estar vacía. */
    @NotBlank
    private String city;

    /** Provincia donde se encuentra la propiedad; no puede estar vacía. */
    @NotBlank
    @Pattern(regexp = "Álava|Albacete|Alicante/Alacant|Almería|Ávila|Badajoz|Illes Balears|"
            + "Barcelona|Burgos|Cáceres|Cádiz|Castellón/Castelló|Ciudad Real|Córdoba|A Coruña|"
            + "Cuenca|Girona|Granada|Guadalajara|Gipuzkoa|Huelva|Huesca|Jaén|León|Lleida|La Rioja|"
            + "Lugo|Madrid|Málaga|Murcia|Navarra|Ourense|Asturias|Palencia|Las Palmas|Pontevedra|"
            + "Salamanca|Santa Cruz de Tenerife|Cantabria|Segovia|Sevilla|Soria|Tarragona|Teruel|"
            + "Toledo|Valencia/València|Valladolid|Bizkaia|Zamora|Zaragoza|"
            + "Ciudad Autónoma de Ceuta|Ciudad Autónoma de Melilla",
            flags = Pattern.Flag.CANON_EQ,
            message = "Selecciona una provincia válida.")
    private String province;

    /** Precio por noche de la propiedad; debe ser positivo y tener como máximo dos decimales. */
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 17, fraction = 2)
    private BigDecimal pricePerNight;

    /** Descripción de las comodidades disponibles en la propiedad. */
    @NotBlank
    private String amenities;

    /** Indica si la propiedad es una vivienda completa o una habitación. */
    @NotNull
    private PropertyType type;

    /** Indica si los huéspedes pueden reservar la propiedad de forma inmediata. */
    @NotNull
    private Boolean instantBooking;

    /** Imágenes opcionales subidas para la propiedad. */
    private List<MultipartFile> images = new ArrayList<>();

    /**
     * Devuelve el título visible de la propiedad.
     *
     * @return el título, o {@code null} si aún no se ha establecido
     */
    public String getTitle() {
        return title;
    }

    /**
     * Establece el título visible de la propiedad.
     *
     * @param title título que se asignará
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Devuelve el texto descriptivo de la propiedad.
     *
     * @return la descripción, o {@code null} si aún no se ha establecido
     */
    public String getDescription() {
        return description;
    }

    /**
     * Establece el texto descriptivo de la propiedad.
     *
     * @param description descripción que se asignará
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Devuelve la dirección de la propiedad.
     *
     * @return la dirección, o {@code null} si aún no se ha establecido
     */
    public String getStreetType() {
        return streetType;
    }

    /**
     * Establece el tipo de vía seleccionado.
     *
     * @param streetType tipo de vía
     */
    public void setStreetType(String streetType) {
        this.streetType = streetType;
    }

    public String getStreetName() {
        return streetName;
    }

    public void setStreetName(String streetName) {
        this.streetName = streetName;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getPortal() {
        return portal;
    }

    public void setPortal(String portal) {
        this.portal = portal;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public String getDoor() {
        return door;
    }

    public void setDoor(String door) {
        this.door = door;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    /**
     * Devuelve la ciudad donde se encuentra la propiedad.
     *
     * @return la ciudad, o {@code null} si aún no se ha establecido
     */
    public String getCity() {
        return city;
    }

    /**
     * Establece la ciudad donde se encuentra la propiedad.
     *
     * @param city ciudad que se asignará
     */
    public void setCity(String city) {
        this.city = city;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    /**
     * Devuelve la dirección postal completa, incluida la ciudad.
     *
     * @return dirección postal completa
     */
    public String getAddress() {
        StringJoiner address = new StringJoiner(", ");
        address.add(streetType + " " + streetName.trim());
        address.add(number.trim());
        addOptionalAddressPart(address, "portal", portal);
        addOptionalAddressPart(address, "piso", floor);
        addOptionalAddressPart(address, "puerta", door);
        address.add("C.P. " + postalCode.trim());
        address.add(city.trim());
        address.add(province.trim());
        return address.toString();
    }

    private void addOptionalAddressPart(StringJoiner address, String label, String value) {
        if (value != null && !value.isBlank()) {
            address.add(label + " " + value.trim());
        }
    }

    /**
     * Devuelve el precio por noche de la propiedad.
     *
     * @return el precio por noche, o {@code null} si aún no se ha establecido
     */
    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    /**
     * Establece el precio por noche de la propiedad.
     *
     * @param pricePerNight precio por noche que se asignará
     */
    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    /**
     * Devuelve la descripción de las comodidades de la propiedad.
     *
     * @return las comodidades, o {@code null} si aún no se han establecido
     */
    public String getAmenities() {
        return amenities;
    }

    /**
     * Establece la descripción de las comodidades de la propiedad.
     *
     * @param amenities comodidades que se asignarán
     */
    public void setAmenities(String amenities) {
        this.amenities = amenities;
    }

    /**
     * Devuelve la categoría de la propiedad.
     *
     * @return el tipo de propiedad, o {@code null} si aún no se ha establecido
     */
    public PropertyType getType() {
        return type;
    }

    /**
     * Establece la categoría de la propiedad.
     *
     * @param type tipo de propiedad que se asignará
     */
    public void setType(PropertyType type) {
        this.type = type;
    }

    /**
     * Indica si la propiedad permite la reserva inmediata.
     *
     * @return {@code true} si la reserva inmediata está habilitada, {@code false}
     *         en caso contrario, o {@code null} si aún no se ha establecido el valor
     */
    public Boolean getInstantBooking() {
        return instantBooking;
    }

    /**
     * Establece si la propiedad permite la reserva inmediata.
     *
     * @param instantBooking {@code true} para habilitar la reserva inmediata;
     *                       {@code false} para deshabilitarla
     */
    public void setInstantBooking(Boolean instantBooking) {
        this.instantBooking = instantBooking;
    }

    public List<MultipartFile> getImages() {
        return new ArrayList<>(images);
    }

    public void setImages(List<MultipartFile> images) {
        if (images == null) {
            this.images = new ArrayList<>();
        } else {
            this.images = new ArrayList<>(images);
        }
    }
}
