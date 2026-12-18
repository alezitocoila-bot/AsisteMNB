package com.alef.asistemnb.model;

/**
 * Clase modelo que representa a un estudiante del IESTP Manuel Núñez Butrón.
 */
public class Estudiante {

    private int id;
    private String nombre;
    private String dni;
    private String codigo;
    private String semestre;
    private String turno;
    private int esDelegado; // 1 = Sí (es delegado), 0 = No

    /**
     * Constructor vacío.
     */
    public Estudiante() {
    }

    /**
     * Constructor completo con ID.
     */
    public Estudiante(int id, String nombre, String dni, String codigo, String semestre, String turno, int esDelegado) {
        this.id = id;
        this.nombre = nombre;
        this.dni = dni;
        this.codigo = codigo;
        this.semestre = semestre;
        this.turno = turno;
        this.esDelegado = esDelegado;
    }

    /**
     * Constructor sin ID para nuevos registros.
     */
    public Estudiante(String nombre, String dni, String codigo, String semestre, String turno, int esDelegado) {
        this.nombre = nombre;
        this.dni = dni;
        this.codigo = codigo;
        this.semestre = semestre;
        this.turno = turno;
        this.esDelegado = esDelegado;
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

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    public int getEsDelegado() {
        return esDelegado;
    }

    public void setEsDelegado(int esDelegado) {
        this.esDelegado = esDelegado;
    }

    public boolean isDelegado() {
        return esDelegado == 1;
    }

    public void setDelegado(boolean delegado) {
        this.esDelegado = delegado ? 1 : 0;
    }
}
