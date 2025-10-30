package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Bicicleta {
    private Integer id;
    private String marca;
    private String modelo;
    private String tipo;
    private String color;
    private String talla;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private Integer stock;
    private Integer stockMinimo;
    private LocalDate fechaIngreso;
    private String estado;

    // Constructor para insertar nuevas bicicletas (sin ID)
    public Bicicleta(String marca, String modelo, String tipo, String color, String talla,
                     BigDecimal precioCompra, BigDecimal precioVenta, Integer stock,
                     Integer stockMinimo, LocalDate fechaIngreso, String estado) {
        this.marca = marca;
        this.modelo = modelo;
        this.tipo = tipo;
        this.color = color;
        this.talla = talla;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.fechaIngreso = fechaIngreso;
        this.estado = estado;
    }

    // Constructor para listar bicicletas (con ID)
    public Bicicleta(Integer id, String marca, String modelo, String tipo, String color, String talla,
                     BigDecimal precioCompra, BigDecimal precioVenta, Integer stock,
                     Integer stockMinimo, LocalDate fechaIngreso, String estado) {
        this.id = id;
        this.marca = marca;
        this.modelo = modelo;
        this.tipo = tipo;
        this.color = color;
        this.talla = talla;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.fechaIngreso = fechaIngreso;
        this.estado = estado;
    }

    // Getters
    public Integer getId() { return id; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public String getTipo() { return tipo; }
    public String getColor() { return color; }
    public String getTalla() { return talla; }
    public BigDecimal getPrecioCompra() { return precioCompra; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public Integer getStock() { return stock; }
    public Integer getStockMinimo() { return stockMinimo; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public String getEstado() { return estado; }

    public boolean requiereReorden() {
        return stock <= stockMinimo;
    }

    public boolean tieneStock() {
        return stock > 0;
    }
}
