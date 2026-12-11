# Auditoría de entrega — StockFlow 4.0

| Requisito | Implementación | Prueba final en Windows |
|---|---|---|
| Login, contraseña oculta, error por campos vacíos | App.login | Vacío, incorrecto, correcto |
| Registro obligatorio y confirmación | App.userEditor | Omitir cada campo, claves distintas |
| Gestión de usuarios | UserDao, listing, userEditor, removeUser | Crear, editar, eliminar usuario ficticio |
| Gestión de productos | ProductDao, listing, productEditor | Crear, abrir con clic, editar, eliminar |
| Refresco automático | callbacks refresh | Ver cambios sin reiniciar |
| Volver y cerrar sesión | navigation, login | Probar ambos |
| POO | Crud, BaseDao, records, DAO concretos | Explicar abstracción, herencia, encapsulamiento y polimorfismo |
| Patrones | DAO, Singleton, MVC simplificado | Mostrar comentarios y responsabilidades |
| MySQL remoto | Database, TLS | Reiniciar y verificar persistencia |
| Extras | gráficos, temas, CSV, filtros | Probar datos, exportación y temas |

Pruebas locales realizadas: compilación javac --release 17, SelfTest (contraseñas, CSV y formato). No se ejecutó Maven ni se accedió a la base remota en esta revisión. La interfaz final requiere prueba visual. La versión 3 fue probada por el estudiante; no equivale a certificar la versión 4.

Entrega: repositorio accesible y video de cuatro minutos con rostro visible. No publicar secretos. El profesor advierte penalizaciones por falta de conexión remota, video o enlaces y por cambios posteriores al plazo. No se garantiza puntuación. Revisar la política de autoría individual y comprender el código antes de presentarlo.


Actualización: utiliza las tablas existentes del profesor; no ejecuta CREATE TABLE. La cuenta estudiantes requiere permisos SELECT, INSERT, UPDATE y DELETE. Los registros son compartidos: modifica únicamente tus propios datos de prueba. El esquema se valida al iniciar.
