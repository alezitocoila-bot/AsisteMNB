package com.alef.asistemnb.model;

/**
 * Clase modelo que representa un curso académico.
 */
public class Curso {

    private int id;
    private String nombreCurso;
    private String codigoCurso;
    private String docente;
    private String semestre;
    private int requiereLab; // 1 = Sí (requiere laboratorio), 0 = No

    /**
     * Constructor vacío.
     */
    public Curso() {
    }

    /**
     * Constructor completo con ID.
     */
    public Curso(int id, String nombreCurso, String codigoCurso, String docente, String semestre, int requiereLab) {
        this.id = id;
        this.nombreCurso = nombreCurso;
        this.codigoCurso = codigoCurso;
        this.docente = docente;
        this.semestre = semestre;
        this.requiereLab = requiereLab;
    }

    /**
     * Constructor sin ID para nuevos registros.
     */
    public Curso(String nombreCurso, String codigoCurso, String docente, String semestre, int requiereLab) {
        this.nombreCurso = nombreCurso;
        this.codigoCurso = codigoCurso;
        this.docente = docente;
        this.semestre = semestre;
        this.requiereLab = requiereLab;
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCurso() {
        return nombreCurso;
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public String getCodigoCurso() {
        return codigoCurso;
    }

    public void setCodigoCurso(String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    public String getDocente() {
        return docente;
    }

    public void setDocente(String docente) {
        this.docente = docente;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public int getRequiereLab() {
        return requiereLab;
    }

    public void setRequiereLab(int requiereLab) {
        this.requiereLab = requiereLab;
    }

    public boolean isRequiereLabBool() {
        return requiereLab == 1;
    }

    public void setRequiereLabBool(boolean requiereLab) {
        this.requiereLab = requiereLab ? 1 : 0;
    }
}
