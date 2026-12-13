package cl.duoc.tenis.modelo;

public enum TipoProducto {
    GOMA("Goma"), MADERO("Madero"), ACCESORIO("Accesorio");

    private final String etiqueta;
    TipoProducto(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
