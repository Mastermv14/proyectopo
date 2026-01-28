package com.example.punto_de_venta_jv;


public class VentaPorMetodoPago {
    private String metodoPago;
    private int cantidad;
    private double total;

    // Constructor
    public VentaPorMetodoPago() {}

    public VentaPorMetodoPago(String metodoPago, int cantidad, double total) {
        this.metodoPago = metodoPago;
        this.cantidad = cantidad;
        this.total = total;
    }

    // Getters y Setters
    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
