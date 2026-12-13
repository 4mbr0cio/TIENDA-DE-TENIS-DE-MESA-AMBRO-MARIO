package cl.duoc.tenis.modelo;

public final class Marca {
    private final Long id;
    private final String nombre;

    public Marca(Long id, String nombre) {
        this.id = id;
        this.nombre = Producto.texto(nombre, "Marca", 80);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
}
