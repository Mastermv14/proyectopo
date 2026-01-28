package com.example.punto_de_venta_jv.models;

public class VentaPorDia {
    private String dia;
    private int totalVentas;
    private double totalIngresos;

    public VentaPorDia() {}

    public VentaPorDia(String dia, int totalVentas, double totalIngresos) {
        this.dia = dia;
        this.totalVentas = totalVentas;
        this.totalIngresos = totalIngresos;
    }

    // Getters y Setters
    public String getDia() { return dia; }
    public void setDia(String dia) { this.dia = dia; }

    public int getTotalVentas() { return totalVentas; }
    public void setTotalVentas(int totalVentas) { this.totalVentas = totalVentas; }

    public double getTotalIngresos() { return totalIngresos; }
    public void setTotalIngresos(double totalIngresos) { this.totalIngresos = totalIngresos; }
}
