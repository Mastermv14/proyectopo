package com.example.punto_de_venta_jv.models;

public class ReporteVentas {
    private int totalVentas;
    private double totalIngresos;
    private double promedioVenta;

    public ReporteVentas() {}

    // Getters y Setters
    public int getTotalVentas() { return totalVentas; }
    public void setTotalVentas(int totalVentas) { this.totalVentas = totalVentas; }

    public double getTotalIngresos() { return totalIngresos; }
    public void setTotalIngresos(double totalIngresos) { this.totalIngresos = totalIngresos; }

    public double getPromedioVenta() { return promedioVenta; }
    public void setPromedioVenta(double promedioVenta) { this.promedioVenta = promedioVenta; }
}
