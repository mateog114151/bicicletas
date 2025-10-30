package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Venta {
    private Integer id;
    private Integer bicicletaId;
    private Integer cantidad;
    private BigDecimal precioVentaUnitario;
    private BigDecimal precioTotal;
    private String clienteNombre;
    private String clienteTelefono;
    private LocalDateTime fechaVenta;
    private String metodoPago;

    // Constructor para registrar ventas (sin ID)
    public Venta(Integer bicicletaId, Integer cantidad, BigDecimal precioVentaUnitario,
                 BigDecimal precioTotal, String clienteNombre, String clienteTelefono,
                 LocalDateTime fechaVenta, String metodoPago) {
        this.bicicletaId = bicicletaId;
        this.cantidad = cantidad;
        this.precioVentaUnitario = precioVentaUnitario;
        this.precioTotal = precioTotal;
        this.clienteNombre = clienteNombre;
        this.clienteTelefono = clienteTelefono;
        this.fechaVenta = fechaVenta;
        this.metodoPago = metodoPago;
    }

    // Constructor para consultar ventas (con ID)
    public Venta(Integer id, Integer bicicletaId, Integer cantidad, BigDecimal precioVentaUnitario,
                 BigDecimal precioTotal, String clienteNombre, String clienteTelefono,
                 LocalDateTime fechaVenta, String metodoPago) {
        this.id = id;
        this.bicicletaId = bicicletaId;
        this.cantidad = cantidad;
        this.precioVentaUnitario = precioVentaUnitario;
        this.precioTotal = precioTotal;
        this.clienteNombre = clienteNombre;
        this.clienteTelefono = clienteTelefono;
        this.fechaVenta = fechaVenta;
        this.metodoPago = metodoPago;
    }

    // Getters
    public Integer getId() { return id; }
    public Integer getBicicletaId() { return bicicletaId; }
    public Integer getCantidad() { return cantidad; }
    public BigDecimal getPrecioVentaUnitario() { return precioVentaUnitario; }
    public BigDecimal getPrecioTotal() { return precioTotal; }
    public String getClienteNombre() { return clienteNombre; }
    public String getClienteTelefono() { return clienteTelefono; }
    public LocalDateTime getFechaVenta() { return fechaVenta; }
    public String getMetodoPago() { return metodoPago; }
}