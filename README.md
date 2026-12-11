# StockFlow 4.0 | Final Edition

**Sistema de gestión de almacén — Proyecto final ITLA**

![Java](https://img.shields.io/badge/Java-17-orange) ![MySQL](https://img.shields.io/badge/MySQL-Remoto-blue) ![FlatLaf](https://img.shields.io/badge/FlatLaf-3.5.4-blueviolet) ![Version](https://img.shields.io/badge/Versión-4.0-success)

## Descripción

StockFlow es una aplicación de escritorio desarrollada en Java para gestionar usuarios y productos de un almacén. Integra una interfaz gráfica moderna, persistencia en MySQL remoto y herramientas de consulta y análisis de inventario.

**Estudiante:** Samuel Mena  
**Matrícula:** 2022-0130  
**Institución:** Instituto Tecnológico de Las Américas (ITLA)

## Funcionalidades

- Registro, autenticación y cierre de sesión.
- Gestión de usuarios y productos: creación, consulta, actualización y eliminación (CRUD).
- Panel de control con cantidad de usuarios, productos, unidades y valor del inventario en RD$.
- Gráficos de categorías y disponibilidad de productos.
- Búsqueda instantánea y filtros por categoría.
- Indicadores de stock: disponible (6 o más), bajo (1–5) y agotado (0).
- Exportación de las filas visibles del inventario a CSV, con codificación UTF-8 y separador punto y coma.
- Temas claro y oscuro, notificaciones y validación de formularios.

## Tecnologías

| Tecnología | Uso |
| --- | --- |
| Java 17 | Lenguaje de programación |
| Swing | Interfaz gráfica |
| FlatLaf 3.5.4 | Apariencia visual |
| MySQL Connector/J 9.2.0 | Conexión JDBC |
| MySQL remoto | Persistencia de datos |
| Apache Maven | Compilación y dependencias |

## Instalación y ejecución

### Requisitos

- JDK 17 o superior.
- Apache Maven instalado y disponible en PATH.
- Conexión a Internet y credenciales autorizadas por el profesor.

Comprueba la instalación:

```bash
java -version
mvn -version
```

### Configuración

1. Descarga o clona este repositorio.
2. Abre la carpeta que contiene `pom.xml`.
3. Copia `db.properties.example` como `db.properties`.
4. Configura el usuario y la contraseña vigentes proporcionados por el profesor. Conserva la configuración TLS y el certificado de confianza suministrados.
5. Guarda el archivo localmente. **Nunca publiques `db.properties`.**
6. Ejecuta `iniciar.bat` en Windows o, desde la carpeta del proyecto:

```bash
mvn compile exec:java
```

Registra un usuario de la aplicación e inicia sesión. Las credenciales de MySQL son distintas de las credenciales de acceso a StockFlow.

## Base de datos

La versión corregida utiliza las tablas existentes `usuarios` y `productos` del servidor académico. Al iniciar, comprueba que las columnas necesarias estén disponibles; no ejecuta instrucciones `CREATE TABLE` ni modifica la estructura del servidor.

La cuenta de conexión necesita permisos `SELECT`, `INSERT`, `UPDATE` y `DELETE`. La conexión emplea TLS con verificación de identidad mediante el certificado de confianza incluido. Al tratarse de una base compartida, utiliza datos ficticios y modifica o elimina únicamente tus propios registros de prueba.

## Arquitectura y programación orientada a objetos

| Pilar | Implementación |
| --- | --- |
| Abstracción | Interfaz genérica `Crud<T>` |
| Encapsulamiento | Modelos `User` y `Product` definidos como records |
| Herencia | `UserDao` y `ProductDao` extienden `BaseDao` |
| Polimorfismo | Implementaciones del contrato `Crud<T>` en ambos DAO |

### Patrones de diseño

- **Singleton:** `Database` centraliza la configuración en una única instancia; cada operación obtiene su conexión cuando la necesita.
- **DAO:** `UserDao` y `ProductDao` separan las consultas SQL de la interfaz gráfica.
- **MVC simplificado:** los modelos y DAO gestionan los datos, Swing presenta las vistas y `App` coordina los eventos.

## Seguridad

Las contraseñas de los usuarios registrados por StockFlow se protegen mediante PBKDF2-HMAC-SHA256 con sal aleatoria. Las operaciones de escritura y autenticación utilizan consultas parametrizadas. El archivo `.gitignore` excluye la configuración privada y los archivos compilados.

El acceso a los módulos CRUD corresponde al alcance académico del proyecto; no constituye un sistema de autorización por roles para producción.

## Estructura del proyecto

```text
StockFlow/
├── src/main/java/stockflow/
│   ├── App.java
│   ├── Store.java
│   └── SelfTest.java
├── pom.xml
├── iniciar.bat
├── db.properties.example
├── ca.pem
├── truststore.p12
├── .gitignore
├── AUDITORIA.md
└── README.md
```

## Pruebas

Para ejecutar las comprobaciones locales incluidas en `SelfTest`:

```bash
mvn compile exec:java -Dexec.mainClass=stockflow.SelfTest
```

Las pruebas de integración requieren acceso autorizado al servidor remoto. Se recomienda comprobar el registro, login, CRUD, persistencia, filtros, exportación CSV y cambio de tema antes de la evaluación.

## Autor

**Samuel Mena — 2022-0130**  
Proyecto académico individual del ITLA.
