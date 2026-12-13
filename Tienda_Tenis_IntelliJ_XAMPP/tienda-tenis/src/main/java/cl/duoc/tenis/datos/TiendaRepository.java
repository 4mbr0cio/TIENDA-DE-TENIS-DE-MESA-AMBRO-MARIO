package cl.duoc.tenis.datos;

import cl.duoc.tenis.modelo.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;
import java.util.function.Predicate;

public final class TiendaRepository {
    private final TiendaDao dao;

    public TiendaRepository(TiendaDao dao) { this.dao = Objects.requireNonNull(dao); }

    public List<Producto> listar() throws SQLException { return dao.listar(); }

    public List<Producto> buscar(String texto) throws SQLException {
        return dao.listar().stream().filter(criterioBusqueda(texto)).toList();
    }

    public Predicate<Producto> criterioBusqueda(String texto) {
        String filtro = texto == null ? "" : texto.strip().toLowerCase(Locale.ROOT);
        return producto -> (producto.getSku() + " " + producto.getDescripcion() + " " + producto.getTipo())
                .toLowerCase(Locale.ROOT).contains(filtro);
    }

    public long crear(Producto producto) throws SQLException { return dao.insertar(producto); }

    public void actualizar(Producto producto) throws SQLException {
        if (producto.getId() == null) throw new IllegalArgumentException("Selecciona un producto del catálogo.");
        dao.actualizar(producto);
    }

    public void eliminar(long id) throws SQLException { dao.eliminar(id); }
    public void agregarAlCarrito(long id) throws SQLException { agregarAlCarrito(id, 1); }
    public void agregarAlCarrito(long id, int cantidad) throws SQLException { dao.agregarProducto(id, cantidad); }
    public void agregarAlCarrito(Armado armado) throws SQLException { dao.agregarArmado(armado); }
    public List<LineaCarrito> carrito() throws SQLException { return dao.listarCarrito(); }
    public void quitar(LineaCarrito linea) throws SQLException { dao.quitarLinea(linea); }
    public void vaciarCarrito() throws SQLException { dao.vaciarCarrito(); }

    public BigDecimal total(List<LineaCarrito> lineas) {
        BigDecimal total = BigDecimal.ZERO;
        for (LineaCarrito linea : lineas) total = total.add(linea.subtotal());
        return total;
    }
}
