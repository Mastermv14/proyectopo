package com.example.punto_de_venta_jv.models;

public class ItemCarrito {
    private Producto producto;
    private int cantidad;
    private double subtotal;

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        // ✅ USAR getPrecio() EN LUGAR DE getPrecioVenta()
        this.subtotal = producto.getPrecio() * cantidad;
    }

    // Getters y Setters
    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
        // ✅ ACTUALIZAR SUBTOTAL AL CAMBIAR PRODUCTO
        actualizarSubtotal();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        // ✅ ACTUALIZAR SUBTOTAL AL CAMBIAR CANTIDAD
        actualizarSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    // ✅ MÉTODO PARA ACTUALIZAR SUBTOTAL
    public void actualizarSubtotal() {
        if (producto != null) {
            this.subtotal = producto.getPrecio() * cantidad;
        } else {
            this.subtotal = 0;
        }
    }

    // ✅ MÉTODO PARA INCREMENTAR CANTIDAD
    public void incrementarCantidad(int incremento) {
        this.cantidad += incremento;
        actualizarSubtotal();
    }

    // ✅ MÉTODO PARA VERIFICAR STOCK DISPONIBLE
    public boolean hayStockDisponible(int cantidadAdicional) {
        if (producto != null) {
            return (this.cantidad + cantidadAdicional) <= producto.getStock();
        }
        return false;
    }

    // ✅ MÉTODO toString PARA DEBUGGING
    @Override
    public String toString() {
        return "ItemCarrito{" +
                "producto=" + (producto != null ? producto.getNombre() : "null") +
                ", cantidad=" + cantidad +
                ", subtotal=$" + subtotal +
                ", precioUnitario=$" + (producto != null ? producto.getPrecio() : 0) +
                '}';
    }

    // ✅ MÉTODO PARA OBTENER INFORMACIÓN RESUMIDA
    public String getResumen() {
        if (producto != null) {
            return producto.getNombre() + " x" + cantidad + " = $" + String.format("%.2f", subtotal);
        }
        return "Producto no disponible";
    }
}