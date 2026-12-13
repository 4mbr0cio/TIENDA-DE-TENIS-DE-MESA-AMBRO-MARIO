# Ambaruzz · Tienda de Tenis de Mesa

Proyecto de escritorio JavaFX + Maven, preparado para importar en **IntelliJ IDEA con JDK 21** y usar el servicio **MySQL de XAMPP**. Conserva el diseño del FXML del equipo, con controles vinculados, campos de precio y stock y una ventana separada para el carrito.

## 1. XAMPP en Windows

1. En XAMPP Control Panel, inicia **MySQL**. Inicia también **Apache** si vas a abrir **phpMyAdmin** con el botón **Admin** de MySQL; Java no necesita Apache.
2. En phpMyAdmin, abre la pestaña **Importar** e importa en orden `sql/01_crear_base.sql`, `sql/02_esquema.sql` y, si quieres productos de prueba, `sql/03_datos_demo.sql`. Los scripts no eliminan datos. El nombre de la base es `tienda_tenis`.
3. El programa usa por defecto `127.0.0.1:3306`, usuario local `root` y contraseña vacía, como en muchas instalaciones de prueba de XAMPP. Si tu instalación es distinta, cambia la configuración local, no el código fuente.

## 2. IntelliJ IDEA

1. Descomprime el ZIP. En IntelliJ, elige **File → Open** y abre la carpeta `tienda-tenis` que contiene `pom.xml`. Acepta cargar Maven en un proyecto que hayas revisado.
2. En **File → Project Structure → Project SDK** selecciona **JDK 21**. En **Settings → Build, Execution, Deployment → Build Tools → Maven → Runner** usa **Project JDK**.
3. Abre **Run → Edit Configurations → + → Maven**. Como **Working directory** selecciona la carpeta con el `pom.xml`. En el campo del comando escribe `javafx:run`. Ejecuta esa configuración.
4. Si tu puerto es **3307**, agrega en esa configuración la variable de entorno:
   - Nombre: `TIENDA_DB_URL`
   - Valor: `jdbc:mysql://127.0.0.1:3307/tienda_tenis?connectionTimeZone=UTC&connectTimeout=5000&socketTimeout=10000`
5. Si corresponde, agrega `TIENDA_DB_USUARIO` y `TIENDA_DB_CLAVE` con tus valores locales. No los guardes en Git ni compartas contraseñas. Para un entorno que no sea una práctica local, usa un usuario de aplicación limitado, no `root`.

Puedes seguir editando la vista en Scene Builder abriendo `src/main/resources/cl/duoc/tenis/tienda.fxml`. Conserva los `fx:id` y los eventos `onAction` para que los botones sigan conectados.

## 3. Prueba rápida

- **Nuevo → Guardar**: crea, por ejemplo, un accesorio con SKU `PRUEBA-01`, marca y nombre, precio `5000` y stock `8`. Los montos son pesos chilenos enteros, sin separador de miles.
- **Buscar**: escribe parte del SKU, nombre o marca. **Recargar catálogo** recupera todos los productos. Selecciona un producto, cambia algún dato y pulsa **Actualizar**. Usa **Eliminar** con un producto de prueba.
- **Carrito**: selecciona un producto, indica la cantidad y pulsa **Agregar al carrito**. Abre **Ver carrito** para comprobar el subtotal y quitar líneas. El carrito es compartido en esa base y no representa un pago ni una venta cerrada.
- **Armado**: marca **Armado de paleta** y selecciona goma de derecha, goma de revés y madero. Indica el costo del servicio. Si marcas **Descuento de socio**, puedes ingresar el porcentaje. Por ejemplo, con los datos demo, costo `1000` y descuento `10`, el total es `54000`. Son valores de prueba, no políticas comerciales asumidas.
- **Persistencia**: cierra y vuelve a abrir la app. El catálogo y el carrito siguen en la base. Si un producto está en el carrito, retíralo antes de eliminarlo o bajar su stock por debajo de lo reservado.

## Estructura

- `modelo`: `Producto` abstracto, subclases, interfaz, marca, armado y líneas del carrito.
- `controlador`: JavaFX, validación y coordinación de las dos vistas.
- `datos`: Repository → interfaz DAO → implementación JDBC → base relacional. El SQL recibe valores por parámetros.
- `sql`: creación, esquema y datos opcionales. El [modelo entidad-relación](sql/MER.md) acompaña el esquema.
- `src/test`: pruebas de modelo, DAO y controles JavaFX. El perfil de pruebas usa H2 en modo MySQL; la aplicación usa Connector/J y la base XAMPP.

No se incluyen carpetas de compilación ni dependencias descargadas. El ZIP es código para incorporar a su repositorio existente; no contiene ni reemplaza su historial Git. Si van a trabajar colaborativamente, cada integrante debe incorporar cambios reales y verificables desde su propia cuenta.

## Actualización técnica de la pauta

- La tabla filtra mientras escribes en **Buscar/Consultar** por SKU, descripción o tipo. Borra el texto para volver a todos los resultados.
- La capa JDBC cierra la conexión en cada operación y comprueba cuántas filas se escriben al guardar, actualizar o eliminar un producto.
- Los botones del carrito están vinculados por FXML. **Quitar selección** se habilita al elegir una fila y **Vaciar carrito** cuando hay elementos.
- El MER incluye la tabla auxiliar `carrito_control`. El esquema SQL no cambió.

Si ya creaste `tienda_tenis` en XAMPP, no vuelvas a importar los scripts para usar esta actualización. Descomprime el proyecto en otra carpeta de respaldo o reemplaza únicamente `src`, `sql/MER.md` y `README.md` en tu proyecto actual. Si abres una copia nueva, abre el `pom.xml` de la carpeta `tienda-tenis`, y conserva tu configuración Maven `javafx:run` y `TIENDA_DB_URL` con el puerto local (3307 si esa es tu instalación).
