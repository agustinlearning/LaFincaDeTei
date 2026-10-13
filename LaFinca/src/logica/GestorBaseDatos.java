package logica;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class GestorBaseDatos {

    private static final String URL = "jdbc:sqlite:datos_finca.db";

    public static Connection conectar() {
        Connection conexion = null;
        try {
            conexion = DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.out.println("Error al conectar con SQLite: " + e.getMessage());
        }
        return conexion;
    }

    public static void inicializarEstructura() {
        String sqlBovino = "CREATE TABLE IF NOT EXISTS Bovino ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tipo TEXT NOT NULL, "
                + "nombre TEXT, "
                + "urlImagen TEXT, "
                + "fechaNac TEXT, "
                + "raza TEXT, "
                + "procedencia TEXT, "
                + "vivo INTEGER, "
                + "numero TEXT" 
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
                + "FOREIGN KEY(idBovino) REFERENCES Bovino(id), "
                + "FOREIGN KEY(idMedicamento) REFERENCES MedicamentoCatalogo(id)"
                + ");";

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlBovino);
            stmt.execute(sqlEmbarazo);
            stmt.execute(sqlMedicamentos);
            stmt.execute(sqlHistorialMed);
            System.out.println("Base de datos inicializada correctamente.");
        } catch (SQLException e) {
            System.out.println("Error al crear las tablas: " + e.getMessage());
        }
    }
    
    public static void cargarBovinosDesdeBD(GestionFinca finca) {
        String sql = "SELECT * FROM Bovino";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String idStr = "B-" + rs.getLong("id");
                String tipo = rs.getString("tipo");
                String nombre = rs.getString("nombre");
                String urlImagen = rs.getString("urlImagen");
                LocalDate fechaNac = LocalDate.parse(rs.getString("fechaNac"));
                String raza = rs.getString("raza");
                String procedencia = rs.getString("procedencia");
                boolean vivo = rs.getInt("vivo") == 1;

                if (tipo.equals("VACA")) {
                    Vaca vaca = new Vaca(idStr, nombre, urlImagen, fechaNac, raza, procedencia);
                    vaca.setVivo(vivo);
                    finca.getLasVacas().add(vaca);
                    
                } else if (tipo.equals("TORO")) {
                    Toro toro = new Toro(idStr, nombre, urlImagen, fechaNac, raza, procedencia);
                    toro.setVivo(vivo);
                    finca.getLosToros().add(toro);
                    
                } else if (tipo.equals("BECERRITO")) {
                    Becerrito becerrito = new Becerrito(idStr, nombre, urlImagen, fechaNac, raza, procedencia);
                    becerrito.setVivo(vivo);
                    becerrito.setNumero(rs.getString("numero"));
                    finca.getLosBecerritos().add(becerrito);
                }
            }
            System.out.println("Datos cargados desde la base de datos exitosamente.");

        } catch (Exception e) {
            System.out.println("Error al cargar los datos: " + e.getMessage());
        }
    }


    public static void insertarVaca(Vaca vaca) {
        String sql = "INSERT INTO Bovino(tipo, nombre, urlImagen, fechaNac, raza, procedencia, vivo) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "VACA");
            pstmt.setString(2, vaca.getNombre());
            pstmt.setString(3, vaca.getUrlImagen());
            pstmt.setString(4, vaca.getFechaNac().toString());
            pstmt.setString(5, vaca.getRaza());
            pstmt.setString(6, vaca.getProcedencia());
            pstmt.setInt(7, vaca.getVivo() ? 1 : 0); // SQLite no tiene boolean

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long idGenerado = generatedKeys.getLong(1);
                    vaca.setId("B-" + idGenerado);
                    System.out.println("Vaca guardada exitosamente con el ID: " + vaca.getId());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar la vaca: " + e.getMessage());
        }
    }
    
    public static void insertarToro(Toro toro) {
        String sql = "INSERT INTO Bovino(tipo, nombre, urlImagen, fechaNac, raza, procedencia, vivo) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "TORO");
            pstmt.setString(2, toro.getNombre());
            pstmt.setString(3, toro.getUrlImagen());
            pstmt.setString(4, toro.getFechaNac().toString());
            pstmt.setString(5, toro.getRaza());
            pstmt.setString(6, toro.getProcedencia());
            pstmt.setInt(7, toro.getVivo() ? 1 : 0);

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long idGenerado = generatedKeys.getLong(1);
                    toro.setId("B-" + idGenerado);
                    System.out.println("Toro guardado exitosamente con el ID: " + toro.getId());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar el toro: " + e.getMessage());
        }
    }
    
    
    
    public static void insertarBecerrito(Becerrito becerrito) {
        String sql = "INSERT INTO Bovino(tipo, nombre, urlImagen, fechaNac, raza, procedencia, vivo, numero) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "BECERRITO");
            pstmt.setString(2, becerrito.getNombre());
            pstmt.setString(3, becerrito.getUrlImagen());
            pstmt.setString(4, becerrito.getFechaNac().toString());
            pstmt.setString(5, becerrito.getRaza());
            pstmt.setString(6, becerrito.getProcedencia());
            pstmt.setInt(7, becerrito.getVivo() ? 1 : 0);
            
            pstmt.setString(8, becerrito.getNumero());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long idGenerado = generatedKeys.getLong(1);
                    becerrito.setId("B-" + idGenerado);
                    System.out.println("Becerrito guardado exitosamente con el ID: " + becerrito.getId());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar el becerrito: " + e.getMessage());
        }
    }
    
    public static void actualizarBovino(logica.Bovino bovino) {
        String sql = "UPDATE Bovino SET nombre = ?, raza = ?, fechaNac = ?, procedencia = ?, urlImagen = ? WHERE id = ?";
        try (java.sql.Connection conn = conectar();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, bovino.getNombre());
            pstmt.setString(2, bovino.getRaza());
            pstmt.setString(3, bovino.getFechaNac().toString());
            pstmt.setString(4, bovino.getProcedencia());
            pstmt.setString(5, bovino.urlImagen);
            
            int idNumerico = Integer.parseInt(bovino.getId().replace("B-", ""));
            pstmt.setInt(6, idNumerico);
            
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar: " + e.getMessage());
        }
    }
    
    public static void eliminarBovino(String idBovino) {
        String sql = "UPDATE Bovino SET vivo = 0 WHERE id = ?";
        
        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int idNumerico = Integer.parseInt(idBovino.replace("B-", ""));
            
            pstmt.setInt(1, idNumerico);
            pstmt.executeUpdate();
            System.out.println("Bovino " + idBovino + " eliminado correctamente (Soft Delete).");
            
        } catch (SQLException e) {
            System.out.println("Error al eliminar el bovino: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error al parsear el ID del bovino: " + e.getMessage());
        }
    }
    
    public static void insertarEmbarazo(Embarazo embarazo, String idVaca) {
        String sql = "INSERT INTO Embarazo(idVaca, fechaEmbarazo, finalizado) VALUES(?, ?, ?)";

        try (Connection conn = conectar();
               PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
               pstmt.setString(1, idVaca);
               pstmt.setString(2, embarazo.getFechaEmbarazo().toString()); 
               pstmt.setInt(3, 0);
               pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar el embarazo: " + e.getMessage());
        }
    }

    public static void actualizarEmbarazoParto(Embarazo embarazo, String idToro) {
        String sql = "UPDATE Embarazo SET fechaParto = ?, finalizado = 1, idToro = ? WHERE fechaEmbarazo = ?";

        try (Connection conn = conectar();
               PreparedStatement pstmt = conn.prepareStatement(sql)) {
               pstmt.setString(1, embarazo.getFechaParto().toString());
               pstmt.setString(2, idToro);
               pstmt.setString(3, embarazo.getFechaEmbarazo().toString());

               pstmt.executeUpdate();
            System.out.println("Parto actualizado en la base de datos.");
        } catch (SQLException e) {
            System.out.println("Error al actualizar el embarazo: " + e.getMessage());
        }
    }
    
    public static void actualizarUrlImagen(String idBovino, String urlImagen) {
        long idNumerico = Long.parseLong(idBovino.replace("B-", ""));
        
        String sql = "UPDATE Bovino SET urlImagen = ? WHERE id = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, urlImagen);
            pstmt.setLong(2, idNumerico);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al actualizar la imagen: " + e.getMessage());
        }
    }
    
    public static ArrayList<Vaca> cargarVacas() {
        ArrayList<Vaca> vacas = new ArrayList<>();
        String sql = "SELECT * FROM Bovino WHERE tipo = 'VACA' AND vivo = 1";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = "B-" + rs.getLong("id");
                String nombre = rs.getString("nombre");
                String urlImagen = rs.getString("urlImagen");
                LocalDate fechaNac = LocalDate.parse(rs.getString("fechaNac"));
                String raza = rs.getString("raza");
                String procedencia = rs.getString("procedencia");

                Vaca vaca = Vaca.reconstruirDesdeBD(id, nombre, urlImagen, fechaNac, raza, procedencia);
                vacas.add(vaca);
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar vacas: " + e.getMessage());
        }
        return vacas;
    }

    public static ArrayList<Toro> cargarToros() {
        ArrayList<Toro> toros = new ArrayList<>();
        String sql = "SELECT * FROM Bovino WHERE tipo = 'TORO' AND vivo = 1";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = "B-" + rs.getLong("id");
                String nombre = rs.getString("nombre");
                String urlImagen = rs.getString("urlImagen");
                LocalDate fechaNac = LocalDate.parse(rs.getString("fechaNac"));
                String raza = rs.getString("raza");
                String procedencia = rs.getString("procedencia");

                Toro toro = new Toro(id, nombre, urlImagen, fechaNac, raza, procedencia);
                toros.add(toro);
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar toros: " + e.getMessage());
        }
        return toros;
    }
    
    public static ArrayList<Becerrito> cargarBecerritos() {
        ArrayList<Becerrito> becerritos = new ArrayList<>();
        String sql = "SELECT * FROM Bovino WHERE UPPER(tipo) = 'BECERRITO' AND vivo = 1";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = "B-" + rs.getLong("id");
                String nombre = rs.getString("nombre");
                String urlImagen = rs.getString("urlImagen");
                LocalDate fechaNac = LocalDate.parse(rs.getString("fechaNac"));
                String raza = rs.getString("raza");
                String procedencia = rs.getString("procedencia");

                Becerrito becerrito = new Becerrito(id, nombre, urlImagen, fechaNac, raza, procedencia);
                becerritos.add(becerrito);
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar becerritos: " + e.getMessage());
        }
        return becerritos;
    }

    public static void cargarEmbarazos(ArrayList<Vaca> vacasCargadas) {
        String sql = "SELECT * FROM Embarazo";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String idVaca = rs.getString("idVaca");
                String fechaEmbarazoStr = rs.getString("fechaEmbarazo");
                int finalizadoInt = rs.getInt("finalizado");
                boolean finalizado = (finalizadoInt == 1);
                
                Embarazo embarazo = null;
                try {
                    if (fechaEmbarazoStr != null && fechaEmbarazoStr.length() >= 10) {
                        embarazo = new Embarazo(LocalDate.parse(fechaEmbarazoStr.substring(0, 10)));
                    }
                } catch (Exception e) {
                    System.out.println("Error parseando fecha embarazo: " + fechaEmbarazoStr);
                    continue; 
                }
                
                if (embarazo != null) {
                    embarazo.setFinalizado(finalizado);
                    
                    if (finalizado) {
                        String fechaPartoStr = rs.getString("fechaParto");
                        try {
                            if (fechaPartoStr != null && fechaPartoStr.length() >= 10) {
                                embarazo.setFechaParto(LocalDate.parse(fechaPartoStr.substring(0, 10)));
                            }
                        } catch (Exception e) {
                            System.out.println("Error parseando fecha parto: " + fechaPartoStr);
                        }
                    }

                    for (Vaca v : vacasCargadas) {
                        if (v.getId().equals(idVaca)) {
                            v.getMisEmbarazos().add(embarazo);
                            break;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar embarazos: " + e.getMessage());
        }
    }

    public static void actualizarTipoBovino(String idBovino, String nuevoTipo) {
        String sql = "UPDATE Bovino SET tipo = ? WHERE id = ?";
        try (java.sql.Connection conn = conectar();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nuevoTipo);
            int idNumerico = Integer.parseInt(idBovino.replace("B-", ""));
            pstmt.setInt(2, idNumerico);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al cambiar tipo: " + e.getMessage());
        }
    }
    
    public static void insertarMedicamentoCatalogo(Medicamento medicamento) {
        String sql = "INSERT INTO MedicamentoCatalogo(nombre, dosis) VALUES(?, ?)";
        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, medicamento.getNombre());
            pstmt.setString(2, medicamento.getDosis());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long idGenerado = generatedKeys.getLong(1);
                    medicamento.setId(String.valueOf(idGenerado));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar medicamento en catálogo: " + e.getMessage());
        }
    }
    
    public static void asignarMedicamentoBovino(String idBovino, String idMedicamento) {
        String sql = "INSERT INTO HistorialMedico(idBovino, idMedicamento) VALUES(?, ?)";
        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, idBovino);
            pstmt.setInt(2, Integer.parseInt(idMedicamento)); 
            pstmt.executeUpdate();

        } catch (SQLException | NumberFormatException e) {
            System.out.println("Error al asignar medicamento al bovino: " + e.getMessage());
        }
    }

    public static void cargarHistorialMedico(GestionFinca finca) {
        String sql = "SELECT * FROM HistorialMedico";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String idBovino = rs.getString("idBovino");
                String idMedicamento = String.valueOf(rs.getInt("idMedicamento"));

                Medicamento medEncontrado = null;
                for (Medicamento m : finca.getCatalogoMedicamentos()) {
                    if (m.getId().equals(idMedicamento)) {
                        medEncontrado = m;
                        break;
                    }
                }

                if (medEncontrado != null) {
                    Bovino bovinoEncontrado = null;
                    
                    for (Vaca v : finca.getLasVacas()) {
                        if (v.getId().equals(idBovino)) { bovinoEncontrado = v; break; }
                    }
                    if (bovinoEncontrado == null) {
                        for (Toro t : finca.getLosToros()) {
                            if (t.getId().equals(idBovino)) { bovinoEncontrado = t; break; }
                        }
                    }
                    if (bovinoEncontrado == null) {
                        for (Becerrito b : finca.getLosBecerritos()) {
                            if (b.getId().equals(idBovino)) { bovinoEncontrado = b; break; }
                        }
                    }

                    if (bovinoEncontrado != null) {
                        bovinoEncontrado.getMisMedicamentos().add(medEncontrado);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar historial médico: " + e.getMessage());
        }
    }
    
    public static void eliminarMedicamentoCatalogo(String idMedicamento) {
        String sql = "DELETE FROM MedicamentoCatalogo WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, Integer.parseInt(idMedicamento));
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Error al eliminar medicamento: " + e.getMessage());
        }
    }
    
    public static ArrayList<Medicamento> cargarCatalogoMedicamentos() {
        ArrayList<Medicamento> catalogo = new ArrayList<>();
        String sql = "SELECT * FROM MedicamentoCatalogo";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                String nombre = rs.getString("nombre");
                String dosis = rs.getString("dosis");

                Medicamento med = new Medicamento(id, nombre, dosis);
                catalogo.add(med);
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar catálogo de medicamentos: " + e.getMessage());
        }
        return catalogo;
    }
}
