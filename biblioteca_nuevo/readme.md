# 📚 Sistema de Gestión de Libros (CRUD) - JavaFX + SQLite

Este es un proyecto escolar modular desarrollado para la **UTNG** que implementa un sistema CRUD (Crear, Leer, Actualizar, Eliminar) para la gestión de una biblioteca local. La aplicación destaca por separar completamente la interfaz gráfica de la lógica del negocio mediante un diseño de software limpio y profesional.

---

## 🏗️ Arquitectura y Patrones de Diseño

El proyecto está construido bajo una **Arquitectura en Capas** estricta utilizando dos patrones fundamentales de la ingeniería de software:

1. **MVC (Modelo-Vista-Controlador):** 
   * **Modelo (`model`):** Contiene la clase `Libro` con propiedades reactivas de JavaFX (`StringProperty`, `IntegerProperty`) que permiten el *Data Binding* automático con la interfaz.
   * **Vista (`view`):** El diseño visual estructurado en un archivo declarativo `libro_view.fxml` manejado desde Scene Builder.
   * **Controlador (`controller`):** El cerebro lógico (`LibroController`) que escucha los eventos visuales y comunica los datos del formulario.

2. **Patrón DAO (Data Access Object):**
   * Separa por completo la lógica de la aplicación del motor de persistencia. Mediante la interfaz `LibroDAO`, el controlador desconoce cómo se guardan los datos, permitiendo intercambiar el motor de base de datos en el futuro sin romper el sistema.

---

## 🛠️ Tecnologías y Herramientas Utilizadas

* **Java 17+** (Con soporte nativo para el Sistema de Módulos del Proyecto Jigsaw).
* **JavaFX 17+** (Motor gráfico para interfaces de escritorio enriquecidas).
* **Microsoft SQL Server** (Motor de base de datos relacional servidor, accedido vía el driver `mssql-jdbc`; requiere una instancia local o remota en ejecución — ver sección de Migración más abajo).
* **Maven** (Gestor de dependencias y ciclo de vida del proyecto).

---

## 📂 Estructura del Proyecto

```text
src/
├── main/
│   ├── java/
│   │   ├── edu.utng.app/          # Punto de entrada oficial (Clase Main)
│   │   ├── edu.utng.controller/   # Controlador que gestiona los eventos de la UI
│   │   ├── edu.utng.dao/          # Conexión e interfaces del patrón DAO
│   │   ├── edu.utng.dao.impl/     # Implementación física de las sentencias SQL (JDBC)
│   │   ├── edu.utng.model/        # Modelos de datos y propiedades de JavaFX
│   │   └── module-info.java       # Configuración y seguridad del módulo Java
│   └── resources/
│       └── edu.utng.view/         # Archivos de diseño visual (.fxml)
└── pom.xml                        # Configuración de dependencias de Maven
```

---

## 🚀 Requisitos e Instalación

### 1. Clonar o descargar el proyecto
Asegúrate de que la estructura de carpetas en tu IDE (IntelliJ, NetBeans o VS Code) respete la separación estricta entre código Java y Recursos de Maven (`src/main/resources`).

### 2. Recargar dependencias
Al abrir el proyecto, el gestor descargará automáticamente el driver `mssql-jdbc`. Asegúrate de hacer un **Reload/Refresh Maven** para sincronizar las librerías.

### 3. Compilar y Ejecutar
Para evitar errores de caché con el cargador FXML, se recomienda limpiar el entorno antes de arrancar:
1. Ejecuta el comando o ciclo de vida: `mvn clean compile`
2. Ve a la clase `edu.utng.app.Main` y presiona **Run**.

> **Nota:** Al arrancar por primera vez, el sistema invocará automáticamente a `Conexion.inicializarBaseDatos()`, creando (si aún no existen) las tablas `libros` y `usuarios` en la base de datos `biblioteca` de tu instancia de SQL Server. A diferencia de SQLite, esto requiere que el servidor ya esté corriendo y accesible con las credenciales configuradas en `Conexion.java` — ver la sección de Migración.

---

## 🔄 Migración de motor de base de datos (de SQLite a SQL Server)

Este proyecto fue migrado de SQLite (archivo embebido local) a Microsoft SQL Server (servidor de bases de datos relacional), manteniendo intacta la arquitectura limpia: las capas de **Vista (FXML)** y **Controlador/Modelo** no se modificaron. Todo el impacto del cambio quedó confinado a la clase `Conexion.java` y a la configuración de dependencias, gracias al patrón DAO.

### Cambios realizados

| Archivo | Cambio principal |
|---|---|
| `pom.xml` | Se sustituyó la dependencia `org.xerial:sqlite-jdbc` por `com.microsoft.sqlserver:mssql-jdbc:12.6.3.jre11` |
| `module-info.java` | Se agregó `requires com.microsoft.sqlserver.jdbc;` para exponer el driver como módulo automático |
| `Conexion.java` | Nueva URL JDBC de SQL Server, carga del driver `SQLServerDriver` y DDL en T-SQL (`IDENTITY` en vez de `AUTOINCREMENT`) |

`LibroDAOImpl.java` y `UsuarioDAOImpl.java` **no requirieron ningún cambio**: ya usaban `PreparedStatement` con marcadores `?`, sintaxis SQL estándar compatible con SQL Server.

### Cadena de conexión utilizada

```
jdbc:sqlserver://localhost:1433;databaseName=biblioteca;user=sa;password=Proyecto123!;encrypt=true;trustServerCertificate=true;
```

> Ajusta host, puerto, base de datos y credenciales a tu propio entorno antes de ejecutar el proyecto.

---

## 📝 Cuestionario resuelto

### 1. ¿Cuáles son las diferencias críticas en la sintaxis de creación de tablas (DDL) entre SQLite y SQL Server, específicamente para campos de clave primaria numérica autoincremental?

SQLite resuelve el autoincremento con la palabra clave `AUTOINCREMENT` junto a `INTEGER PRIMARY KEY`, dentro de la misma sentencia `CREATE TABLE`. SQL Server no reconoce esa palabra: usa la propiedad de columna `IDENTITY(semilla, incremento)`, por ejemplo `IDENTITY(1,1)`, que indica que el primer valor generado será 1 y que cada fila nueva incrementa en 1.

Otras diferencias relevantes encontradas durante la migración:

- SQLite acepta `CREATE TABLE IF NOT EXISTS`; T-SQL no tiene esa cláusula para tablas y hay que envolver la sentencia en un `IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = '...') CREATE TABLE ...`.
- SQLite es de tipado dinámico: una columna `TEXT` acepta cadenas de cualquier longitud sin declarar tamaño. SQL Server exige tipos con longitud explícita, por lo que `TEXT` se tradujo a `NVARCHAR(255)` (o `NVARCHAR(150)` para `correo`).
- El tipo `INTEGER` de SQLite se mapeó a `INT`, el tipo nativo equivalente en T-SQL.

```sql
-- SQLite
CREATE TABLE IF NOT EXISTS libros (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  titulo TEXT NOT NULL, autor TEXT NOT NULL, anio INTEGER NOT NULL
);

-- SQL Server (T-SQL)
IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'libros')
CREATE TABLE libros (
  id INT IDENTITY(1,1) PRIMARY KEY,
  titulo NVARCHAR(255) NOT NULL, autor NVARCHAR(255) NOT NULL, anio INT NOT NULL
);
```

### 2. Explique qué parámetros adicionales requiere la URL de conexión de JDBC para SQL Server (como puerto predeterminado, seguridad/encriptación y credenciales) que no eran necesarios en la base de datos embebida de SQLite.

La cadena de conexión de SQLite (`jdbc:sqlite:biblioteca.db`) sólo necesitaba la ruta del archivo local. La de SQL Server es una URL de red y necesita, como mínimo:

- **Host y puerto:** dirección del servidor (`localhost` o una IP) y el puerto en el que escucha el motor, por defecto `1433`.
- **databaseName:** el nombre de la base de datos dentro de esa instancia de servidor (SQLite no lo necesita porque el propio archivo es la base de datos).
- **user y password:** credenciales de un login de SQL Server o de Windows, ya que el servidor sí valida permisos de acceso; el archivo de SQLite no tenía ningún control de autenticación.
- **encrypt y trustServerCertificate:** parámetros de seguridad/cifrado del canal. Desde versiones recientes del driver, `encrypt=true` es el valor por defecto y obliga a cifrar la conexión; `trustServerCertificate=true` se agrega en entornos de desarrollo para aceptar un certificado autofirmado sin validarlo contra una autoridad certificadora.

```
jdbc:sqlserver://localhost:1433;databaseName=biblioteca;user=sa;password=Proyecto123!;encrypt=true;trustServerCertificate=true;
```

### 3. ¿Por qué el uso del Patrón de Diseño DAO mitiga el impacto en el código del sistema al realizar un cambio drástico del motor de bases de datos, y qué clases de la arquitectura limpia permanecieron completamente intactas?

El patrón DAO (Data Access Object) encapsula toda la lógica de acceso a datos —construcción de sentencias SQL, apertura de conexión, mapeo de resultados— detrás de una interfaz (`LibroDAO`, `UsuarioDAO`) que el resto de la aplicación consume sin conocer el motor concreto que hay detrás. Como el resto del sistema depende de la interfaz y no de la implementación, cambiar el motor de base de datos se reduce a modificar la clase de conexión y, en el peor caso, la implementación del DAO; nada más se entera del cambio.

En este proyecto, gracias a esa separación, permanecieron completamente intactas:

- Las **vistas FXML** (`libro_view.fxml`, `usuario_view.fxml`): no tienen ninguna referencia a SQL ni a JDBC.
- Los **controladores** (`LibroController`, `UsuarioController`): sólo invocan los métodos de la interfaz DAO (`insertar`, `listar`, `actualizar`, `eliminar`).
- Los **modelos** (`Libro`, `Usuario`): son simples clases de datos (POJOs), ajenas por completo a la base de datos.
- Las **interfaces DAO** (`LibroDAO`, `UsuarioDAO`) y, en la práctica, también sus **implementaciones** (`LibroDAOImpl`, `UsuarioDAOImpl`), porque ya usaban `PreparedStatement` con SQL parametrizado estándar (`INSERT`/`UPDATE`/`DELETE`/`SELECT` con `?`), sintaxis que SQL Server soporta igual que SQLite.

En síntesis: todo el impacto de la migración quedó confinado a la clase `Conexion` (URL, driver y DDL de creación de tablas), que es exactamente la pieza que el patrón DAO está diseñado para aislar.

### 4. Describa detalladamente cómo utilizó la función Quick Fix o las acciones de origen (Source Actions) de Visual Studio Code para acelerar la escritura de código o solucionar problemas de dependencias durante la migración.

Durante la migración usé varias veces el foco de Quick Fix (el ícono de bombilla que aparece junto a las líneas subrayadas en rojo/amarillo) y el menú de Source Actions (clic derecho → *Source Action...*, o `Ctrl+.`) para acelerar los cambios y detectar problemas de dependencias:

- Después de editar el `pom.xml` y reemplazar `org.xerial:sqlite-jdbc` por `com.microsoft.sqlserver:mssql-jdbc`, forcé la reindexación del proyecto con **"Java: Clean Java Language Server Workspace"** desde la paleta de comandos (`Ctrl+Shift+P`), ya que el editor seguía marcando el jar antiguo como referencia rota hasta que Maven volvió a descargar el nuevo driver.
- En `Conexion.java`, al cambiar la línea de `Class.forName("org.sqlite.JDBC")` por el nombre de la clase del driver de SQL Server, escribí primero el nombre del paquete y usé `Ctrl+Espacio` (autocompletado) para que VS Code me sugiriera la clase exacta `com.microsoft.sqlserver.jdbc.SQLServerDriver` tomándola directamente del jar ya indexado; así evité errores de tipeo en el nombre completamente calificado.
- Al guardar el archivo con el nuevo driver, el editor marcó en amarillo el bloque `try/catch` porque `Class.forName` lanza una excepción distinta (`ClassNotFoundException`) que no estaba siendo capturada en la versión original; usé el Quick Fix **"Surround with try/catch"** para que VS Code generara automáticamente el bloque, y luego lo adapté para relanzar una `SQLException`, como pide el resto del método `getConexion()`.
- Usé la Source Action **"Organize Imports"** en `Conexion.java` y en los dos archivos DAO para eliminar imports que ya no se usaban y ordenar los que sí, después de mover código entre bloques `try-with-resources`.
- Antes de tener el driver correctamente resuelto en el classpath, el panel de **"Problems"** (`Ctrl+Shift+M`) mostraba en rojo todas las líneas de `Conexion.java` que dependían de la clase del driver; lo usé como checklist para verificar que, tras el `mvn clean install`, todos esos errores desaparecieran antes de intentar ejecutar la aplicación.
- En `module-info.java`, al agregar la línea `requires com.microsoft.sqlserver.jdbc;`, el editor la marcó en rojo hasta que Maven terminó de descargar el jar del nuevo driver; una vez descargado, el error se resolvió solo sin necesidad de una acción adicional, lo que confirmó que el nombre del módulo automático era correcto.

### 5. ¿Qué consideraciones de red o servicios del sistema operativo deben verificarse y activarse previamente para que la aplicación JavaFX logre establecer comunicación con una instancia local o remota de SQL Server?

A diferencia de SQLite, que sólo necesita permisos de lectura/escritura sobre un archivo local, conectar una aplicación JavaFX con SQL Server implica que exista un servicio de base de datos activo y accesible por red. Antes de ejecutar la aplicación conviene verificar:

- Que el **servicio de SQL Server** esté iniciado (en Windows, el servicio *"SQL Server (NOMBRE_INSTANCIA)"* en `services.msc`; en Linux/Docker, que el contenedor o proceso `mssql` esté corriendo).
- Que el **protocolo TCP/IP** esté habilitado para la instancia en el *"SQL Server Configuration Manager"* (por defecto, las instancias "Express" suelen traerlo deshabilitado) y que escuche en el puerto configurado (`1433` por defecto).
- Que el **"SQL Server Browser"** esté activo si se usa una instancia con nombre (por ejemplo, `SQLEXPRESS`) y no el puerto fijo `1433`.
- Que el **Firewall** de Windows (o del sistema operativo) tenga una regla de entrada que permita tráfico en el puerto `1433/TCP`, especialmente si la aplicación y el servidor no están en la misma máquina.
- Que el **modo de autenticación** del servidor permita el tipo de login usado (autenticación de SQL Server y/o de Windows) y que el usuario configurado en la URL JDBC tenga permisos sobre la base de datos `biblioteca`.
- Que, si se usa un certificado autofirmado (como en desarrollo local con `trustServerCertificate=true`), el cliente tenga forma de establecer el canal cifrado sin rechazar la conexión por un certificado no confiable.