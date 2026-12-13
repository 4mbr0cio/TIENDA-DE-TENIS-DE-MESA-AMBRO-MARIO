package cl.duoc.tenis.datos;

import java.sql.*;

public final class ConexionMysql implements Conexion {
    private final String url;
    private final String usuario;
    private final String clave;

    public ConexionMysql(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    public static ConexionMysql desdeEntorno() {
        return new ConexionMysql(
            System.getenv().getOrDefault("TIENDA_DB_URL", "jdbc:mysql://127.0.0.1:3306/tienda_tenis?connectionTimeZone=UTC&connectTimeout=5000&socketTimeout=10000"),
            System.getenv().getOrDefault("TIENDA_DB_USUARIO", "root"),
            System.getenv().getOrDefault("TIENDA_DB_CLAVE", "")
        );
    }

    @Override public Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }
}
