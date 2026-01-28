package com.example.punto_de_venta_jv.models;

public class Producto {
    private int idProducto;
    private String nombre;
    private double precioVenta;
    private double precioCompra;
    private String categoria;
    private String codigoBarras;
    private int stock;

    private String codigo;
    private int stockMinimo;
    private String unidadMedida;
    private String estatus;
    private double precio;

    // Constructor
    public Producto() {}

    // Getters y Setters
    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return this.precio;
    }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setPrecio(double precio) {
        this.precio = precio;
    }
    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    // Clase para productos vendidos
    public class ProductoVendido {
        private String nombre;
        private int cantidadVendida;
        private double totalVendido;

        public ProductoVendido(String nombre, int cantidadVendida, double totalVendido) {
            this.nombre = nombre;
            this.cantidadVendida = cantidadVendida;
            this.totalVendido = totalVendido;
        }

        // Getters y Setters
        public String getNombre() { return nombre; }
        public int getCantidadVendida() { return cantidadVendida; }
        public double getTotalVendido() { return totalVendido; }
    }

    // Clase para ventas por método de pago
    public class VentaPorMetodoPago {
        private String metodoPago;
        private int cantidadVentas;
        private double total;

        public VentaPorMetodoPago(String metodoPago, int cantidadVentas, double total) {
            this.metodoPago = metodoPago;
            this.cantidadVentas = cantidadVentas;
            this.total = total;
        }

        // Getters y Setters
        public String getMetodoPago() { return metodoPago; }
        public int getCantidadVentas() { return cantidadVentas; }
        public double getTotal() { return total; }
    }

    // Clase para estadísticas adicionales
    public class EstadisticasAdicionales {
        private String horaPico;
        private double ventaMasAlta;

        public EstadisticasAdicionales(String horaPico, double ventaMasAlta) {
            this.horaPico = horaPico;
            this.ventaMasAlta = ventaMasAlta;
        }

        // Getters y Setters
        public String getHoraPico() { return horaPico; }
        public double getVentaMasAlta() { return ventaMasAlta; }
    }
    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }
}