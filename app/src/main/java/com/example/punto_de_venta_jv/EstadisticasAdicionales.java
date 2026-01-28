package com.example.punto_de_venta_jv;

public class EstadisticasAdicionales {
    private String horaPico;
    private double ventaMasAlta;

    public EstadisticasAdicionales() {}

    public EstadisticasAdicionales(String horaPico, double ventaMasAlta) {
        this.horaPico = horaPico;
        this.ventaMasAlta = ventaMasAlta;
    }

    // Getters y Setters
    public String getHoraPico() { return horaPico; }
    public void setHoraPico(String horaPico) { this.horaPico = horaPico; }

    public double getVentaMasAlta() { return ventaMasAlta; }
    public void setVentaMasAlta(double ventaMasAlta) { this.ventaMasAlta = ventaMasAlta; }
}