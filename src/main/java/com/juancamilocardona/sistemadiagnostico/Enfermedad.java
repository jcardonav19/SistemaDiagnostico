package com.juancamilocardona.sistemadiagnostico;

public class Enfermedad {

    private String nombre;
    private String sintomas;
    private String recomendacion;

    public Enfermedad(String nombre, String sintomas, String recomendacion) {
        this.nombre = nombre;
        this.sintomas = sintomas;
        this.recomendacion = recomendacion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSintomas() {
        return sintomas;
    }

    public String getRecomendacion() {
        return recomendacion;
    }
}
