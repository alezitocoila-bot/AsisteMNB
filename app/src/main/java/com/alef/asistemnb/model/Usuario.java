package com.alef.asistemnb.model;

/**
 * Clase modelo que representa a un usuario del sistema AsisteMNB.
 */
public class Usuario {

    private int id;
    private String nombre;
    private String correo;
    private String usuario;
    private String password;

    /**
     * Constructor vacío.
     */
    public Usuario() {
    }

    /**
     * Constructor completo con ID.
     */
    public Usuario(int id, String nombre, String correo, String usuario, String password) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.usuario = usuario;
        this.password = password;
    }

    /**
     * Constructor sin ID para inserción de nuevos registros.
     */
    public Usuario(String nombre, String correo, String usuario, String password) {
        this.nombre = nombre;
        this.correo = correo;
        this.usuario = usuario;
        this.password = password;
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
