# Sistema de Gestión de Biblioteca (Examen Transversal)

Aplicación de escritorio desarrollada en **Java 21** y **JavaFX** bajo arquitectura en capas para la gestión del catálogo de material bibliográfico (Libros y Revistas), con persistencia en base de datos relacional mediante **JDBC**.

## Integrantes
* **Hien Marcarian** (`@Hienmarcarian`)
* **Valentina Valenzuela** (`@Vavalenzuelav-blip`)

## Tecnologías y Arquitectura
* **Lenguaje:** Java 21 (Maven)
* **Interfaz Gráfica:** JavaFX (`FXML` + `MainController`)
* **Persistencia:** JDBC (`ConexionBD`) + Script SQL y MER normalizado en `/script`
* **Patrones aplicados:**
  * **POO:** Herencia y polimorfismo (`MaterialBibliografico` como clase abstracta, subclases `Libro` y `Revista`), e interfaz `Mostrable`.
  * **Arquitectura en capas:** Separación entre Vista (`FXML`), Controlador (`MainController`), Repositorio (`BibliotecaRepository`) y Acceso a Datos (`BibliotecaDAO` / `BibliotecaDAOImpl`).

## Funcionalidades Principales
* **Registro (Create):** Alta de libros y revistas con validación de campos obligatorios y diferenciación de atributos por tipo de material.
* **Consulta y Búsqueda (Read):** Listado dinámico en `TableView` y filtrado en tiempo real por código o título.
* **Actualización (Update):** Edición de registros seleccionados directamente desde la tabla.
* **Eliminación (Delete):** Borrado de registros con confirmación previa.

## Estructura del Proyecto
```text
Examen.Transversal/
├── script/
│   ├── crear_biblioteca.sql     # Script DDL/DML de la base de datos
│   └── MER_Biblioteca.png       # Modelo Entidad-Relación normalizado
├── src/main/java/cl/duoc/biblioteca/
│   ├── conexion/                # Configuración de conexión JDBC
│   ├── controller/              # Controlador de eventos JavaFX
│   ├── dao/                     # Interfaz e implementación SQL (CRUD)
│   ├── model/                   # Clases de dominio (POO)
│   └── repository/              # Capa intermedia de negocio
├── src/main/resources/          # Vistas FXML
└── pom.xml                      # Dependencias Maven y JavaFX
