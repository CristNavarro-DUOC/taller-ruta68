# Taller Mecánico Ruta 68 (JavaFX + MySQL)

Aplicación de escritorio para gestionar las órdenes de servicio de un taller mecánico.
Evaluación Final Transversal — DSY1102 Programación Orientada a Objetos.

**Integrantes:** _Cristobal Navarro_ y _Matias Jimenez_ · **Docente:** sjaralibretti

## Tecnologías
Java 21 · JavaFX 21 (FXML + CSS) · MySQL 8.0.16+ (JDBC, `mysql-connector-j`) · Maven · Git/GitHub

## Cómo ejecutar
1. En MySQL Workbench abre `sql/taller_ruta68.sql` y ejecútalo completo. Crea la base `taller_ruta68` con datos ficticios.
2. Si tu usuario/clave de MySQL no son `root` / `root`, cámbialos en
   `src/main/java/com/tallerruta68/dao/jdbc/ConexionBD.java` (o define las variables de entorno `DB_USER` y `DB_PASSWORD`).
3. Abre la carpeta como **proyecto Maven** (IntelliJ: *File → Open →* `pom.xml` → *Open as Project*) y ejecuta
   `mvn clean javafx:run` (panel Maven → Plugins → javafx → `javafx:run`). Requiere JDK 21.
4. Pruebas: `mvn test`.

## Variante sorteada
La regla de negocio se elige en `config/Configuracion.java` (`REGLA_SORTEADA`: 1 a 4) y los límites de la ficha
están ahí mismo. La interfaz implementa los cuatro requisitos I1 a I4.

## Arquitectura (MVC + DAO/Repository)
```
com.tallerruta68
├── model        OrdenServicio (abstracta) → MantencionPreventiva, ReparacionMecanica, RevisionElectrica
│                Garantizable (interfaz), Cliente, Vehiculo, enums (estado, tipos)
├── dao          Interfaces DAO (contratos)       └── jdbc  Implementaciones JDBC (MySQL, consultas parametrizadas)
├── repository   Repository: reglas de negocio y operaciones; único punto de acceso del controlador
├── controller   Controladores JavaFX (solo hablan con los Repository)
├── util         Validador, Formato, Alertas, Campos, Ventanas, Recursos
├── exception    ValidacionException, ReglaNegocioException, PersistenciaException
└── resources    view/*.fxml · css/estilos.css · img/logo.png
```

## Documentación
— ficha del caso de negocio
— modelo entidad-relación normalizado
