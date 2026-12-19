package es.uclm.rental_platform.web;

import es.uclm.rental_platform.domain.Usuario;
import jakarta.validation.constraints.NotBlank;

public class ProfileForm {

    @NotBlank
    private String nombre;

    @NotBlank
    private String apellidos;

    @NotBlank
    private String direccion;

    public static ProfileForm from(Usuario usuario) {
        ProfileForm form = new ProfileForm();
        form.setNombre(usuario.getNombre());
        form.setApellidos(usuario.getApellidos());
        form.setDireccion(usuario.getDireccion());
        return form;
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
}
