package com.alef.asistemnb.model;

/**
 * Clase modelo que representa un registro de asistencia.
 */
public class Asistencia {

    private int id;
    private String estudianteNombre;
    private String cursoNombre;
    private String fecha;
    private String estado;
    private int justificada; // 1 = Sí (justificada), 0 = No
    private String observacion;

    /**
     * Constructor vacío.
     */
    public Asistencia() {
    }

    /**
     * Constructor completo con ID.
     */
    public Asistencia(int id, String estudianteNombre, String cursoNombre, String fecha, String estado, int justificada, String observacion) {
        this.id = id;
        this.estudianteNombre = estudianteNombre;
        this.cursoNombre = cursoNombre;
        this.fecha = fecha;
        this.estado = estado;
        this.justificada = justificada;
        this.observacion = observacion;
    }

    /**
     * Constructor sin ID para nuevos registros.
     */
    public Asistencia(String estudianteNombre, String cursoNombre, String fecha, String estado, int justificada, String observacion) {
        this.estudianteNombre = estudianteNombre;
        this.cursoNombre = cursoNombre;
        this.fecha = fecha;
        this.estado = estado;
        this.justificada = justificada;
        this.observacion = observacion;
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEstudianteNombre() {
        return estudianteNombre;
    }

    public void setEstudianteNombre(String estudianteNombre) {
        this.estudianteNombre = estudianteNombre;
    }

    public String getCursoNombre() {
        return cursoNombre;
    }

    public void setCursoNombre(String cursoNombre) {
        this.cursoNombre = cursoNombre;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getJustificada() {
        return justificada;
    }

    public void setJustificada(int justificada) {
        this.justificada = justificada;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public boolean isJustificadaBool() {
        return justificada == 1;
    }

    public void setJustificadaBool(boolean justificada) {
        this.justificada = justificada ? 1 : 0;
    }
}
