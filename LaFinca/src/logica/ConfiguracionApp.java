package logica;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/**
 * Centraliza las rutas de datos de la aplicación (~/.lafincadetei/)
 * para evitar dependencia del directorio de trabajo actual.
 */
public class ConfiguracionApp {

    private static Path directorioBase;

    public static synchronized Path getDirectorioBase() {
        if (directorioBase == null) {
            String override = System.getProperty("lafinca.home");
            if (override != null && !override.trim().isEmpty()) {
                directorioBase = Paths.get(override.trim());
            } else {
                directorioBase = Paths.get(System.getProperty("user.home"), ".lafincadetei");
            }
            inicializarDirectoriosYMigrarSiHaceFalta();
        }
        return directorioBase;
    }

    public static synchronized void resetDirectorioBase() {
        directorioBase = null;
    }

    public static Path getArchivoBaseDatos() {
        return getDirectorioBase().resolve("datos_finca.db");
    }

    public static String getUrlBaseDatos() {
        return "jdbc:sqlite:" + getArchivoBaseDatos().toAbsolutePath().toString();
    }

    public static Path getDirectorioImagenes() {
        return getDirectorioBase().resolve("images");
    }

    public static Path getDirectorioBackups() {
        return getDirectorioBase().resolve("backups");
    }

    private static void inicializarDirectoriosYMigrarSiHaceFalta() {
        try {
            Files.createDirectories(directorioBase);
            Path dirImagenes = directorioBase.resolve("images");
            Path dirBackups = directorioBase.resolve("backups");
            Files.createDirectories(dirImagenes);
            Files.createDirectories(dirBackups);

            // Migración transparente: si la BD no existe en ~/.lafincadetei/,
            // buscar una BD legacy en el directorio actual o en LaFinca/
            Path dbDestino = directorioBase.resolve("datos_finca.db");
            if (!Files.exists(dbDestino)) {
                Path[] candidatosDb = new Path[] {
                    Paths.get("datos_finca.db"),
                    Paths.get("LaFinca", "datos_finca.db")
                };
                for (Path candidato : candidatosDb) {
                    if (Files.isRegularFile(candidato)) {
                        Files.copy(candidato, dbDestino, StandardCopyOption.REPLACE_EXISTING);
                        System.out.println("Base de datos migrada automáticamente a: " + dbDestino);
                        break;
                    }
                }
            }

            // Migrar imágenes existentes si aún no están en ~/.lafincadetei/images
            Path[] candidatosImg = new Path[] {
                Paths.get("src", "images"),
                Paths.get("LaFinca", "src", "images")
            };
            for (Path carpetaLegacy : candidatosImg) {
                if (Files.isDirectory(carpetaLegacy)) {
                    try (Stream<Path> stream = Files.list(carpetaLegacy)) {
                        stream.filter(Files::isRegularFile).forEach(origen -> {
                            Path destino = dirImagenes.resolve(origen.getFileName());
                            if (!Files.exists(destino)) {
                                try {
                                    Files.copy(origen, destino);
                                } catch (IOException ignored) {
                                }
                            }
                        });
                    }
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error preparando directorios de datos: " + e.getMessage());
        }
    }

    /**
     * Resuelve la ruta de imagen de un bovino buscando primero en el directorio
     * centralizado de imágenes y luego como ruta legacy.
     */
    public static Path resolverRutaImagen(Bovino bovino) {
        if (bovino == null) {
            return null;
        }
        Path dirImg = getDirectorioImagenes();

        if (bovino.getUrlImagen() != null && !bovino.getUrlImagen().trim().isEmpty()) {
            String normalizada = bovino.getUrlImagen().replace("\\", "/");
            Path directa = Paths.get(normalizada);
            if (Files.isRegularFile(directa)) {
                return directa;
            }
            Path porNombre = dirImg.resolve(directa.getFileName());
            if (Files.isRegularFile(porNombre)) {
                return porNombre;
            }
        }

        if (bovino.getId() != null) {
            String base = "img_" + bovino.getId();
            String[] extensiones = {".jpg", ".jpeg", ".png"};
            for (String ext : extensiones) {
                Path enCentral = dirImg.resolve(base + ext);
                if (Files.isRegularFile(enCentral)) {
                    return enCentral;
                }
                Path enLegacy = Paths.get("src", "images", base + ext);
                if (Files.isRegularFile(enLegacy)) {
                    return enLegacy;
                }
            }
        }
        return null;
    }
}
