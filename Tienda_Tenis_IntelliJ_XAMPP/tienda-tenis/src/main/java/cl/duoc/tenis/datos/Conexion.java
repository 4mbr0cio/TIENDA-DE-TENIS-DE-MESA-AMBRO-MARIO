package cl.duoc.tenis.datos;

import java.sql.*;

@FunctionalInterface
public interface Conexion {
    Connection abrir() throws SQLException;

    default void cerrar(Connection conexion) throws SQLException { conexion.close(); }

    // Mantiene el cierre automático incluso si una consulta o transacción falla.
    default Sesion abrirSesion() throws SQLException { return new Sesion(this, abrir()); }

    record Sesion(Conexion origen, Connection conexion) implements AutoCloseable {
        @Override public void close() throws SQLException { origen.cerrar(conexion); }
    }
}
