# 📘 DOCUMENTACIÓN COMPLETA DEL CÓDIGO - AUTOEXPRESS

## Índice
1. [Estructura General del Proyecto](#estructura-general)
2. [Paquete MODELO](#paquete-modelo)
3. [Paquete VISTA](#paquete-vista)
4. [Paquete CONTROLADOR](#paquete-controlador)
5. [Paquete UTILIDADES](#paquete-utilidades)
6. [Base de Datos](#base-de-datos)
7. [Flujos de Trabajo](#flujos-de-trabajo)

---

## 1. ESTRUCTURA GENERAL DEL PROYECTO {#estructura-general}

El proyecto AUTOEXPRESS sigue el patrón de diseño **MVC (Modelo-Vista-Controlador)**:

```
AUTOEXPRESS/
├── src/
│   ├── MODELO/          → Clases de datos y acceso a BD
│   ├── VISTA/           → Interfaces gráficas (ventanas)
│   ├── CONTROLADOR/     → Lógica de negocio
│   └── UTILIDADES/      → Funciones auxiliares
├── lib/                 → Librerías externas (SQLite, SLF4J)
├── build/               → Archivos compilados (.class)
└── vehiculos.db         → Base de datos SQLite
```

### ¿Qué es MVC?

**Modelo-Vista-Controlador** es un patrón de diseño que separa el código en 3 capas:

- **MODELO**: Maneja los datos y la base de datos
- **VISTA**: Muestra la interfaz gráfica al usuario
- **CONTROLADOR**: Contiene la lógica de negocio

**Beneficios:**
- Código más organizado
- Fácil de mantener
- Cambios en una capa no afectan las otras

---

## 2. PAQUETE MODELO {#paquete-modelo}

### 2.1 Vehiculo.java

**Propósito:** Representa un vehículo del inventario.

**Concepto:** Esta clase es un **POJO** (Plain Old Java Object), es decir,
una clase simple que solo contiene datos y sus getters/setters.

```java
public class Vehiculo {
    // Atributos privados (encapsulación)
    private int id;              // ID único en la base de datos
    private String placa;        // Placa del vehículo (ej: "ABC123")
    private String marca;        // Marca (ej: "Toyota")
    private String modelo;       // Modelo (ej: "Corolla")
    private int anio;            // Año de fabricación
    private String color;        // Color del vehículo
    private double precioCompra; // Precio al que se compró
    private double precioVenta;  // Precio al que se venderá
    private int kilometraje;     // Kilómetros recorridos
    private String estado;       // Estado (Disponible, Vendido, etc.)
    private String descripcion;  // Descripción del vehículo
    private String notas;        // Notas adicionales
    
    // Campos adicionales
    private String fechaIngreso;    // Cuándo se agregó al inventario
    private String fechaVenta;      // Cuándo se vendió (null si no)
    private boolean destacado;      // Si se muestra como destacado
    private boolean promocion;      // Si está en promoción
    private String tipoVehiculo;    // Tipo: Sedán, SUV, etc.
    private String combustible;     // Tipo de combustible
    private String transmision;     // Manual o Automática
    private String listaImagenes;   // Rutas de imágenes separadas por coma
}
```

**Getters y Setters:** Métodos para acceder y modificar los atributos.

Ejemplo:
```java
// Getter: obtiene el valor
public String getMarca() {
    return marca;  // Devuelve la marca del vehículo
}

// Setter: establece el valor
public void setMarca(String marca) {
    this.marca = marca;  // Asigna la marca al vehículo
}
```

**¿Por qué usar getters/setters en lugar de atributos públicos?**
- **Encapsulación**: Los datos están protegidos
- **Validación**: Podemos validar antes de asignar
- **Flexibilidad**: Podemos cambiar la implementación interna sin afectar el código que usa la clase

**Método especial:**
```java
public double calcularGanancia() {
    // Calcula la ganancia potencial
    return precioVenta - precioCompra;
}
```

---

### 2.2 Gestor_vehiculoDAO.java

**Propósito:** Maneja todas las operaciones con la base de datos de vehículos.

**DAO = Data Access Object** (Objeto de Acceso a Datos)

Este patrón separa la lógica de negocio de la lógica de acceso a datos.

**Conexión a la base de datos:**

```java
public class Gestor_vehiculoDAO {
    private Connection connection;  // Conexión a la base de datos SQLite
    
    public Gestor_vehiculoDAO() {
        // Obtener conexión (Singleton Pattern)
        this.connection = Conexion_BaseDatos.getInstance().getConnection();
        
        // Verificar que la conexión existe
        if (this.connection != null) {
            System.out.println("✓ Conexión establecida con la base de datos");
        } else {
            System.out.println("✗ Error al conectar con la base de datos");
        }
    }
}
```

**CRUD Completo:**

#### CREATE - Insertar vehículo

```java
public int insertar(Vehiculo vehiculo) {
    // Sentencia SQL para insertar
    String sql = "INSERT INTO VEHICULO (placa, marca, modelo, ...) VALUES (?, ?, ?, ...)";
    
    try (PreparedStatement pst = connection.prepareStatement(sql, 
         Statement.RETURN_GENERATED_KEYS)) {
        
        // Asignar valores (? son placeholders)
        pst.setString(1, vehiculo.getPlaca());    // Primer ?
        pst.setString(2, vehiculo.getMarca());    // Segundo ?
        pst.setString(3, vehiculo.getModelo());   // Tercer ?
        // ... más asignaciones
        
        // Ejecutar INSERT
        int filasAfectadas = pst.executeUpdate();
        
        if (filasAfectadas > 0) {
            // Obtener el ID generado automáticamente
            ResultSet rs = pst.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);  // Retornar el ID
            }
        }
    } catch (SQLException e) {
        System.out.println("✗ Error al insertar: " + e.getMessage());
    }
    
    return -1;  // Error
}
```

**Conceptos clave:**

1. **PreparedStatement**: Previene inyección SQL
   - Los valores se pasan de forma segura
   - SQL: `SELECT * FROM VEHICULO WHERE id = ?`
   - En lugar de: `SELECT * FROM VEHICULO WHERE id = ` + id

2. **try-with-resources**: Cierra automáticamente los recursos
   ```java
   try (PreparedStatement pst = ...) {
       // Código
   }  // pst se cierra automáticamente aquí
   ```

3. **RETURN_GENERATED_KEYS**: Obtiene el ID auto-generado

#### READ - Consultar vehículos

```java
public List<Vehiculo> obtenerTodos() {
    List<Vehiculo> vehiculos = new ArrayList<>();
    String sql = "SELECT * FROM VEHICULO ORDER BY id DESC";
    
    try (Statement st = connection.createStatement();
         ResultSet rs = st.executeQuery(sql)) {
        
        // Recorrer todos los resultados
        while (rs.next()) {
            Vehiculo v = new Vehiculo();
            
            // Leer cada columna del resultado
            v.setId(rs.getInt("id"));
            v.setPlaca(rs.getString("placa"));
            v.setMarca(rs.getString("marca"));
            v.setModelo(rs.getString("modelo"));
            v.setAnio(rs.getInt("anio"));
            // ... más campos
            
            vehiculos.add(v);  // Agregar a la lista
        }
        
    } catch (SQLException e) {
        System.out.println("✗ Error al consultar: " + e.getMessage());
    }
    
    return vehiculos;
}
```

**ResultSet**: Conjunto de resultados de una consulta SQL
- Es como una tabla en memoria
- `next()`: Avanza a la siguiente fila
- `getString()`, `getInt()`: Obtiene el valor de una columna

#### UPDATE - Actualizar vehículo

```java
public boolean actualizar(Vehiculo vehiculo) {
    String sql = "UPDATE VEHICULO SET placa=?, marca=?, modelo=?, ... WHERE id=?";
    
    try (PreparedStatement pst = connection.prepareStatement(sql)) {
        // Asignar valores nuevos
        pst.setString(1, vehiculo.getPlaca());
        pst.setString(2, vehiculo.getMarca());
        // ... más campos
        pst.setInt(22, vehiculo.getId());  // WHERE id=?
        
        // Ejecutar UPDATE
        int filasAfectadas = pst.executeUpdate();
        return filasAfectadas > 0;  // true si actualizó algo
        
    } catch (SQLException e) {
        System.out.println("✗ Error al actualizar: " + e.getMessage());
        return false;
    }
}
```

#### DELETE - Eliminar vehículo

```java
public boolean eliminar(int id) {
    String sql = "DELETE FROM VEHICULO WHERE id = ?";
    
    try (PreparedStatement pst = connection.prepareStatement(sql)) {
        pst.setInt(1, id);  // Asignar el ID a eliminar
        
        int filasAfectadas = pst.executeUpdate();
        return filasAfectadas > 0;
        
    } catch (SQLException e) {
        System.out.println("✗ Error al eliminar: " + e.getMessage());
        return false;
    }
}
```

**Búsquedas avanzadas:**

```java
public List<Vehiculo> buscar(String criterio) {
    // Busca en múltiples campos a la vez
    String sql = "SELECT * FROM VEHICULO WHERE " +
                 "placa LIKE ? OR " +
                 "marca LIKE ? OR " +
                 "modelo LIKE ? OR " +
                 "color LIKE ? OR " +
                 "descripcion LIKE ?";
    
    // Convertir criterio a patrón SQL
    String patron = "%" + criterio + "%";  // %Toyota% busca "Toyota" en cualquier parte
    
    List<Vehiculo> resultados = new ArrayList<>();
    
    try (PreparedStatement pst = connection.prepareStatement(sql)) {
        // Asignar el mismo patrón a todos los campos
        pst.setString(1, patron);
        pst.setString(2, patron);
        pst.setString(3, patron);
        pst.setString(4, patron);
        pst.setString(5, patron);
        
        ResultSet rs = pst.executeQuery();
        
        while (rs.next()) {
            // Crear vehículo con los datos encontrados
            Vehiculo v = crearVehiculoDesdeResultSet(rs);
            resultados.add(v);
        }
    } catch (SQLException e) {
        System.out.println("✗ Error en búsqueda: " + e.getMessage());
    }
    
    return resultados;
}
```

**LIKE en SQL:**
- `%`: Representa cualquier cantidad de caracteres
- `Toyota%`: Empieza con "Toyota"
- `%Toyota`: Termina con "Toyota"
- `%Toyota%`: Contiene "Toyota" en cualquier parte

**Filtros específicos:**

```java
public List<Vehiculo> filtrarPorPrecio(double min, double max) {
    String sql = "SELECT * FROM VEHICULO WHERE precioVenta BETWEEN ? AND ?";
    // BETWEEN incluye los valores min y max
}

public List<Vehiculo> buscarPorMarca(String marca) {
    String sql = "SELECT * FROM VEHICULO WHERE LOWER(marca) = LOWER(?)";
    // LOWER() convierte a minúsculas para comparación sin case-sensitive
}

public List<Vehiculo> obtenerDisponibles() {
    String sql = "SELECT * FROM VEHICULO WHERE estado = 'Disponible'";
}
```

**Métodos de conteo:**

```java
public int contarTotal() {
    String sql = "SELECT COUNT(*) as total FROM VEHICULO";
    // COUNT(*) cuenta todas las filas
    
    try (Statement st = connection.createStatement();
         ResultSet rs = st.executeQuery(sql)) {
        if (rs.next()) {
            return rs.getInt("total");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}
```

---

### 2.3 Conexion_BaseDatos.java

**Propósito:** Maneja la conexión única con SQLite.

**Patrón Singleton:** Garantiza una sola instancia de conexión.

```java
public class Conexion_BaseDatos {
    // Instancia única (static = compartida por todos)
    private static Conexion_BaseDatos instancia;
    
    // Conexión a la base de datos
    private Connection connection;
    
    // URL de la base de datos (archivo vehiculos.db)
    private static final String DB_URL = "jdbc:sqlite:vehiculos.db";
    
    // Constructor privado (nadie puede crear instancias desde afuera)
    private Conexion_BaseDatos() {
        try {
            // Cargar el driver de SQLite
            Class.forName("org.sqlite.JDBC");
            System.out.println("✓ Driver SQLite cargado correctamente");
            
            // Establecer conexión
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("✓ Conexión a base de datos establecida");
            
            // Crear tablas si no existen
            crearTablas();
            
        } catch (ClassNotFoundException e) {
            System.out.println("✗ Error: Driver SQLite no encontrado");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("✗ Error al conectar con la base de datos");
            e.printStackTrace();
        }
    }
    
    // Método para obtener la instancia única (Singleton)
    public static synchronized Conexion_BaseDatos getInstance() {
        if (instancia == null) {
            // Primera vez: crear la instancia
            instancia = new Conexion_BaseDatos();
        }
        return instancia;  // Siempre devuelve la misma instancia
    }
    
    // Obtener la conexión
    public Connection getConnection() {
        try {
            // Verificar si la conexión está cerrada
            if (connection == null || connection.isClosed()) {
                // Reconectar si es necesario
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            System.out.println("✗ Error al verificar conexión");
            e.printStackTrace();
        }
        return connection;
    }
    
    // Crear las tablas de la base de datos
    private void crearTablas() {
        String sqlVehiculo = """
            CREATE TABLE IF NOT EXISTS VEHICULO (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                placa TEXT UNIQUE NOT NULL,
                marca TEXT NOT NULL,
                modelo TEXT NOT NULL,
                anio INTEGER NOT NULL,
                color TEXT,
                precioCompra REAL NOT NULL,
                precioVenta REAL NOT NULL,
                kilometraje INTEGER NOT NULL,
                estado TEXT NOT NULL DEFAULT 'Disponible',
                descripcion TEXT,
                notas TEXT,
                fechaIngreso TEXT DEFAULT CURRENT_TIMESTAMP,
                fechaVenta TEXT,
                destacado INTEGER DEFAULT 0,
                promocion INTEGER DEFAULT 0,
                tipoVehiculo TEXT,
                combustible TEXT,
                transmision TEXT,
                listaImagenes TEXT
            )
        """;
        
        // Ejecutar SQL para crear tabla
        try (Statement st = connection.createStatement()) {
            st.execute(sqlVehiculo);
            System.out.println("✓ Tablas creadas/verificadas correctamente");
        } catch (SQLException e) {
            System.out.println("✗ Error al crear tablas");
            e.printStackTrace();
        }
    }
}
```

**Conceptos clave:**

1. **synchronized**: Evita problemas en aplicaciones multi-hilo
   - Solo un hilo puede ejecutar getInstance() a la vez

2. **CREATE TABLE IF NOT EXISTS**: Crea la tabla solo si no existe
   - No da error si ya existe

3. **AUTOINCREMENT**: El ID se genera automáticamente
   - 1, 2, 3, 4... incrementalmente

4. **UNIQUE**: No permite valores duplicados
   - Cada placa debe ser única

5. **NOT NULL**: El campo es obligatorio
   - No puede estar vacío

6. **DEFAULT**: Valor por defecto si no se especifica
   - `estado TEXT NOT NULL DEFAULT 'Disponible'`
   - Si no se pasa el estado, será "Disponible"

---

## 3. PAQUETE VISTA {#paquete-vista}

### 3.1 Principal.java

**Propósito:** Ventana principal del sistema con la tabla de inventario.

**Componentes principales:**

1. **JTable (jTable1)**: Tabla que muestra los vehículos
2. **JComboBox (comboOrdenar)**: Menú para ordenar
3. **JTextField (buscador)**: Campo de búsqueda
4. **Botones**:
   - AGREGAR: Abre ventana para agregar vehículo
   - EDITAR: Abre ventana para editar vehículo
   - ELIMINAR: Elimina vehículo seleccionado
   - MARCAR COMO VENDIDO: Cambia estado a vendido
   - VER DETALLES: Muestra información completa
   - EXPORTAR PDF: Genera reporte HTML

**Flujo de carga de datos:**

```
Usuario abre aplicación
    ↓
Constructor Principal()
    ↓
cargarVehiculos()
    ↓
gestorDAO.obtenerTodos()
    ↓
SELECT * FROM VEHICULO
    ↓
Crear objetos Vehiculo
    ↓
mostrarVehiculos(lista)
    ↓
Agregar filas a la tabla
    ↓
Usuario ve los vehículos
```

**Eventos de botones:**

```java
// Configurar eventos (en el constructor)
configurarEventos();

private void configurarEventos() {
    // Lambda: forma corta de definir un ActionListener
    editarbtn.addActionListener(evt -> editarVehiculo());
    
    // Es equivalente a:
    editarbtn.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent evt) {
            editarVehiculo();
        }
    });
}
```

**Flujo de búsqueda:**

```
Usuario escribe "Toyota" y presiona Enter
    ↓
buscarVehiculos()
    ↓
Obtener texto del campo buscador
    ↓
gestorDAO.buscar("Toyota")
    ↓
SELECT * FROM VEHICULO WHERE marca LIKE '%Toyota%' OR...
    ↓
Retorna lista de vehículos encontrados
    ↓
vehiculosActuales = resultados
    ↓
mostrarVehiculos(resultados)
    ↓
Tabla muestra solo los resultados
```

**Flujo de ordenamiento:**

```
Usuario selecciona "Precio: Mayor a Menor"
    ↓
ordenarVehiculos()
    ↓
Obtener criterio seleccionado
    ↓
switch (criterio)
    case "Precio: Mayor a Menor":
        vehiculosActuales.sort(...)
    ↓
mostrarVehiculos(vehiculosActuales)
    ↓
Tabla se reordena visualmente
```

**Métodos auxiliares:**

```java
private void limpiarTabla() {
    // Elimina todas las filas de la tabla
    while (modeloTabla.getRowCount() > 0) {
        modeloTabla.removeRow(0);
    }
}

private Vehiculo obtenerVehiculoSeleccionado() {
    // Obtiene el vehículo de la fila seleccionada
    int filaSeleccionada = jTable1.getSelectedRow();
    
    if (filaSeleccionada == -1) {
        // No hay selección
        JOptionPane.showMessageDialog(this,
            "Por favor seleccione un vehículo de la tabla",
            "Ningún vehículo seleccionado",
            JOptionPane.WARNING_MESSAGE);
        return null;
    }
    
    // Obtener el ID de la primera columna
    int id = (int) modeloTabla.getValueAt(filaSeleccionada, 0);
    
    // Buscar el vehículo completo en la base de datos
    return gestorDAO.buscarPorId(id);
}
```

---

### 3.2 Agregar.java

**Propósito:** Ventana para agregar nuevos vehículos.

**Componentes:**
- TextFields para cada dato del vehículo
- Choice (dropdown) para el estado
- Botones GUARDAR y CANCELAR

**Validación de datos:**

```java
private boolean validarCampos() {
    // Verificar campos obligatorios uno por uno
    
    if (jTextField1.getText().trim().isEmpty()) {
        // trim() elimina espacios al inicio y fin
        // isEmpty() verifica si está vacío
        JOptionPane.showMessageDialog(this,
            "La placa es obligatoria",
            "Campo requerido",
            JOptionPane.WARNING_MESSAGE);
        jTextField1.requestFocus();  // Poner cursor en ese campo
        return false;
    }
    
    // ... más validaciones
    
    return true;  // Todos los campos son válidos
}
```

**Flujo de guardado:**

```
Usuario llena formulario y hace click en GUARDAR
    ↓
agregarVehiculo()
    ↓
validarCampos()
    ↓
¿Campos válidos?
    NO → Mostrar error y terminar
    SÍ → Continuar
    ↓
Crear objeto Vehiculo
    ↓
vehiculo.setPlaca(jTextField1.getText())
vehiculo.setMarca(jTextField2.getText())
... (asignar todos los campos)
    ↓
gestorDAO.insertar(vehiculo)
    ↓
INSERT INTO VEHICULO (...)
    ↓
¿Insertó correctamente?
    SÍ → Mostrar mensaje de éxito
          Recargar tabla en ventana principal
          ¿Agregar otro?
              SÍ → Limpiar campos
              NO → Cerrar ventana
    NO → Mostrar mensaje de error
```

**Manejo de errores:**

```java
try {
    // Convertir texto a número
    int anio = Integer.parseInt(jTextField4.getText().trim());
    
    // Si llega aquí, la conversión fue exitosa
    vehiculo.setAnio(anio);
    
} catch (NumberFormatException e) {
    // El usuario escribió texto en lugar de número
    JOptionPane.showMessageDialog(this,
        "El año debe ser un número válido",
        "Error de formato",
        JOptionPane.ERROR_MESSAGE);
    return;  // Salir del método
}
```

**Try-Catch:** Maneja errores que pueden ocurrir

- **try**: Intenta ejecutar el código
- **catch**: Si hay error, ejecuta este bloque
- **NumberFormatException**: Error al convertir texto a número

---

### 3.3 Editar.java

**Propósito:** Ventana para editar vehículos existentes.

**Similar a Agregar.java pero:**
- Recibe un vehículo existente en el constructor
- Pre-carga los campos con los datos actuales
- Usa UPDATE en lugar de INSERT

**Constructor:**

```java
public Editar(Principal principal, Vehiculo vehiculo) {
    this.ventanaPrincipal = principal;  // Referencia a ventana principal
    this.vehiculoOriginal = vehiculo;   // Vehículo a editar
    this.gestorDAO = new Gestor_vehiculoDAO();
    
    initComponents();           // Crear componentes visuales
    cargarDatosVehiculo();     // Pre-llenar campos
    configurarEventos();        // Conectar botones
}
```

**Cargar datos actuales:**

```java
private void cargarDatosVehiculo() {
    // Poner los valores actuales en cada campo
    txtPlaca.setText(vehiculoOriginal.getPlaca());
    txtMarca.setText(vehiculoOriginal.getMarca());
    txtModelo.setText(vehiculoOriginal.getModelo());
    txtAnio.setText(String.valueOf(vehiculoOriginal.getAnio()));
    // ... más campos
    
    // Seleccionar el estado actual en el dropdown
    choiceEstado.select(vehiculoOriginal.getEstado());
}
```

**Flujo de actualización:**

```
Usuario modifica campos y hace click en GUARDAR CAMBIOS
    ↓
guardarCambios()
    ↓
validarCampos()
    ↓
¿Campos válidos?
    NO → Mostrar error
    SÍ → Continuar
    ↓
Crear nuevo objeto Vehiculo con datos modificados
vehiculoActualizado.setId(vehiculoOriginal.getId())  ← Importante!
vehiculoActualizado.setPlaca(txtPlaca.getText())
... (todos los campos)
    ↓
gestorDAO.actualizar(vehiculoActualizado)
    ↓
UPDATE VEHICULO SET ... WHERE id = ?
    ↓
¿Actualizó correctamente?
    SÍ → Mostrar mensaje de éxito
          Recargar tabla en ventana principal
          Cerrar ventana de edición
    NO → Mostrar mensaje de error
```

**Importante:** Siempre mantener el ID original

```java
// MAL: Crear vehículo sin ID
Vehiculo v = new Vehiculo();
v.setPlaca(...);
gestorDAO.actualizar(v);  // ¿Qué vehículo actualizar?

// BIEN: Mantener el ID original
Vehiculo v = new Vehiculo();
v.setId(vehiculoOriginal.getId());  // ← Crucial
v.setPlaca(...);
gestorDAO.actualizar(v);  // Actualiza el vehículo correcto
```

---

## 4. PAQUETE UTILIDADES {#paquete-utilidades}

### 4.1 ExportacionPDF.java

**Propósito:** Genera reportes en formato HTML (que se pueden convertir a PDF).

**Método principal:**

```java
public static boolean exportarInventario(List<Vehiculo> vehiculos, String nombreArchivo) {
    try {
        // Crear StringBuilder para construir el HTML
        StringBuilder html = new StringBuilder();
        
        // Agregar encabezado HTML
        html.append("<!DOCTYPE html>\n");
        html.append("<html>\n");
        html.append("<head>\n");
        html.append("<meta charset='UTF-8'>\n");
        html.append("<title>Inventario AUTOEXPRESS</title>\n");
        html.append("<style>\n");
        html.append("body { font-family: Arial; }\n");
        html.append("table { width: 100%; border-collapse: collapse; }\n");
        html.append("th, td { border: 1px solid black; padding: 8px; }\n");
        html.append("</style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        
        // Título
        html.append("<h1>Inventario de Vehículos</h1>\n");
        html.append("<p>Fecha: ").append(java.time.LocalDateTime.now()).append("</p>\n");
        
        // Tabla
        html.append("<table>\n");
        html.append("<tr>");
        html.append("<th>ID</th>");
        html.append("<th>Placa</th>");
        html.append("<th>Marca</th>");
        html.append("<th>Modelo</th>");
        // ... más columnas
        html.append("</tr>\n");
        
        // Filas con datos
        for (Vehiculo v : vehiculos) {
            html.append("<tr>");
            html.append("<td>").append(v.getId()).append("</td>");
            html.append("<td>").append(v.getPlaca()).append("</td>");
            html.append("<td>").append(v.getMarca()).append("</td>");
            // ... más celdas
            html.append("</tr>\n");
        }
        
        html.append("</table>\n");
        html.append("</body>\n");
        html.append("</html>");
        
        // Escribir archivo
        try (FileWriter writer = new FileWriter(nombreArchivo)) {
            writer.write(html.toString());
        }
        
        return true;
        
    } catch (IOException e) {
        e.printStackTrace();
        return false;
    }
}
```

**StringBuilder:** Clase eficiente para construir strings

```java
// MAL: Concatenar muchos strings
String html = "";
html += "<!DOCTYPE html>";
html += "<html>";
html += "<head>";
// ... miles de concatenaciones (muy lento)

// BIEN: Usar StringBuilder
StringBuilder html = new StringBuilder();
html.append("<!DOCTYPE html>");
html.append("<html>");
html.append("<head>");
// ... mucho más rápido
```

---

### 4.2 Validaciones.java

**Propósito:** Funciones para validar datos.

```java
public class Validaciones {
    
    // Validar que una placa tenga formato correcto
    public static boolean validarPlaca(String placa) {
        // Expresión regular para placa colombiana
        // Formato: ABC123 (3 letras + 3 números)
        String regex = "^[A-Z]{3}[0-9]{3}$";
        return placa.matches(regex);
    }
    
    // Validar que un año sea razonable
    public static boolean validarAnio(int anio) {
        int anioActual = java.time.Year.now().getValue();
        // El año debe estar entre 1900 y el año actual + 1
        return anio >= 1900 && anio <= (anioActual + 1);
    }
    
    // Validar que un precio sea válido
    public static boolean validarPrecio(double precio) {
        // El precio debe ser positivo
        return precio > 0;
    }
    
    // Validar que un kilometraje sea válido
    public static boolean validarKilometraje(int km) {
        // El kilometraje debe ser positivo y menor a 1,000,000
        return km >= 0 && km < 1000000;
    }
}
```

**Expresiones regulares (Regex):**

```
^[A-Z]{3}[0-9]{3}$

^ = inicio del string
[A-Z] = una letra mayúscula
{3} = exactamente 3 veces
[0-9] = un dígito
{3} = exactamente 3 veces
$ = fin del string

Ejemplos válidos: ABC123, XYZ789
Ejemplos inválidos: ab123, ABC12, ABC1234
```

---

## 5. BASE DE DATOS {#base-de-datos}

### Estructura de la tabla VEHICULO

```sql
CREATE TABLE VEHICULO (
    -- Identificador único (se genera automáticamente)
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    
    -- Datos básicos del vehículo
    placa TEXT UNIQUE NOT NULL,      -- Placa única (ej: ABC123)
    marca TEXT NOT NULL,              -- Marca (ej: Toyota)
    modelo TEXT NOT NULL,             -- Modelo (ej: Corolla)
    anio INTEGER NOT NULL,            -- Año de fabricación
    color TEXT,                       -- Color (opcional)
    
    -- Precios
    precioCompra REAL NOT NULL,       -- Precio al que se compró
    precioVenta REAL NOT NULL,        -- Precio al que se venderá
    
    -- Características
    kilometraje INTEGER NOT NULL,     -- Kilómetros recorridos
    estado TEXT NOT NULL DEFAULT 'Disponible',  -- Estado actual
    tipoVehiculo TEXT,                -- Tipo: Sedán, SUV, etc.
    combustible TEXT,                 -- Gasolina, Diésel, Eléctrico
    transmision TEXT,                 -- Manual o Automática
    
    -- Información adicional
    descripcion TEXT,                 -- Descripción del vehículo
    notas TEXT,                       -- Notas internas
    
    -- Fechas
    fechaIngreso TEXT DEFAULT CURRENT_TIMESTAMP,  -- Cuándo se agregó
    fechaVenta TEXT,                  -- Cuándo se vendió (null si no)
    
    -- Flags (banderas booleanas, 0=false, 1=true)
    destacado INTEGER DEFAULT 0,      -- ¿Es destacado?
    promocion INTEGER DEFAULT 0,      -- ¿Está en promoción?
    
    -- Imágenes
    listaImagenes TEXT                -- Rutas de imágenes separadas por coma
);
```

**Tipos de datos en SQLite:**

- **INTEGER**: Números enteros (-2^63 a 2^63-1)
- **REAL**: Números decimales (punto flotante)
- **TEXT**: Cadenas de texto
- **BLOB**: Datos binarios (imágenes, archivos)

**Restricciones:**

- **PRIMARY KEY**: Identifica únicamente cada fila
- **AUTOINCREMENT**: Genera el valor automáticamente (1, 2, 3...)
- **UNIQUE**: No permite valores duplicados
- **NOT NULL**: El campo es obligatorio
- **DEFAULT**: Valor por defecto si no se especifica

**Consultas comunes:**

```sql
-- Obtener todos los vehículos
SELECT * FROM VEHICULO;

-- Obtener solo disponibles
SELECT * FROM VEHICULO WHERE estado = 'Disponible';

-- Buscar por marca
SELECT * FROM VEHICULO WHERE marca LIKE '%Toyota%';

-- Ordenar por precio
SELECT * FROM VEHICULO ORDER BY precioVenta DESC;

-- Contar vehículos
SELECT COUNT(*) FROM VEHICULO;

-- Vehículos más caros
SELECT * FROM VEHICULO ORDER BY precioVenta DESC LIMIT 10;

-- Promedio de precios
SELECT AVG(precioVenta) FROM VEHICULO;

-- Vehículos por estado
SELECT estado, COUNT(*) FROM VEHICULO GROUP BY estado;
```

---

## 6. FLUJOS DE TRABAJO COMPLETOS {#flujos-de-trabajo}

### 6.1 Agregar un Vehículo

```
USUARIO                    SISTEMA
   |                          |
   |--[1. Click AGREGAR]----->|
   |                          |
   |                      [2. new Agregar()]
   |                          |
   |<--[3. Mostrar ventana]---|
   |                          |
   |--[4. Llenar campos]----->|
   |                          |
   |--[5. Click GUARDAR]----->|
   |                          |
   |                      [6. validarCampos()]
   |                          |
   |                      [7. crear Vehiculo]
   |                          |
   |                      [8. gestorDAO.insertar()]
   |                          |
   |                      [9. INSERT INTO ...]
   |                          |
   |                      [10. vehiculos.db actualizado]
   |                          |
   |<--[11. Mensaje éxito]----|
   |                          |
   |                      [12. recargarTabla()]
   |                          |
   |<--[13. Tabla actualizada]|
   |                          |
```

### 6.2 Buscar Vehículos

```
USUARIO                    SISTEMA
   |                          |
   |--[1. Escribir "Toyota"]->|
   |                          |
   |--[2. Presionar Enter]--->|
   |                          |
   |                      [3. buscarVehiculos()]
   |                          |
   |                      [4. texto = buscador.getText()]
   |                          |
   |                      [5. gestorDAO.buscar(texto)]
   |                          |
   |                      [6. SELECT ... WHERE marca LIKE '%Toyota%']
   |                          |
   |                      [7. ResultSet con resultados]
   |                          |
   |                      [8. Crear lista de Vehiculo]
   |                          |
   |                      [9. vehiculosActuales = resultados]
   |                          |
   |                      [10. mostrarVehiculos()]
   |                          |
   |                      [11. limpiarTabla()]
   |                          |
   |                      [12. for cada vehiculo:]
   |                      [13.   agregarFilaTabla()]
   |                          |
   |<--[14. Tabla con resultados]|
   |                          |
```

### 6.3 Editar Vehículo

```
USUARIO                    SISTEMA
   |                          |
   |--[1. Seleccionar fila]-->|
   |                          |
   |--[2. Click EDITAR]------>|
   |                          |
   |                      [3. obtenerVehiculoSeleccionado()]
   |                          |
   |                      [4. vehiculo = gestorDAO.buscarPorId()]
   |                          |
   |                      [5. new Editar(this, vehiculo)]
   |                          |
   |                      [6. cargarDatosVehiculo()]
   |                          |
   |<--[7. Ventana con datos]-|
   |                          |
   |--[8. Modificar campos]-->|
   |                          |
   |--[9. Click GUARDAR]----->|
   |                          |
   |                      [10. validarCampos()]
   |                          |
   |                      [11. crear Vehiculo actualizado]
   |                          |
   |                      [12. gestorDAO.actualizar()]
   |                          |
   |                      [13. UPDATE ... WHERE id = ?]
   |                          |
   |                      [14. vehiculos.db actualizado]
   |                          |
   |<--[15. Mensaje éxito]----|
   |                          |
   |                      [16. ventanaPrincipal.recargarTabla()]
   |                          |
   |<--[17. Tabla actualizada]|
   |                          |
   |<--[18. Cerrar ventana]---|
   |                          |
```

---

## 7. CONCEPTOS CLAVE DE PROGRAMACIÓN

### 7.1 Programación Orientada a Objetos (POO)

**Clase:** Molde para crear objetos

```java
// Clase = molde
public class Vehiculo {
    private String marca;
    private String modelo;
}

// Objetos = instancias del molde
Vehiculo v1 = new Vehiculo();
v1.setMarca("Toyota");

Vehiculo v2 = new Vehiculo();
v2.setMarca("Honda");
```

**Encapsulación:** Ocultar datos internos

```java
// Atributos privados
private String placa;

// Acceso controlado mediante métodos públicos
public String getPlaca() {
    return placa;
}

public void setPlaca(String placa) {
    // Podemos validar antes de asignar
    if (validarPlaca(placa)) {
        this.placa = placa;
    }
}
```

**Herencia:** Reutilizar código

```java
// Clase padre
public class Ventana extends JFrame {
    // Código común a todas las ventanas
}

// Clase hija
public class Principal extends Ventana {
    // Hereda todo de Ventana + agrega funcionalidad específica
}
```

### 7.2 Patrones de Diseño

**Singleton:** Una sola instancia

```java
public class Conexion {
    private static Conexion instancia;  // Static = compartida
    
    private Conexion() {
        // Constructor privado
    }
    
    public static Conexion getInstance() {
        if (instancia == null) {
            instancia = new Conexion();
        }
        return instancia;  // Siempre la misma
    }
}
```

**DAO (Data Access Object):** Separar lógica de datos

```java
// Ventana (VISTA)
List<Vehiculo> vehiculos = gestorDAO.obtenerTodos();

// DAO (MODELO)
public List<Vehiculo> obtenerTodos() {
    // SELECT * FROM ...
    // La ventana no sabe SQL, solo pide datos
}
```

**MVC (Modelo-Vista-Controlador):**

```
Vista (Principal.java)
    ↓ pide datos
Controlador (Controlador_Vehiculo.java)
    ↓ consulta
Modelo (Gestor_vehiculoDAO.java)
    ↓ ejecuta SQL
Base de Datos (vehiculos.db)
```

### 7.3 Manejo de Excepciones

```java
try {
    // Código que puede fallar
    int resultado = Integer.parseInt(texto);
    
} catch (NumberFormatException e) {
    // Si falla, ejecutar esto
    System.out.println("Error: " + e.getMessage());
    
} finally {
    // Siempre se ejecuta (haya error o no)
    cerrarRecursos();
}
```

### 7.4 Expresiones Lambda

```java
// Forma tradicional
button.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        hacerAlgo();
    }
});

// Forma moderna (lambda)
button.addActionListener(e -> hacerAlgo());

// Lambda con parámetros
list.sort((v1, v2) -> v1.getPrecio().compareTo(v2.getPrecio()));
```

---

## 8. GLOSARIO DE TÉRMINOS

**API (Application Programming Interface):** Conjunto de funciones que puedes usar

**CRUD:** Create, Read, Update, Delete (operaciones básicas)

**DAO:** Data Access Object (objeto que accede a datos)

**Driver:** Software que permite comunicarse con una base de datos

**Encapsulación:** Ocultar los detalles internos de una clase

**GUI (Graphical User Interface):** Interfaz gráfica de usuario

**IDE:** Entorno de desarrollo integrado (ej: NetBeans)

**JDBC:** Java Database Connectivity (conexión a bases de datos en Java)

**JFrame:** Ventana en Java Swing

**Lambda:** Expresión corta para definir funciones

**MVC:** Modelo-Vista-Controlador (patrón de diseño)

**OOP (POO):** Programación Orientada a Objetos

**POJO:** Plain Old Java Object (objeto simple de Java)

**PreparedStatement:** Sentencia SQL preparada (previene inyección SQL)

**ResultSet:** Conjunto de resultados de una consulta SQL

**Singleton:** Patrón que garantiza una sola instancia

**SQL:** Structured Query Language (lenguaje para bases de datos)

**SQLite:** Base de datos relacional ligera

**Swing:** Biblioteca de Java para crear interfaces gráficas

**Try-Catch:** Manejo de excepciones (errores)

---

## 9. MEJORES PRÁCTICAS

### 9.1 Código Limpio

✅ **BIEN:**
```java
// Nombres descriptivos
private Gestor_vehiculoDAO gestorDAO;
private void cargarVehiculos() { ... }
```

❌ **MAL:**
```java
// Nombres poco claros
private Gestor_vehiculoDAO g;
private void cv() { ... }
```

### 9.2 Comentarios

✅ **BIEN:**
```java
// Calcula la ganancia potencial restando precios
public double calcularGanancia() {
    return precioVenta - precioCompra;
}
```

❌ **MAL:**
```java
// Método que hace cosas
public double calcularGanancia() {
    return precioVenta - precioCompra;
}
```

### 9.3 Manejo de Errores

✅ **BIEN:**
```java
try {
    int id = gestorDAO.insertar(vehiculo);
    if (id > 0) {
        mostrarMensajeExito();
    } else {
        mostrarMensajeError("No se pudo guardar");
    }
} catch (SQLException e) {
    mostrarMensajeError("Error de base de datos: " + e.getMessage());
    logger.error("Error al insertar", e);
}
```

❌ **MAL:**
```java
try {
    gestorDAO.insertar(vehiculo);
    // Asume que siempre funciona
} catch (Exception e) {
    // Ignora el error
}
```

### 9.4 Validaciones

✅ **BIEN:**
```java
if (texto == null || texto.trim().isEmpty()) {
    mostrarError("El campo no puede estar vacío");
    return false;
}
```

❌ **MAL:**
```java
if (texto.isEmpty()) {  // Puede dar NullPointerException
    ...
}
```

---

**FIN DE LA DOCUMENTACIÓN**

*Para más información, consulta los archivos individuales del proyecto.*
*Fecha: 19 de octubre de 2025*
