# Modelo entidad-relación

```mermaid
erDiagram
    MARCA ||--o{ PRODUCTO : clasifica
    PRODUCTO ||--o| CARRITO_PRODUCTO : agrega
    PRODUCTO ||--o{ CARRITO_ARMADO : goma_derecha
    PRODUCTO ||--o{ CARRITO_ARMADO : goma_reves
    PRODUCTO ||--o{ CARRITO_ARMADO : madero
    MARCA {
        BIGINT id PK
        VARCHAR nombre UK
    }
    PRODUCTO {
        BIGINT id PK
        VARCHAR sku UK
        BIGINT marca_id FK
        VARCHAR nombre
        VARCHAR tipo
        VARCHAR color
        DECIMAL precio
        INT stock
    }
    CARRITO_PRODUCTO {
        BIGINT producto_id PK,FK
        INT cantidad
    }
    CARRITO_CONTROL {
        INT id PK
    }
    CARRITO_ARMADO {
        BIGINT id PK
        BIGINT goma_derecha_id FK
        BIGINT goma_reves_id FK
        BIGINT madero_id FK
        DECIMAL costo_servicio
        DECIMAL descuento_pct
    }
```

La marca no se repite como texto en cada producto; los armados referencian los productos sin duplicar precios ni descripciones. La aplicación valida el tipo de cada componente y calcula subtotal y total a partir del catálogo actual. El carrito compartido tiene una tabla auxiliar `carrito_control` de una fila que serializa las operaciones que modifican reservas y stock. En el diagrama aparece sin relaciones de clave foránea: solo coordina las transacciones. No guarda datos de negocio adicionales.
