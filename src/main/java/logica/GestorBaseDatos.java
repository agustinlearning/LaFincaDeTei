package logica;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class GestorBaseDatos {

    private static String urlOverride = null;
    private static final int SCHEMA_VERSION_ACTUAL = 3;

    public static void setDatabaseUrl(String nuevaUrl) {
        if (nuevaUrl != null && !nuevaUrl.trim().isEmpty()) {
            urlOverride = nuevaUrl;
        } else {
            urlOverride = null;
        }
    }

    public static String getDatabaseUrl() {
        return (urlOverride != null) ? urlOverride : ConfiguracionApp.getUrlBaseDatos();
    }

    public static Connection conectar() {
        Connection conexion = null;
        try {
            conexion = DriverManager.getConnection(getDatabaseUrl());
        } catch (SQLException e) {
            System.err.println("Error al conectar con SQLite: " + e.getMessage());
        }
        return conexion;
    }

    public static Path crearCopiaSeguridad() throws IOException {
        String actualUrl = getDatabaseUrl();
        String rutaOrigenStr = actualUrl.startsWith("jdbc:sqlite:") ? actualUrl.substring("jdbc:sqlite:".length()) : actualUrl;
        Path origen = Paths.get(rutaOrigenStr);
        if (!Files.isRegularFile(origen)) {
            throw new IOException("No se encontró el archivo de base de datos en: " + origen);
        }
        Path dirBackups = ConfiguracionApp.getDirectorioBackups();
        Files.createDirectories(dirBackups);
        String marcaTiempo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path destino = dirBackups.resolve("datos_finca_" + marcaTiempo + ".db");
        Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }

    public static int getSchemaVersion() {
        try (Connection conn = conectar()) {
            if (conn == null) return 0;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT MAX(version) FROM schema_version")) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException ignored) {
        }
        return 0;
    }

    public static void inicializarEstructura() {
        String sqlSchemaVersion = "CREATE TABLE IF NOT EXISTS schema_version ("
                + "version INTEGER PRIMARY KEY, "
                + "applied_at TEXT NOT NULL"
                + ");";

        String sqlBovino = "CREATE TABLE IF NOT EXISTS Bovino ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tipo TEXT NOT NULL, "
                + "nombre TEXT, "
                + "urlImagen TEXT, "
                + "fechaNac TEXT, "
                + "raza TEXT, "
                + "procedencia TEXT, "
                + "vivo INTEGER, "
                + "numero TEXT, "
                + "idMadre TEXT, "
                + "idPadre TEXT, "
                + "genero TEXT"
                + ");";
        String sqlEmbarazo = "CREATE TABLE IF NOT EXISTS Embarazo ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "idVaca TEXT, "
                + "idToro TEXT, "
                + "fechaEmbarazo TEXT, "
                + "fechaParto TEXT, "
                + "finalizado INTEGER, "
                + "FOREIGN KEY(idVaca) REFERENCES Bovino(id)"
                + ");";

        String sqlMedicamentos = "CREATE TABLE IF NOT EXISTS MedicamentoCatalogo ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre TEXT, "
                + "dosis TEXT"
                + ");";

        String sqlHistorialMed = "CREATE TABLE IF NOT EXISTS HistorialMedico ("
                + "idBovino TEXT, "
                + "idMedicamento INTEGER, "
                + "fechaAplicacion TEXT, "
                + "FOREIGN KEY(idBovino) REFERENCES Bovino(id), "
                + "FOREIGN KEY(idMedicamento) REFERENCES MedicamentoCatalogo(id)"
                + ");";

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            if (conn == null) {
                return;
            }
            stmt.execute(sqlSchemaVersion);
            stmt.execute(sqlBovino);
            stmt.execute(sqlEmbarazo);
            stmt.execute(sqlMedicamentos);
            stmt.execute(sqlHistorialMed);
            ejecutarMigraciones(conn);
            System.out.println("Base de datos inicializada correctamente (esquema v" + SCHEMA_VERSION_ACTUAL + ").");
        } catch (SQLException e) {
            System.err.println("Error al crear las tablas: " + e.getMessage());
        }
    }

    private static void ejecutarMigraciones(Connection conn) throws SQLException {
        int versionActual = 0;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(version) FROM schema_version")) {
            if (rs.next()) {
                versionActual = rs.getInt(1);
            }
        }

        if (versionActual < 2) {
            Set<String> colsBovino = obtenerColumnasTabla(conn, "Bovino");
            try (Statement stmt = conn.createStatement()) {
                if (!colsBovino.contains("idmadre")) {
                    stmt.execute("ALTER TABLE Bovino ADD COLUMN idMadre TEXT");
                }
                if (!colsBovino.contains("idpadre")) {
                    stmt.execute("ALTER TABLE Bovino ADD COLUMN idPadre TEXT");
                }
                if (!colsBovino.contains("genero")) {
                    stmt.execute("ALTER TABLE Bovino ADD COLUMN genero TEXT");
                }
            }
            registrarVersionEsquema(conn, 2);
        }

        if (versionActual < 3) {
            Set<String> colsHist = obtenerColumnasTabla(conn, "HistorialMedico");
            try (Statement stmt = conn.createStatement()) {
                if (!colsHist.contains("fechaaplicacion")) {
                    stmt.execute("ALTER TABLE HistorialMedico ADD COLUMN fechaAplicacion TEXT");
                }
            }
            registrarVersionEsquema(conn, 3);
        }
    }

    private static Set<String> obtenerColumnasTabla(Connection conn, String tabla) throws SQLException {
        Set<String> columnas = new HashSet<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tabla + ")")) {
            while (rs.next()) {
                columnas.add(rs.getString("name").toLowerCase());
            }
        }
        return columnas;
    }

    private static void registrarVersionEsquema(Connection conn, int version) throws SQLException {
        String sql = "INSERT OR REPLACE INTO schema_version(version, applied_at) VALUES(?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, version);
            pstmt.setString(2, LocalDateTime.now().toString());
            pstmt.executeUpdate();
        }
    }

    private static LocalDate parseFechaSegura(String fechaStr) {
        if (fechaStr == null || fechaStr.trim().isEmpty()) {
            return null;
        }
        String limpia = fechaStr.trim();
        try {
            if (limpia.length() >= 10) {
                return LocalDate.parse(limpia.substring(0, 10));
            }
            return LocalDate.parse(limpia);
        } catch (DateTimeParseException e) {
            System.err.println("Error parseando fecha '" + fechaStr + "': " + e.getMessage());
            return null;
        }
    }

    private static long extraerIdNumerico(String idBovino) {
        if (idBovino == null || idBovino.trim().isEmpty()) {
            throw new IllegalArgumentException("ID de bovino nulo o vacío");
        }
        return Long.parseLong(idBovino.replace("B-", "").trim());
    }

    private static boolean insertarBovinoBase(Bovino bovino, String tipo, String numero, String idMadre, String idPadre, String genero) {
        String sql = "INSERT INTO Bovino(tipo, nombre, urlImagen, fechaNac, raza, procedencia, vivo, numero, idMadre, idPadre, genero) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, tipo);
                pstmt.setString(2, bovino.getNombre());
                pstmt.setString(3, bovino.getUrlImagen() != null ? bovino.getUrlImagen() : "");
                if (bovino.getFechaNac() != null) {
                    pstmt.setString(4, bovino.getFechaNac().toString());
                } else {
                    pstmt.setNull(4, Types.VARCHAR);
                }
                pstmt.setString(5, bovino.getRaza());
                pstmt.setString(6, bovino.getProcedencia());
                pstmt.setInt(7, Boolean.TRUE.equals(bovino.getVivo()) ? 1 : 0);
                if (numero != null) {
                    pstmt.setString(8, numero);
                } else {
                    pstmt.setNull(8, Types.VARCHAR);
                }
                if (idMadre != null && !idMadre.trim().isEmpty()) {
                    pstmt.setString(9, idMadre);
                } else {
                    pstmt.setNull(9, Types.VARCHAR);
                }
                if (idPadre != null && !idPadre.trim().isEmpty()) {
                    pstmt.setString(10, idPadre);
                } else {
                    pstmt.setNull(10, Types.VARCHAR);
                }
                if (genero != null && !genero.trim().isEmpty()) {
                    pstmt.setString(11, genero);
                } else {
                    pstmt.setNull(11, Types.VARCHAR);
                }

                int filas = pstmt.executeUpdate();
                if (filas <= 0) {
                    return false;
                }

                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long idGenerado = generatedKeys.getLong(1);
                        bovino.setId("B-" + idGenerado);
                        System.out.println(tipo + " guardado exitosamente con el ID: " + bovino.getId());
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar " + tipo + ": " + e.getMessage());
        }
        return false;
    }

    public static boolean insertarVaca(Vaca vaca) {
        return insertarBovinoBase(vaca, "VACA", null, null, null, null);
    }

    public static boolean insertarToro(Toro toro) {
        return insertarBovinoBase(toro, "TORO", null, null, null, null);
    }

    public static boolean insertarBecerrito(Becerrito becerrito) {
        String idMadre = (becerrito.getMadre() != null) ? becerrito.getMadre().getId() : null;
        String idPadre = (becerrito.getPadre() != null) ? becerrito.getPadre().getId() : null;
        return insertarBovinoBase(becerrito, "BECERRITO", becerrito.getNumero(), idMadre, idPadre, becerrito.getGenero());
    }

    public static boolean actualizarBovino(Bovino bovino) {
        String sql = "UPDATE Bovino SET nombre = ?, raza = ?, fechaNac = ?, procedencia = ?, urlImagen = ?, numero = ?, genero = ? WHERE id = ?";
        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, bovino.getNombre());
                pstmt.setString(2, bovino.getRaza());
                if (bovino.getFechaNac() != null) {
                    pstmt.setString(3, bovino.getFechaNac().toString());
                } else {
                    pstmt.setNull(3, Types.VARCHAR);
                }
                pstmt.setString(4, bovino.getProcedencia());
                pstmt.setString(5, bovino.getUrlImagen());

                if (bovino instanceof Becerrito) {
                    Becerrito bec = (Becerrito) bovino;
                    pstmt.setString(6, bec.getNumero());
                    pstmt.setString(7, bec.getGenero());
                } else {
                    pstmt.setNull(6, Types.VARCHAR);
                    pstmt.setNull(7, Types.VARCHAR);
                }

                long idNumerico = extraerIdNumerico(bovino.getId());
                pstmt.setLong(8, idNumerico);

                return pstmt.executeUpdate() > 0;
            }
        } catch (Exception e) {
            System.err.println("Error al actualizar bovino: " + e.getMessage());
            return false;
        }
    }

    public static boolean eliminarBovino(String idBovino) {
        String sql = "UPDATE Bovino SET vivo = 0 WHERE id = ?";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                long idNumerico = extraerIdNumerico(idBovino);
                pstmt.setLong(1, idNumerico);
                boolean ok = pstmt.executeUpdate() > 0;
                if (ok) {
                    System.out.println("Bovino " + idBovino + " eliminado correctamente (Soft Delete).");
                }
                return ok;
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Error al eliminar el bovino: " + e.getMessage());
            return false;
        }
    }

    public static boolean insertarEmbarazo(Embarazo embarazo, String idVaca) {
        String sql = "INSERT INTO Embarazo(idVaca, fechaEmbarazo, finalizado) VALUES(?, ?, ?)";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, idVaca);
                if (embarazo.getFechaEmbarazo() != null) {
                    pstmt.setString(2, embarazo.getFechaEmbarazo().toString());
                } else {
                    pstmt.setNull(2, Types.VARCHAR);
                }
                pstmt.setInt(3, 0);
                int filas = pstmt.executeUpdate();
                if (filas <= 0) {
                    return false;
                }
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long idGenerado = generatedKeys.getLong(1);
                        embarazo.setId(String.valueOf(idGenerado));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar el embarazo: " + e.getMessage());
        }
        return false;
    }

    public static boolean actualizarEmbarazoParto(Embarazo embarazo, String idToro) {
        if (embarazo == null || embarazo.getId() == null || embarazo.getId().trim().isEmpty()) {
            System.err.println("Error al actualizar el embarazo: ID de embarazo nulo o vacío.");
            return false;
        }
        String sql = "UPDATE Embarazo SET fechaParto = ?, finalizado = 1, idToro = ? WHERE id = ?";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                if (embarazo.getFechaParto() != null) {
                    pstmt.setString(1, embarazo.getFechaParto().toString());
                } else {
                    pstmt.setNull(1, Types.VARCHAR);
                }
                if (idToro != null && !idToro.trim().isEmpty()) {
                    pstmt.setString(2, idToro);
                } else {
                    pstmt.setNull(2, Types.VARCHAR);
                }
                pstmt.setLong(3, Long.parseLong(embarazo.getId().trim()));

                boolean ok = pstmt.executeUpdate() > 0;
                if (ok) {
                    System.out.println("Parto actualizado en la base de datos.");
                }
                return ok;
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error al actualizar el embarazo: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarUrlImagen(String idBovino, String urlImagen) {
        String sql = "UPDATE Bovino SET urlImagen = ? WHERE id = ?";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                long idNumerico = extraerIdNumerico(idBovino);
                pstmt.setString(1, urlImagen);
                pstmt.setLong(2, idNumerico);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Error al actualizar la imagen: " + e.getMessage());
            return false;
        }
    }

    public static ArrayList<Vaca> cargarVacas() {
        ArrayList<Vaca> vacas = new ArrayList<>();
        String sql = "SELECT * FROM Bovino WHERE UPPER(tipo) = 'VACA' AND vivo = 1";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return vacas;
            }
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String id = "B-" + rs.getLong("id");
                    String nombre = rs.getString("nombre");
                    String urlImagen = rs.getString("urlImagen");
                    LocalDate fechaNac = parseFechaSegura(rs.getString("fechaNac"));
                    String raza = rs.getString("raza");
                    String procedencia = rs.getString("procedencia");

                    Vaca vaca = Vaca.reconstruirDesdeBD(id, nombre, urlImagen, fechaNac, raza, procedencia);
                    vacas.add(vaca);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar vacas: " + e.getMessage());
        }
        return vacas;
    }

    public static ArrayList<Toro> cargarToros() {
        ArrayList<Toro> toros = new ArrayList<>();
        String sql = "SELECT * FROM Bovino WHERE UPPER(tipo) = 'TORO' AND vivo = 1";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return toros;
            }
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String id = "B-" + rs.getLong("id");
                    String nombre = rs.getString("nombre");
                    String urlImagen = rs.getString("urlImagen");
                    LocalDate fechaNac = parseFechaSegura(rs.getString("fechaNac"));
                    String raza = rs.getString("raza");
                    String procedencia = rs.getString("procedencia");

                    Toro toro = new Toro(id, nombre, urlImagen, fechaNac, raza, procedencia);
                    toros.add(toro);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar toros: " + e.getMessage());
        }
        return toros;
    }

    public static ArrayList<Becerrito> cargarBecerritos() {
        return cargarBecerritos(null, null);
    }

    public static ArrayList<Becerrito> cargarBecerritos(ArrayList<Vaca> vacasCargadas, ArrayList<Toro> torosCargados) {
        ArrayList<Becerrito> becerritos = new ArrayList<>();
        String sql = "SELECT * FROM Bovino WHERE UPPER(tipo) = 'BECERRITO' AND vivo = 1";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return becerritos;
            }
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String id = "B-" + rs.getLong("id");
                    String nombre = rs.getString("nombre");
                    String urlImagen = rs.getString("urlImagen");
                    LocalDate fechaNac = parseFechaSegura(rs.getString("fechaNac"));
                    String raza = rs.getString("raza");
                    String procedencia = rs.getString("procedencia");
                    String numero = rs.getString("numero");
                    String idMadre = rs.getString("idMadre");
                    String idPadre = rs.getString("idPadre");
                    String genero = rs.getString("genero");

                    Becerrito becerrito = new Becerrito(id, nombre, urlImagen, fechaNac, raza, procedencia);
                    becerrito.setNumero(numero);
                    becerrito.setGenero(genero);

                    if (vacasCargadas != null && idMadre != null && !idMadre.trim().isEmpty()) {
                        for (Vaca v : vacasCargadas) {
                            if (v.getId() != null && v.getId().equals(idMadre)) {
                                becerrito.setMadre(v);
                                v.getMisHijos().add(becerrito);
                                break;
                            }
                        }
                    }

                    if (torosCargados != null && idPadre != null && !idPadre.trim().isEmpty()) {
                        for (Toro t : torosCargados) {
                            if (t.getId() != null && t.getId().equals(idPadre)) {
                                becerrito.setPadre(t);
                                t.getMisHijos().add(becerrito);
                                break;
                            }
                        }
                    }

                    becerritos.add(becerrito);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar becerritos: " + e.getMessage());
        }
        return becerritos;
    }

    public static void cargarEmbarazos(ArrayList<Vaca> vacasCargadas) {
        cargarEmbarazos(vacasCargadas, null);
    }

    public static void cargarEmbarazos(ArrayList<Vaca> vacasCargadas, ArrayList<Toro> torosCargados) {
        String sql = "SELECT * FROM Embarazo ORDER BY id ASC";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return;
            }
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String idEmbarazo = String.valueOf(rs.getLong("id"));
                    String idVaca = rs.getString("idVaca");
                    String idToro = rs.getString("idToro");
                    LocalDate fechaEmbarazo = parseFechaSegura(rs.getString("fechaEmbarazo"));
                    int finalizadoInt = rs.getInt("finalizado");
                    boolean finalizado = (finalizadoInt == 1);

                    if (fechaEmbarazo == null) {
                        continue;
                    }

                    Embarazo embarazo = new Embarazo(fechaEmbarazo);
                    embarazo.setId(idEmbarazo);
                    embarazo.setFinalizado(finalizado);

                    if (finalizado) {
                        embarazo.setFechaParto(parseFechaSegura(rs.getString("fechaParto")));
                    }

                    if (torosCargados != null && idToro != null && !idToro.trim().isEmpty()) {
                        Toro toroEncontrado = null;
                        for (Toro t : torosCargados) {
                            if (t.getId() != null && t.getId().equals(idToro)) {
                                toroEncontrado = t;
                                break;
                            }
                        }
                        // Compatibilidad con registros antiguos que guardaron el nombre del toro
                        if (toroEncontrado == null) {
                            for (Toro t : torosCargados) {
                                if (t.getNombre() != null && t.getNombre().equalsIgnoreCase(idToro)) {
                                    toroEncontrado = t;
                                    break;
                                }
                            }
                        }
                        if (toroEncontrado != null) {
                            embarazo.setPadre(toroEncontrado);
                        }
                    }

                    for (Vaca v : vacasCargadas) {
                        if (v.getId() != null && v.getId().equals(idVaca)) {
                            v.getMisEmbarazos().add(embarazo);
                            break;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar embarazos: " + e.getMessage());
        }
    }

    public static boolean actualizarTipoBovino(String idBovino, String nuevoTipo) {
        String sql = "UPDATE Bovino SET tipo = ? WHERE id = ?";
        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, nuevoTipo);
                long idNumerico = extraerIdNumerico(idBovino);
                pstmt.setLong(2, idNumerico);
                return pstmt.executeUpdate() > 0;
            }
        } catch (Exception e) {
            System.err.println("Error al cambiar tipo: " + e.getMessage());
            return false;
        }
    }

    public static boolean insertarMedicamentoCatalogo(Medicamento medicamento) {
        String sql = "INSERT INTO MedicamentoCatalogo(nombre, dosis) VALUES(?, ?)";
        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, medicamento.getNombre());
                pstmt.setString(2, medicamento.getDosis());
                int filas = pstmt.executeUpdate();
                if (filas <= 0) {
                    return false;
                }

                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long idGenerado = generatedKeys.getLong(1);
                        medicamento.setId(String.valueOf(idGenerado));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar medicamento en catálogo: " + e.getMessage());
        }
        return false;
    }

    public static boolean asignarMedicamentoBovino(String idBovino, String idMedicamento) {
        String sql = "INSERT INTO HistorialMedico(idBovino, idMedicamento) VALUES(?, ?)";
        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, idBovino);
                pstmt.setInt(2, Integer.parseInt(idMedicamento));
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error al asignar medicamento al bovino: " + e.getMessage());
            return false;
        }
    }

    public static void cargarHistorialMedico(GestionFinca finca) {
        String sql = "SELECT * FROM HistorialMedico";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return;
            }
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String idBovino = rs.getString("idBovino");
                    String idMedicamento = String.valueOf(rs.getInt("idMedicamento"));

                    Medicamento medEncontrado = null;
                    for (Medicamento m : finca.getCatalogoMedicamentos()) {
                        if (m.getId() != null && m.getId().equals(idMedicamento)) {
                            medEncontrado = m;
                            break;
                        }
                    }

                    if (medEncontrado != null) {
                        Bovino bovinoEncontrado = finca.buscarBovinoPorId(idBovino);
                        if (bovinoEncontrado != null) {
                            bovinoEncontrado.getMisMedicamentos().add(medEncontrado);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar historial médico: " + e.getMessage());
        }
    }

    public static boolean eliminarMedicamentoCatalogo(String idMedicamento) {
        String sqlHistorial = "DELETE FROM HistorialMedico WHERE idMedicamento = ?";
        String sqlCatalogo = "DELETE FROM MedicamentoCatalogo WHERE id = ?";
        try (Connection conn = conectar()) {
            if (conn == null) {
                return false;
            }
            boolean autoCommitPrevio = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtHist = conn.prepareStatement(sqlHistorial);
                 PreparedStatement pstmtCat = conn.prepareStatement(sqlCatalogo)) {

                int idMed = Integer.parseInt(idMedicamento);
                pstmtHist.setInt(1, idMed);
                pstmtHist.executeUpdate();

                pstmtCat.setInt(1, idMed);
                int filas = pstmtCat.executeUpdate();

                conn.commit();
                return filas > 0;
            } catch (SQLException | NumberFormatException e) {
                conn.rollback();
                System.err.println("Error al eliminar medicamento: " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(autoCommitPrevio);
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar medicamento: " + e.getMessage());
            return false;
        }
    }

    public static ArrayList<Medicamento> cargarCatalogoMedicamentos() {
        ArrayList<Medicamento> catalogo = new ArrayList<>();
        String sql = "SELECT * FROM MedicamentoCatalogo";

        try (Connection conn = conectar()) {
            if (conn == null) {
                return catalogo;
            }
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String id = String.valueOf(rs.getInt("id"));
                    String nombre = rs.getString("nombre");
                    String dosis = rs.getString("dosis");

                    Medicamento med = new Medicamento(id, nombre, dosis);
                    catalogo.add(med);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar catálogo de medicamentos: " + e.getMessage());
        }
        return catalogo;
    }
}
