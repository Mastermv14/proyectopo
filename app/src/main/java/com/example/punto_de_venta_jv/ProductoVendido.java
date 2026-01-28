package com.example.punto_de_venta_jv;



public class ProductoVendido {
    private String nombre;
    private int cantidadVendida;
    private double totalIngresos;

    // Constructor
    public ProductoVendido() {}

    public ProductoVendido(String nombre, int cantidadVendida, double totalIngresos) {
        this.nombre = nombre;
        this.cantidadVendida = cantidadVendida;
        this.totalIngresos = totalIngresos;
    }

    // Getters y Setters
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCantidadVendida() {
        return cantidadVendida;
    }

    public void setCantidadVendida(int cantidadVendida) {
        this.cantidadVendida = cantidadVendida;
    }

    public double getTotalIngresos() {
        return totalIngresos;
    }

    public void setTotalIngresos(double totalIngresos) {
        this.totalIngresos = totalIngresos;
    }
}
