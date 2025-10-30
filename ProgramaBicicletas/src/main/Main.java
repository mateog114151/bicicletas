public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static BicicletaRepository bicicletaRepo = new BicicletaRepository();
    private static VentaRepository ventaRepo = new VentaRepository();
    private static DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");
            scanner.nextLine(); // Limpiar buffer

            switch (opcion) {
                case 1: agregarBicicleta(); break;
                case 2: listarInventario(); break;
                case 3: buscarPorMarca(); break;
                case 4: registrarVenta(); break;
                case 5: verHistorialVentas(); break;
                case 6: verStockBajo(); break;
                case 7: actualizarStock(); break;
                case 8: editarBicicleta(); break;
                case 9: eliminarBicicleta(); break;
                case 10: verReportesGenerales(); break;
                case 0: System.out.println("\n¡Hasta luego! Cerrando sistema..."); break;
                default: System.out.println("✗ Opción no válida. Intente de nuevo.");
            }

        } while (opcion != 0);

        scanner.close();
    }

    // ==================== MÉTODOS DEL MENÚ ====================

    private static void agregarBicicleta() {
        System.out.println("\n═══ AGREGAR NUEVA BICICLETA ═══");
        
        System.out.print("Marca: ");
        String marca = scanner.nextLine();
        
        System.out.print("Modelo: ");
        String modelo = scanner.nextLine();
        
        System.out.print("Tipo (Montaña/Ruta/Híbrida/BMX): ");
        String tipo = scanner.nextLine();
        
        System.out.print("Color: ");
        String color = scanner.nextLine();
        
        System.out.print("Talla (S/M/L/XL): ");
        String talla = scanner.nextLine();
        
        BigDecimal precioCompra = leerDecimal("Precio de compra: ");
        BigDecimal precioVenta = leerDecimal("Precio de venta: ");
        
        int stock = leerEntero("Stock inicial: ");
        int stockMinimo = leerEntero("Stock mínimo (para alertas): ");
        
        Bicicleta bicicleta = new Bicicleta(
            marca, modelo, tipo, color, talla,
            precioCompra, precioVenta, stock, stockMinimo,
            LocalDate.now(), "DISPONIBLE"
        );
        
        bicicletaRepo.insertarBicicleta(bicicleta);
    }

    private static void listarInventario() {
        System.out.println("\n═══ INVENTARIO COMPLETO ═══");
        List<Bicicleta> bicicletas = bicicletaRepo.listarBicicletas();
        
        if (bicicletas.isEmpty()) {
            System.out.println("No hay bicicletas en el inventario.");
            return;
        }
        
        System.out.println("\n┌──────┬────────────────┬────────────────┬──────────┬────────┬───────┬──────────────┬──────────────┬───────┬────────────┐");
        System.out.println("│  ID  │     MARCA      │     MODELO     │   TIPO   │ COLOR  │ TALLA │   P.COMPRA   │   P.VENTA    │ STOCK │   ESTADO   │");
        System.out.println("├──────┼────────────────┼────────────────┼──────────┼────────┼───────┼──────────────┼──────────────┼───────┼────────────┤");
        
        for (Bicicleta b : bicicletas) {
            String alertaStock = b.requiereReorden() ? " ⚠" : "";
            System.out.printf("│ %-4d │ %-14s │ %-14s │ %-8s │ %-6s │ %-5s │ $%-11.0f │ $%-11.0f │ %-5d │ %-10s │%s%n",
                b.getId(),
                truncar(b.getMarca(), 14),
                truncar(b.getModelo(), 14),
                truncar(b.getTipo(), 8),
                truncar(b.getColor(), 6),
                b.getTalla(),
                b.getPrecioCompra(),
                b.getPrecioVenta(),
                b.getStock(),
                b.getEstado(),
                alertaStock
            );
        }
        System.out.println("└──────┴────────────────┴────────────────┴──────────┴────────┴───────┴──────────────┴──────────────┴───────┴────────────┘");
        System.out.println("⚠ = Stock bajo o agotado");
    }

    private static void buscarPorMarca() {
        System.out.print("\nIngrese la marca a buscar: ");
        String marca = scanner.nextLine();
        
        List<Bicicleta> bicicletas = bicicletaRepo.buscarPorMarca(marca);
        
        if (bicicletas.isEmpty()) {
            System.out.println("✗ No se encontraron bicicletas de la marca '" + marca + "'");
            return;
        }
        
        System.out.println("\n✓ Se encontraron " + bicicletas.size() + " bicicleta(s):");
        for (Bicicleta b : bicicletas) {
            mostrarDetalleBicicleta(b);
        }
    }

    private static void registrarVenta() {
        System.out.println("\n═══ REGISTRAR VENTA ═══");
        
        int idBicicleta = leerEntero("ID de la bicicleta: ");
        Bicicleta bicicleta = bicicletaRepo.buscarPorId(idBicicleta);
        
        if (bicicleta == null) {
            System.out.println("✗ No se encontró la bicicleta con ID " + idBicicleta);
            return;
        }
        
        mostrarDetalleBicicleta(bicicleta);
        
        if (bicicleta.getStock() == 0) {
            System.out.println("✗ No hay stock disponible de esta bicicleta");
            return;
        }
        
        int cantidad = leerEntero("Cantidad a vender (disponible: " + bicicleta.getStock() + "): ");
        
        if (cantidad > bicicleta.getStock()) {
            System.out.println("✗ No hay suficiente stock. Disponible: " + bicicleta.getStock());
            return;
        }
        
        scanner.nextLine(); // Limpiar buffer
        System.out.print("Nombre del cliente: ");
        String nombreCliente = scanner.nextLine();
        
        System.out.print("Teléfono del cliente: ");
        String telefono = scanner.nextLine();
        
        System.out.print("Método de pago (Efectivo/Tarjeta/Transferencia): ");
        String metodoPago = scanner.nextLine();
        
        BigDecimal precioUnitario = bicicleta.getPrecioVenta();
        BigDecimal precioTotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        
        System.out.println("\n--- RESUMEN DE VENTA ---");
        System.out.println("Bicicleta: " + bicicleta.getMarca() + " " + bicicleta.getModelo());
        System.out.println("Cantidad: " + cantidad);
        System.out.println("Precio unitario: $" + precioUnitario);
        System.out.println("TOTAL: $" + precioTotal);
        
        System.out.print("\n¿Confirmar venta? (S/N): ");
        String confirmar = scanner.nextLine();
        
        if (confirmar.equalsIgnoreCase("S")) {
            Venta venta = new Venta(
                idBicicleta, cantidad, precioUnitario, precioTotal,
                nombreCliente, telefono, LocalDateTime.now(), metodoPago
            );
            
            if (ventaRepo.registrarVenta(venta)) {
                System.out.println("✓ Venta registrada exitosamente");
                System.out.println("Stock actualizado: " + (bicicleta.getStock() - cantidad));
            }
        } else {
            System.out.println("Venta cancelada");
        }
    }

    private static void verHistorialVentas() {
        System.out.println("\n═══ HISTORIAL DE VENTAS ═══");
        List<Venta> ventas = ventaRepo.listarVentas();
        
        if (ventas.isEmpty()) {
            System.out.println("No hay ventas registradas.");
            return;
        }
        
        BigDecimal totalVentas = BigDecimal.ZERO;
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        System.out.println("\n┌──────┬──────────────┬─────────┬─────────────┬──────────────┬───────────────────┬──────────────────────────┐");
        System.out.println("│  ID  │  BICI ID     │  CANT   │  P.UNIT.    │    TOTAL     │     CLIENTE       │      FECHA               │");
        System.out.println("├──────┼──────────────┼─────────┼─────────────┼──────────────┼───────────────────┼──────────────────────────┤");
        
        for (Venta v : ventas) {
            System.out.printf("│ %-4d │ %-12d │ %-7d │ $%-10.0f │ $%-11.0f │ %-17s │ %-24s │%n",
                v.getId(),
                v.getBicicletaId(),
                v.getCantidad(),
                v.getPrecioVentaUnitario(),
                v.getPrecioTotal(),
                truncar(v.getClienteNombre(), 17),
                v.getFechaVenta().format(formato)
            );
            totalVentas = totalVentas.add(v.getPrecioTotal());
        }
        
        System.out.println("└──────┴──────────────┴─────────┴─────────────┴──────────────┴───────────────────┴──────────────────────────┘");
        System.out.println("\nTotal de ventas: " + ventas.size());
        System.out.println("Valor total vendido: $" + totalVentas);
    }

    private static void verStockBajo() {
        System.out.println("\n═══ ALERTAS DE STOCK BAJO ═══");
        List<Bicicleta> stockBajo = bicicletaRepo.listarStockBajo();
        
        if (stockBajo.isEmpty()) {
            System.out.println("✓ No hay bicicletas con stock bajo");
            return;
        }
        
        System.out.println("\n⚠ Bicicletas que requieren reabastecimiento:");
        for (Bicicleta b : stockBajo) {
            System.out.println("\nID: " + b.getId());
            System.out.println("  Bicicleta: " + b.getMarca() + " " + b.getModelo());
            System.out.println("  Stock actual: " + b.getStock() + " (Mínimo: " + b.getStockMinimo() + ")");
            if (b.getStock() == 0) {
                System.out.println("  ⛔ SIN STOCK");
            } else {
                System.out.println("  ⚠ STOCK BAJO");
            }
        }
    }

    private static void actualizarStock() {
        System.out.println("\n═══ ACTUALIZAR STOCK ═══");
        
        int id = leerEntero("ID de la bicicleta: ");
        Bicicleta bicicleta = bicicletaRepo.buscarPorId(id);
        
        if (bicicleta == null) {
            System.out.println("✗ No se encontró la bicicleta con ID " + id);
            return;
        }
        
        System.out.println("Bicicleta: " + bicicleta.getMarca() + " " + bicicleta.getModelo());
        System.out.println("Stock actual: " + bicicleta.getStock());
        
        int nuevoStock = leerEntero("Nuevo stock: ");
        
        if (bicicletaRepo.actualizarStock(id, nuevoStock)) {
            System.out.println("✓ Stock actualizado correctamente");
        } else {
            System.out.println("✗ Error al actualizar el stock");
        }
    }

    private static void editarBicicleta() {
        System.out.println("\n═══ EDITAR BICICLETA ═══");
        
        int id = leerEntero("ID de la bicicleta a editar: ");
        scanner.nextLine(); // Limpiar buffer
        
        Bicicleta actual = bicicletaRepo.buscarPorId(id);
        if (actual == null) {
            System.out.println("✗ No se encontró la bicicleta con ID " + id);
            return;
        }
        
        System.out.println("\nDatos actuales:");
        mostrarDetalleBicicleta(actual);
        
        System.out.println("\nIngrese los nuevos datos (Enter para mantener el actual):");
        
        System.out.print("Marca [" + actual.getMarca() + "]: ");
        String marca = scanner.nextLine();
        if (marca.isEmpty()) marca = actual.getMarca();
        
        System.out.print("Modelo [" + actual.getModelo() + "]: ");
        String modelo = scanner.nextLine();
        if (modelo.isEmpty()) modelo = actual.getModelo();
        
        System.out.print("Tipo [" + actual.getTipo() + "]: ");
        String tipo = scanner.nextLine();
        if (tipo.isEmpty()) tipo = actual.getTipo();
        
        System.out.print("Color [" + actual.getColor() + "]: ");
        String color = scanner.nextLine();
        if (color.isEmpty()) color = actual.getColor();
        
        System.out.print("Talla [" + actual.getTalla() + "]: ");
        String talla = scanner.nextLine();
        if (talla.isEmpty()) talla = actual.getTalla();
        
        System.out.print("Precio compra [" + actual.getPrecioCompra() + "]: ");
        String pCompraStr = scanner.nextLine();
        BigDecimal precioCompra = pCompraStr.isEmpty() ? actual.getPrecioCompra() : new BigDecimal(pCompraStr);
        
        System.out.print("Precio venta [" + actual.getPrecioVenta() + "]: ");
        String pVentaStr = scanner.nextLine();
        BigDecimal precioVenta = pVentaStr.isEmpty() ? actual.getPrecioVenta() : new BigDecimal(pVentaStr);
        
        System.out.print("Stock [" + actual.getStock() + "]: ");
        String stockStr = scanner.nextLine();
        int stock = stockStr.isEmpty() ? actual.getStock() : Integer.parseInt(stockStr);
        
        System.out.print("Stock mínimo [" + actual.getStockMinimo() + "]: ");
        String stockMinStr = scanner.nextLine();
        int stockMinimo = stockMinStr.isEmpty() ? actual.getStockMinimo() : Integer.parseInt(stockMinStr);
        
        System.out.print("Estado [" + actual.getEstado() + "]: ");
        String estado = scanner.nextLine();
        if (estado.isEmpty()) estado = actual.getEstado();
        
        Bicicleta actualizada = new Bicicleta(
            marca, modelo, tipo, color, talla,
            precioCompra, precioVenta, stock, stockMinimo,
            actual.getFechaIngreso(), estado
        );
        
        if (bicicletaRepo.editarBicicleta(id, actualizada)) {
            System.out.println("✓ Bicicleta actualizada correctamente");
        } else {
            System.out.println("✗ Error al actualizar la bicicleta");
        }
    }

    private static void eliminarBicicleta() {
        System.out.println("\n═══ ELIMINAR BICICLETA ═══");
        
        int id = leerEntero("ID de la bicicleta a eliminar: ");
        scanner.nextLine(); // Limpiar buffer
        
        Bicicleta bicicleta = bicicletaRepo.buscarPorId(id);
        if (bicicleta == null) {
            System.out.println("✗ No se encontró la bicicleta con ID " + id);
            return;
        }
        
        mostrarDetalleBicicleta(bicicleta);
        
        System.out.print("\n¿Está seguro de eliminar esta bicicleta? (S/N): ");
        String confirmar = scanner.nextLine();
        
        if (confirmar.equalsIgnoreCase("S")) {
            if (bicicletaRepo.eliminarBicicleta(id)) {
                System.out.println("✓ Bicicleta eliminada correctamente");
            } else {
                System.out.println("✗ Error al eliminar la bicicleta");
            }
        } else {
            System.out.println("Operación cancelada");
        }
    }

    private static void verReportesGenerales() {
        System.out.println("\n═══ REPORTES GENERALES ═══");
        
        List<Bicicleta> bicicletas = bicicletaRepo.listarBicicletas();
        List<Venta> ventas = ventaRepo.listarVentas();
        
        int totalBicicletas = bicicletas.size();
        int totalStock = bicicletas.stream().mapToInt(Bicicleta::getStock).sum();
        int bicicletasSinStock = (int) bicicletas.stream().filter(b -> b.getStock() == 0).count();
        int bicicletasStockBajo = (int) bicicletas.stream().filter(Bicicleta::requiereReorden).count();
        
        BigDecimal valorInventario = bicicletas.stream()
            .map(b -> b.getPrecioCompra().multiply(BigDecimal.valueOf(b.getStock())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal valorVentaPotencial = bicicletas.stream()
            .map(b -> b.getPrecioVenta().multiply(BigDecimal.valueOf(b.getStock())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalVentas = ventas.stream()
            .map(Venta::getPrecioTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int unidadesVendidas = ventas.stream().mapToInt(Venta::getCantidad).sum();
        
        System.out.println("\n┌─────────────────────────────────────────────┐");
        System.out.println("│         RESUMEN DEL INVENTARIO              │");
        System.out.println("├─────────────────────────────────────────────┤");
        System.out.printf("│ Total de modelos: %-25d │%n", totalBicicletas);
        System.out.printf("│ Total unidades en stock: %-18d │%n", totalStock);
        System.out.printf("│ Modelos sin stock: %-23d │%n", bicicletasSinStock);
        System.out.printf("│ Modelos con stock bajo: %-19d │%n", bicicletasStockBajo);
        System.out.println("├─────────────────────────────────────────────┤");
        System.out.printf("│ Valor de inventario: $%-21.0f │%n", valorInventario);
        System.out.printf("│ Valor venta potencial: $%-19.0f │%n", valorVentaPotencial);
        System.out.println("├─────────────────────────────────────────────┤");
        System.out.printf("│ Total de ventas: %-26d │%n", ventas.size());
        System.out.printf("│ Unidades vendidas: %-23d │%n", unidadesVendidas);
        System.out.printf("│ Ingresos por ventas: $%-20.0f │%n", totalVentas);
        System.out.println("└─────────────────────────────────────────────┘");
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private static void mostrarDetalleBicicleta(Bicicleta b) {
        System.out.println("\n┌─────────────────────────────────────────┐");
        System.out.println("│  ID: " + b.getId());
        System.out.println("│  Marca: " + b.getMarca());
        System.out.println("│  Modelo: " + b.getModelo());
        System.out.println("│  Tipo: " + b.getTipo());
        System.out.println("│  Color: " + b.getColor() + " | Talla: " + b.getTalla());
        System.out.println("│  Precio compra: $" + b.getPrecioCompra());
        System.out.println("│  Precio venta: $" + b.getPrecioVenta());
        System.out.println("│  Stock: " + b.getStock() + " (Mínimo: " + b.getStockMinimo() + ")");
        System.out.println("│  Estado: " + b.getEstado());
        System.out.println("│  Fecha ingreso: " + b.getFechaIngreso().format(formatoFecha));
        System.out.println("└─────────────────────────────────────────┘");
    }

    private static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextInt()) {
            System.out.print("✗ Ingrese un número válido: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static BigDecimal leerDecimal(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextBigDecimal()) {
            System.out.print("✗ Ingrese un número válido: ");
            scanner.next();
        }
        return scanner.nextBigDecimal();
    }

    private static String truncar(String texto, int longitud) {
        if (texto == null) return "";
        return texto.length() > longitud ? texto.substring(0, longitud) : texto;
    }

    private static void mostrarMenu() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║   SISTEMA DE INVENTARIO - BICICLETAS      ║");
        System.out.println("╠════════════════════════════════════════════╣");
        System.out.println("║  GESTIÓN DE INVENTARIO                     ║");
        System.out.println("║  1. Agregar nueva bicicleta                ║");
        System.out.println("║  2. Ver inventario completo                ║");
        System.out.println("║  3. Buscar por marca                       ║");
        System.out.println("║                                            ║");
        System.out.println("║  VENTAS                                    ║");
        System.out.println("║  4. Registrar venta                        ║");
        System.out.println("║  5. Ver historial de ventas                ║");
        System.out.println("║                                            ║");
        System.out.println("║  CONTROL DE STOCK                          ║");
        System.out.println("║  6. Ver bicicletas con stock bajo          ║");
        System.out.println("║  7. Actualizar stock                       ║");
        System.out.println("║                                            ║");
        System.out.println("║  MANTENIMIENTO                             ║");
        System.out.println("║  8. Editar bicicleta                       ║");
        System.out.println("║  9. Eliminar bicicleta                     ║");
        System.out.println("║                                            ║");
        System.out.println("║  REPORTES                                  ║");
        System.out.println("║  10. Ver reportes generales                ║");
        System.out.println("║                                            ║");
        System.out.println("║  0. Salir del sistema                      ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.print("→ ");
    }
}