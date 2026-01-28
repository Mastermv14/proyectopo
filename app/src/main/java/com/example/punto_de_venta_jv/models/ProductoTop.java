package com.example.punto_de_venta_jv.models;

public class ProductoTop {
    private int rank;
    private String nombre;
    private int cantidad;

    public ProductoTop(int rank, String nombre, int cantidad) {
        this.rank = rank;
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    // Getters
    public int getRank() { return rank; }
    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }

    // Setters
    public void setRank(int rank) { this.rank = rank; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
