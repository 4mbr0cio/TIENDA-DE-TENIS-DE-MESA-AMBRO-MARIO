package cl.duoc.tenis.datos;

import cl.duoc.tenis.modelo.*;
import java.sql.*;
import java.util.*;

public final class JdbcTiendaDao implements TiendaDao {
    private static final String PRODUCTOS = """
        SELECT p.id,p.sku,p.nombre,p.tipo,p.color,p.precio,p.stock,m.id AS marca_id,m.nombre AS marca
        FROM producto p JOIN marca m ON p.marca_id=m.id
        """;
    private final Conexion conexion;

    public JdbcTiendaDao(Conexion conexion) { this.conexion = conexion; }

    @Override public List<Producto> listar() throws SQLException {
        try (Conexion.Sesion sesion = conexion.abrirSesion();
             PreparedStatement ps = sesion.conexion().prepareStatement(PRODUCTOS + " ORDER BY p.sku");
             ResultSet rs = ps.executeQuery()) {
            List<Producto> resultado = new ArrayList<>();
            while (rs.next()) resultado.add(mapear(rs));
            return resultado;
        }
    }

    @Override public long insertar(Producto p) throws SQLException {
        return transaccion(c -> {
            long marca = idMarca(c, p.getMarca().getNombre());
            try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO producto(sku,marca_id,nombre,tipo,color,precio,stock) VALUES(?,?,?,?,?,?,?)
                """, Statement.RETURN_GENERATED_KEYS)) {
                cargarProducto(ps, p, marca);
                verificarInsercion(ps.executeUpdate(), "producto");
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getLong(1);
                    throw new SQLException("No se recibió el ID del producto.");
                }
            }
        });
    }

    @Override public void actualizar(Producto p) throws SQLException {
        transaccion(c -> {
            Producto anterior = obtener(c, p.getId());
            long reservado = reservado(c, p.getId());
            if (p.getStock() < reservado)
                throw new IllegalArgumentException("El stock no puede ser menor que la cantidad en el carrito: " + reservado + ".");
            if (reservado > 0 && anterior.getTipo() != p.getTipo())
                throw new IllegalArgumentException("Retira el producto del carrito antes de cambiar su tipo.");
            long marca = idMarca(c, p.getMarca().getNombre());
            try (PreparedStatement ps = c.prepareStatement("""
                UPDATE producto SET sku=?,marca_id=?,nombre=?,tipo=?,color=?,precio=?,stock=? WHERE id=?
                """)) {
                cargarProducto(ps, p, marca);
                ps.setLong(8, p.getId());
                verificarFila(ps.executeUpdate(), "El producto no se pudo actualizar. Recarga el catálogo.");
            }
            return null;
        });
    }

    @Override public void eliminar(long id) throws SQLException {
        transaccion(c -> {
            if (reservado(c, id) > 0)
                throw new IllegalArgumentException("Retira el producto o el armado del carrito antes de eliminarlo.");
            verificarFila(ejecutar(c, "DELETE FROM producto WHERE id=?", id),
                "El producto ya no existe. Recarga el catálogo.");
            return null;
        });
    }

    @Override public void agregarProducto(long id, int cantidad) throws SQLException {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        transaccion(c -> {
            comprobarCapacidad(c, id, cantidad);
            int filas;
            try (PreparedStatement ps = c.prepareStatement("""
                UPDATE carrito_producto SET cantidad=cantidad+? WHERE producto_id=?
                """)) {
                ps.setInt(1, cantidad);
                ps.setLong(2, id);
                filas = ps.executeUpdate();
            }
            if (filas == 0) {
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO carrito_producto(producto_id,cantidad) VALUES (?,?)")) {
                    ps.setLong(1, id);
                    ps.setInt(2, cantidad);
                    verificarInsercion(ps.executeUpdate(), "línea del carrito");
                }
            } else {
                verificarFila(filas, "No se pudo actualizar la cantidad del carrito.");
            }
            return null;
        });
    }

    @Override public void agregarArmado(Armado a) throws SQLException {
        transaccion(c -> {
            Map<Long, Integer> cantidades = new LinkedHashMap<>();
            for (Producto p : a.componentes()) cantidades.merge(p.getId(), 1, Integer::sum);
            for (var par : cantidades.entrySet()) comprobarCapacidad(c, par.getKey(), par.getValue());
            if (obtener(c, a.getDerecha().getId()).getTipo() != TipoProducto.GOMA
                || obtener(c, a.getReves().getId()).getTipo() != TipoProducto.GOMA
                || obtener(c, a.getMadero().getId()).getTipo() != TipoProducto.MADERO)
                throw new IllegalArgumentException("Recarga el catálogo: cambiaron los componentes.");
            try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO carrito_armado(goma_derecha_id,goma_reves_id,madero_id,costo_servicio,descuento_pct)
                VALUES (?,?,?,?,?)
                """)) {
                ps.setLong(1, a.getDerecha().getId());
                ps.setLong(2, a.getReves().getId());
                ps.setLong(3, a.getMadero().getId());
                ps.setBigDecimal(4, a.getCostoServicio());
                ps.setBigDecimal(5, a.getDescuento());
                verificarInsercion(ps.executeUpdate(), "armado");
            }
            return null;
        });
    }

    @Override public List<LineaCarrito> listarCarrito() throws SQLException {
        return transaccion(c -> {
            List<LineaCarrito> lineas = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(PRODUCTOS
                    .replace("SELECT p.id", "SELECT cp.cantidad AS cantidad,p.id")
                    + " JOIN carrito_producto cp ON cp.producto_id=p.id ORDER BY p.sku");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = mapear(rs);
                    lineas.add(new LineaCarrito(LineaCarrito.Tipo.PRODUCTO, p.getId(), p.getSku(),
                        p.getDescripcion(), rs.getInt("cantidad"), p.getPrecio()));
                }
            }
            try (PreparedStatement ps = c.prepareStatement("""
                SELECT id,goma_derecha_id,goma_reves_id,madero_id,costo_servicio,descuento_pct
                FROM carrito_armado ORDER BY id
                """); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Armado a = new Armado(
                        (Goma) obtener(c, rs.getLong("goma_derecha_id")),
                        (Goma) obtener(c, rs.getLong("goma_reves_id")),
                        (Madero) obtener(c, rs.getLong("madero_id")),
                        rs.getBigDecimal("costo_servicio"), rs.getBigDecimal("descuento_pct"));
                    long id = rs.getLong("id");
                    lineas.add(new LineaCarrito(LineaCarrito.Tipo.ARMADO, id, "ARM-" + id,
                        a.descripcion(), 1, a.total()));
                }
            }
            return lineas;
        });
    }

    @Override public void quitarLinea(LineaCarrito l) throws SQLException {
        transaccion(c -> {
            String sql = switch (l.tipo()) {
                case PRODUCTO -> "DELETE FROM carrito_producto WHERE producto_id=?";
                case ARMADO -> "DELETE FROM carrito_armado WHERE id=?";
            };
            verificarFila(ejecutar(c, sql, l.id()), "La línea ya no existe. Vuelve a abrir el carrito.");
            return null;
        });
    }

    @Override public void vaciarCarrito() throws SQLException {
        transaccion(c -> {
            try (PreparedStatement p = c.prepareStatement("DELETE FROM carrito_producto");
                 PreparedStatement a = c.prepareStatement("DELETE FROM carrito_armado")) {
                p.executeUpdate();
                a.executeUpdate();
            }
            return null;
        });
    }

    private Producto obtener(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(PRODUCTOS + " WHERE p.id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("El producto ya no existe. Recarga el catálogo.");
                return mapear(rs);
            }
        }
    }

    private static Producto mapear(ResultSet rs) throws SQLException {
        return Producto.crear(TipoProducto.valueOf(rs.getString("tipo")), rs.getLong("id"),
            rs.getString("sku"), new Marca(rs.getLong("marca_id"), rs.getString("marca")),
            rs.getString("nombre"), rs.getString("color"), rs.getBigDecimal("precio"), rs.getInt("stock"));
    }

    private static void cargarProducto(PreparedStatement ps, Producto p, long marca) throws SQLException {
        ps.setString(1, p.getSku());
        ps.setLong(2, marca);
        ps.setString(3, p.getNombre());
        ps.setString(4, p.getTipo().name());
        ps.setString(5, p.getColor());
        ps.setBigDecimal(6, p.getPrecio());
        ps.setInt(7, p.getStock());
    }

    private long idMarca(Connection c, String nombre) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM marca WHERE nombre=?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getLong(1); }
        }
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO marca(nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            verificarInsercion(ps.executeUpdate(), "marca");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
                throw new SQLException("No se recibió el ID de la marca.");
            }
        }
    }

    private long reservado(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("""
            SELECT COALESCE(SUM(unidades),0) FROM (
                SELECT cantidad AS unidades FROM carrito_producto WHERE producto_id=?
                UNION ALL SELECT 1 FROM carrito_armado WHERE goma_derecha_id=?
                UNION ALL SELECT 1 FROM carrito_armado WHERE goma_reves_id=?
                UNION ALL SELECT 1 FROM carrito_armado WHERE madero_id=?
            ) movimientos
            """)) {
            for (int i = 1; i <= 4; i++) ps.setLong(i, id);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getLong(1); }
        }
    }

    private void comprobarCapacidad(Connection c, long id, int solicitado) throws SQLException {
        Producto p = obtener(c, id);
        if (reservado(c, id) + solicitado > p.getStock())
            throw new IllegalArgumentException("Stock insuficiente para " + p.getSku() + " considerando el carrito.");
    }

    private static int ejecutar(Connection c, String sqlFijo, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sqlFijo)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }

    private static void verificarFila(int filas, String mensaje) {
        if (filas != 1) throw new IllegalArgumentException(mensaje);
    }

    private static void verificarInsercion(int filas, String entidad) throws SQLException {
        if (filas != 1) throw new SQLException("No se insertó una fila para: " + entidad + ".");
    }

    @FunctionalInterface private interface Trabajo<T> { T aplicar(Connection c) throws SQLException; }

    private <T> T transaccion(Trabajo<T> trabajo) throws SQLException {
        try (Conexion.Sesion sesion = conexion.abrirSesion()) {
            Connection c = sesion.conexion();
            c.setAutoCommit(false);
            try {
                try (PreparedStatement lock = c.prepareStatement("SELECT id FROM carrito_control WHERE id=1 FOR UPDATE");
                     ResultSet rs = lock.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Falta inicializar carrito_control. Ejecuta 02_esquema.sql.");
                }
                T resultado = trabajo.aplicar(c);
                c.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException fallo) { e.addSuppressed(fallo); }
                throw e;
            }
        }
    }
}
