package cl.duoc.tenis.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

public abstract class Producto {
    public static final int STOCK_MAXIMO = 1_000_000;
    private final Long id;
    private final String sku;
    private final Marca marca;
    private final String nombre;
    private final String color;
    private final BigDecimal precio;
    private final int stock;

    protected Producto(Long id, String sku, Marca marca, String nombre, String color, BigDecimal precio, int stock) {
        this.id = id;
        this.sku = texto(sku, "SKU", 36).toUpperCase(Locale.ROOT);
        this.marca = Objects.requireNonNull(marca, "Marca");
        this.nombre = texto(nombre, "Nombre", 120);
        this.color = color == null || color.isBlank() ? null : texto(color, "Color", 32);
        this.precio = monto(precio, false);
        if (stock < 0 || stock > STOCK_MAXIMO) {
            throw new IllegalArgumentException("El stock debe estar entre 0 y " + STOCK_MAXIMO + ".");
        }
        this.stock = stock;
    }

    public static Producto crear(TipoProducto tipo, Long id, String sku, Marca marca, String nombre,
                                 String color, BigDecimal precio, int stock) {
        if (tipo == null) throw new IllegalArgumentException("Selecciona un tipo.");
        return switch (tipo) {
            case GOMA -> new Goma(id, sku, marca, nombre, color, precio, stock);
            case MADERO -> new Madero(id, sku, marca, nombre, color, precio, stock);
            case ACCESORIO -> new Accesorio(id, sku, marca, nombre, color, precio, stock);
        };
    }

    public static String texto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank() || valor.strip().length() > maximo) {
            throw new IllegalArgumentException(campo + ": ingresa de 1 a " + maximo + " caracteres.");
        }
        return valor.strip();
    }

    public static BigDecimal monto(BigDecimal valor, boolean admiteCero) {
        if (valor == null || valor.signum() < 0 || (!admiteCero && valor.signum() == 0)
                || valor.compareTo(new BigDecimal("999999999999")) > 0) {
            throw new IllegalArgumentException("Monto inválido. Ingresa pesos chilenos enteros.");
        }
        try {
            return valor.setScale(0, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("No uses decimales para un monto en pesos chilenos.", e);
        }
    }

    public abstract TipoProducto getTipo();
    public abstract String getDescripcion();

    public BigDecimal subtotal(int cantidad) {
        if (cantidad < 0) throw new IllegalArgumentException("Cantidad inválida.");
        return precio.multiply(BigDecimal.valueOf(cantidad));
    }

    public BigDecimal subtotal() { return subtotal(1); }
    public Long getId() { return id; }
    public String getSku() { return sku; }
    public Marca getMarca() { return marca; }
    public String getNombre() { return nombre; }
    public String getColor() { return color; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }

    protected String nombreCompleto() { return marca.getNombre() + " " + nombre; }
    @Override public String toString() { return sku + " · " + getDescripcion(); }
}
