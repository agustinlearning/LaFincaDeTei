package logica;

import java.sql.*;
import java.time.LocalDate;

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

        

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlBovino);
            stmt.execute(sqlEmbarazo);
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
    
    public static void actualizarBovino(Bovino bovino) {
        long idNumerico = Long.parseLong(bovino.getId().replace("B-", ""));
        
        String sql = "UPDATE Bovino SET nombre = ?, fechaNac = ?, raza = ?, procedencia = ?, numero = ? WHERE id = ?";

        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bovino.getNombre());
            pstmt.setString(2, bovino.getFechaNac().toString());
            pstmt.setString(3, bovino.getRaza());
            pstmt.setString(4, bovino.getProcedencia());

            if (bovino instanceof logica.Becerrito) {
                pstmt.setString(5, ((logica.Becerrito) bovino).getNumero());
            } else {
                pstmt.setString(5, null);
            }

            pstmt.setLong(6, idNumerico);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Error al actualizar el bovino: " + e.getMessage());
        }
    }
    
    public static void eliminarBovino(String idBovino) {
        long idNumerico = Long.parseLong(idBovino.replace("B-", ""));
        String sql = "DELETE FROM Bovino WHERE id = ?";

        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idNumerico);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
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
}
