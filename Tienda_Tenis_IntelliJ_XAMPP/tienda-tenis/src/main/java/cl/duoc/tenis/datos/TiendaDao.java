package cl.duoc.tenis.datos;

import cl.duoc.tenis.modelo.*;
import java.sql.SQLException;
import java.util.List;

public interface TiendaDao {
    List<Producto> listar() throws SQLException;
    long insertar(Producto producto) throws SQLException;
    void actualizar(Producto producto) throws SQLException;
    void eliminar(long productoId) throws SQLException;
    void agregarProducto(long productoId, int cantidad) throws SQLException;
    void agregarArmado(Armado armado) throws SQLException;
    List<LineaCarrito> listarCarrito() throws SQLException;
    void quitarLinea(LineaCarrito linea) throws SQLException;
    void vaciarCarrito() throws SQLException;
}
