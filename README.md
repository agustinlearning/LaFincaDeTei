# La Finca de Tei

Aplicación de escritorio en **Java** para la gestión ganadera de una finca: control de bovinos (**Vacas**, **Toros** y **Becerritos**), seguimiento de embarazos con alertas automáticas, registro de partos con genealogía, historial médico y copias de seguridad locales.

---

## Funcionalidades principales

- **Panel de Control (Dashboard):** resumen inmediato del hato (total de vacas, toros, becerritos y embarazos activos), accesos rápidos y tabla de alertas en tiempo real.
- **Gestión de Bovinos:** registro, edición, búsqueda en vivo (por nombre, código o raza), filtro por categoría (`Todos`, `Vacas`, `Toros`, `Becerritos`), fotografía con escalado proporcional y baja lógica (*soft delete*).
- **Control de Gestación y Alertas (283 días):** cálculo automático de fecha probable de parto y estados con código de color:
  - **En curso:** menos de 220 días.
  - **Secado:** a partir de los 220 días.
  - **Pre-Parto:** a partir de los 270 días.
  - **¡PELIGRO ROJO!:** a partir de los 285 días (gestación vencida).
- **Registro de Partos y Genealogía:** al finalizar un embarazo se crea automáticamente el becerrito vinculado a su madre y padre, actualizando la descendencia de ambos. También permite convertir un becerrito a **Vaca** o **Toro** conservando su historial médico.
- **Catálogo e Historial Médico:** administración global de medicamentos y registro de aplicaciones por animal, con limpieza transaccional para evitar datos huérfanos.
- **Interfaz Moderna (Claro / Oscuro):** construida con **Java Swing** y **FlatLaf**, ventanas redimensionables y preferencia de tema persistente.
- **Datos Centralizados y Copias de Seguridad:** base de datos SQLite con migraciones versionadas (`schema_version`) y respaldo en un clic.

---

## Vista previa

| Panel de Control (Modo Claro) | Panel de Control (Modo Oscuro) |
| :---: | :---: |
| ![Panel de Control Claro](docs/capturas/despues/01_principal_claro.png) | ![Panel de Control Oscuro](docs/capturas/despues/02_principal_oscuro.png) |

| Listado de Bovinos | Modificar Bovino |
| :---: | :---: |
| ![Listado de Bovinos](docs/capturas/despues/03_listar_bovinos.png) | ![Modificar Bovino](docs/capturas/despues/05_modificar_bovino.png) |

> Puedes ver todas las capturas comparativas en [`docs/capturas/antes/`](docs/capturas/antes/README.md) y [`docs/capturas/despues/`](docs/capturas/despues/README.md).

---

## Tecnologías y arquitectura

- **Lenguaje:** Java 21 LTS
- **Interfaz gráfica:** Java Swing + [FlatLaf 3.5.4](https://www.formdev.com/flatlaf/) + [LGoodDatePicker 11.2.1](https://github.com/LGoodDatePicker/LGoodDatePicker)
- **Base de datos:** SQLite embebido (`sqlite-jdbc` 3.42.0.0)
- **Compilación y dependencias:** Maven (estructura estándar)

### Estructura del proyecto

```text
LaFincaDeTei/
├── pom.xml                                  # Configuración Maven única (Java 21 + JAR ejecutable)
├── docs/capturas/                           # Capturas de pantalla (antes y después)
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── logica/
    │   │   │   ├── Bovino.java              # Clase base abstracta
    │   │   │   ├── Vaca.java                # Embarazos e hijos
    │   │   │   ├── Toro.java                # Descendencia
    │   │   │   ├── Becerrito.java           # Número/arete, género, madre y padre
    │   │   │   ├── Embarazo.java            # Reglas de gestación (283 días) y alertas
    │   │   │   ├── Medicamento.java         # Entidad del catálogo médico
    │   │   │   ├── GestionFinca.java        # Coordinador principal (Singleton)
    │   │   │   ├── GestorBaseDatos.java     # Persistencia SQLite, migraciones y backups
    │   │   │   └── ConfiguracionApp.java    # Rutas centralizadas (~/.lafincadetei/)
    │   │   └── visual/
    │   │       ├── EstilosUI.java           # Tema FlatLaf (claro/oscuro) y helpers UI
    │   │       ├── Principal.java           # Punto de entrada y Panel de Control
    │   │       ├── ListarBovinos.java       # Listado con búsqueda en vivo y filtros
    │   │       ├── AgregarBovino.java       # Registro y edición de animales
    │   │       ├── RegistrarEmbarazo.java
    │   │       ├── FinalizarParto.java
    │   │       ├── AgregarMedicamento.java
    │   │       ├── ListarMedicamentos.java
    │   │       └── VerMedicamentosBovino.java
    │   └── resources/
    │       └── recursos/                    # Iconos y recursos gráficos
    └── test/
        └── java/
            └── PruebasFase2.java            # Suite de pruebas automatizadas (BD temporal)
```

---

## Requisitos e instalación

- **JDK 21 LTS** (asegúrate de configurarlo como Project SDK en IntelliJ IDEA).
- **Maven 3.x** (o IntelliJ IDEA con soporte Maven integrado).

### Ejecutar desde IntelliJ IDEA
1. Clona el repositorio y ábrelo en IntelliJ IDEA.
2. En **File → Project Structure → Project**, selecciona **SDK: Java 21**.
3. Abre la pestaña **Maven** y haz clic en **Reload All Maven Projects** para descargar `sqlite-jdbc`, `LGoodDatePicker` y `flatlaf`.
4. Ejecuta la clase principal: `visual.Principal`.

### Compilar y empaquetar desde terminal (Maven)
```bash
mvn clean package
java -jar target/laFincaDeTei-1.0-SNAPSHOT-jar-with-dependencies.jar
```

### Ejecutar pruebas automatizadas
Las pruebas usan una base de datos SQLite temporal y no modifican tus datos reales:

```bash
# Desde la raíz del repositorio (compilación directa con javac)
mkdir -p /tmp/finca_test/classes /tmp/finca_test/test_classes
CP="lib/sqlite-jdbc-3.42.0.0.jar:lib/LGoodDatePicker-11.2.1.jar:<ruta-a-flatlaf.jar>"
javac --release 21 -encoding UTF-8 -cp "$CP" -d /tmp/finca_test/classes $(find src/main/java -name '*.java')
javac --release 21 -encoding UTF-8 -cp "/tmp/finca_test/classes:$CP" -d /tmp/finca_test/test_classes src/test/java/PruebasFase2.java
java -cp "/tmp/finca_test/test_classes:/tmp/finca_test/classes:$CP" PruebasFase2
```

---

## Almacenamiento de datos y copias de seguridad

Para evitar que los datos dependan de la carpeta desde donde se abra el programa, la aplicación guarda automáticamente su información en la carpeta del usuario:

```text
~/.lafincadetei/
├── datos_finca.db     # Base de datos SQLite (esquema versionado)
├── images/            # Fotografías de los bovinos
└── backups/           # Copias de seguridad generadas desde la app
```

- **Migración automática:** la primera vez que se ejecuta, si detecta un archivo `datos_finca.db` o fotos en `src/images/` dentro del proyecto, los copia automáticamente a `~/.lafincadetei/`.
- **Copia de seguridad:** disponible desde el botón **Copia de Seguridad** en la pantalla principal o en **Herramientas → Crear Copia de Seguridad**.
- **Directorio personalizado (opcional):** se puede indicar otra carpeta al lanzar la app con `-Dlafinca.home=/ruta/personalizada`.

---

## Autores

Proyecto desarrollado por **Agustín** y **Juan** para **Tei**.