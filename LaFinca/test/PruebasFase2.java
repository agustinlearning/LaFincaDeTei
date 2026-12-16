import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

import logica.Becerrito;
import logica.Embarazo;
import logica.GestionFinca;
import logica.GestorBaseDatos;
import logica.Medicamento;
import logica.Toro;
import logica.Vaca;

public class PruebasFase2 {

    private static int pasadas = 0;
    private static int fallidas = 0;

    private static void check(String nombre, boolean condicion) {
        if (condicion) {
            System.out.println("[OK]   " + nombre);
            pasadas++;
        } else {
            System.err.println("[FAIL] " + nombre);
            fallidas++;
        }
    }

    public static void main(String[] args) throws Exception {
        Path dbTemp = Files.createTempFile("finca_test_", ".db");
        dbTemp.toFile().deleteOnExit();
        String urlTest = "jdbc:sqlite:" + dbTemp.toAbsolutePath();

        GestorBaseDatos.setDatabaseUrl(urlTest);
        GestionFinca.resetInstancia();
        GestionFinca finca = GestionFinca.getInstancia();

        // --- C1, C2, C3, C6: Embarazos en misma fecha, idToro por ID, recarga padre e hijos ---
        Vaca v1 = Vaca.registrarNueva("VacaUno", "", LocalDate.of(2021, 3, 10), "Holstein", "Nacido en finca");
        Vaca v2 = Vaca.registrarNueva("VacaDos", "", LocalDate.of(2021, 4, 15), "Jersey", "Nacido en finca");
        Toro t1 = new Toro(null, "ToroRey", "", LocalDate.of(2020, 5, 20), "Brahman", "Comprado");

        check("Insertar vacas y toro", finca.agregarVaca(v1) && finca.agregarVaca(v2) && finca.agregarToro(t1));

        LocalDate mismaFecha = LocalDate.of(2026, 1, 10);
        check("Registrar embarazo v1", finca.registrarEmbarazo(v1, mismaFecha));
        check("Registrar embarazo v2 misma fecha", finca.registrarEmbarazo(v2, mismaFecha));
        check("C1: Embarazos reciben IDs distintos",
                v1.getUltimoEmbarazo().getId() != null
                && v2.getUltimoEmbarazo().getId() != null
                && !v1.getUltimoEmbarazo().getId().equals(v2.getUltimoEmbarazo().getId()));

        Becerrito hijo = finca.registrarParto(v1, t1, LocalDate.of(2026, 10, 20), "Ternerito", "Cruce");
        check("C6: Parto crea becerrito con madre y padre en memoria",
                hijo != null && hijo.getMadre() == v1 && hijo.getPadre() == t1
                && v1.getMisHijos().contains(hijo) && t1.getMisHijos().contains(hijo));

        // Simular reinicio de la app (recargar todo desde BD)
        GestionFinca.resetInstancia();
        GestionFinca fincaRecargada = GestionFinca.getInstancia();

        Vaca v1Rec = (Vaca) fincaRecargada.buscarBovinoPorId(v1.getId());
        Vaca v2Rec = (Vaca) fincaRecargada.buscarBovinoPorId(v2.getId());
        Toro t1Rec = (Toro) fincaRecargada.buscarBovinoPorId(t1.getId());
        Becerrito hijoRec = (Becerrito) fincaRecargada.buscarBovinoPorId(hijo.getId());

        check("C1: Finalizar embarazo de v1 NO finaliza el de v2 tras reiniciar",
                v1Rec != null && Boolean.TRUE.equals(v1Rec.getUltimoEmbarazo().getFinalizado())
                && v2Rec != null && !Boolean.TRUE.equals(v2Rec.getUltimoEmbarazo().getFinalizado()));

        check("C2/C3: Padre del embarazo se recupera tras reiniciar",
                v1Rec != null && v1Rec.getUltimoEmbarazo().getPadre() != null
                && t1.getId().equals(v1Rec.getUltimoEmbarazo().getPadre().getId()));

        check("C6: Madre, padre e hijos del becerrito persisten tras reiniciar",
                hijoRec != null && hijoRec.getMadre() == v1Rec && hijoRec.getPadre() == t1Rec
                && v1Rec.getMisHijos().contains(hijoRec) && t1Rec.getMisHijos().contains(hijoRec));

        // --- C4 y C5: Numero de becerrito persiste y se actualiza ---
        Becerrito bNum = new Becerrito(null, "Pinto", "", LocalDate.of(2026, 6, 1), "Gyr", "Nacido en finca");
        bNum.setNumero("A-77");
        check("C4: Insertar becerrito con numero", fincaRecargada.agregarBecerrito(bNum));

        bNum.setNumero("A-88");
        check("C5: Actualizar numero de becerrito en BD", GestorBaseDatos.actualizarBovino(bNum));

        GestionFinca.resetInstancia();
        GestionFinca fincaRec2 = GestionFinca.getInstancia();
        Becerrito bNumRec = (Becerrito) fincaRec2.buscarBovinoPorId(bNum.getId());
        check("C4/C5: Numero actualizado se recupera tras reiniciar",
                bNumRec != null && "A-88".equals(bNumRec.getNumero()));

        // --- C8: Fecha corrupta/nula en BD no tumba el arranque ---
        try (Connection conn = GestorBaseDatos.conectar(); Statement st = conn.createStatement()) {
            st.execute("INSERT INTO Bovino(tipo, nombre, urlImagen, fechaNac, raza, procedencia, vivo) "
                    + "VALUES('VACA', 'VacaFechaMala', '', 'no-es-fecha', 'Criolla', 'Comprado', 1)");
        }
        ArrayList<Vaca> vacasConMala = GestorBaseDatos.cargarVacas();
        Vaca vacaMala = vacasConMala.stream().filter(v -> "VacaFechaMala".equals(v.getNombre())).findFirst().orElse(null);
        check("C8: Fila con fecha corrupta no rompe la carga", vacaMala != null && vacaMala.getFechaNac() == null);

        // --- I7: Alertas de gestación ---
        Embarazo eCurso = new Embarazo(LocalDate.now().minusDays(100));
        Embarazo eSecado = new Embarazo(LocalDate.now().minusDays(230));
        Embarazo ePreParto = new Embarazo(LocalDate.now().minusDays(275));
        Embarazo ePeligro = new Embarazo(LocalDate.now().minusDays(290));
        Embarazo eFin = new Embarazo(LocalDate.now().minusDays(290));
        eFin.setFinalizado(true);
        check("I7: requiereAlerta() detecta Secado, Pre-Parto y Peligro, ignora En curso y Finalizado",
                !eCurso.requiereAlerta() && eSecado.requiereAlerta() && ePreParto.requiereAlerta()
                && ePeligro.requiereAlerta() && !eFin.requiereAlerta());

        // --- I11: Eliminar medicamento limpia HistorialMedico en BD y memoria ---
        Medicamento med = new Medicamento(null, "Ivermectina", "5 ml");
        check("I11: Agregar medicamento al catálogo", fincaRec2.agregarMedicamentoCatalogo(med));
        Vaca vTestMed = fincaRec2.getLasVacas().get(0);
        check("I11: Asignar medicamento a vaca", GestorBaseDatos.asignarMedicamentoBovino(vTestMed.getId(), med.getId()));
        vTestMed.getMisMedicamentos().add(med);

        check("I11: Eliminar medicamento del catálogo", fincaRec2.eliminarMedicamentoCatalogo(med));
        check("I11: Medicamento eliminado también del historial en memoria",
                vTestMed.getMisMedicamentos().stream().noneMatch(m -> med.getId().equals(m.getId())));

        // --- Fase 3: schema_version y copia de seguridad ---
        check("F3: schema_version actualizado a v3", GestorBaseDatos.getSchemaVersion() == 3);
        Path dirTempHome = Files.createTempDirectory("finca_home_test_");
        System.setProperty("lafinca.home", dirTempHome.toAbsolutePath().toString());
        logica.ConfiguracionApp.resetDirectorioBase();
        Path backupCreado = GestorBaseDatos.crearCopiaSeguridad();
        check("F3: Copia de seguridad creada correctamente", backupCreado != null && Files.isRegularFile(backupCreado));

        // --- C7: Si falla BD, no se agrega objeto con ID nulo a memoria ---
        int vacasAntes = fincaRec2.getLasVacas().size();
        GestorBaseDatos.setDatabaseUrl("jdbc:sqlite:/ruta/inexistente/no_existe/finca.db");
        Vaca vFallida = Vaca.registrarNueva("NoDebeEntrar", "", LocalDate.of(2023, 1, 1), "Jersey", "Comprado");
        boolean resFallo = fincaRec2.agregarVaca(vFallida);
        check("C7: Fallo de BD devuelve false y no ensucia memoria",
                !resFallo && fincaRec2.getLasVacas().size() == vacasAntes && vFallida.getId() == null);

        System.out.println("\nResumen: " + pasadas + " pasadas, " + fallidas + " fallidas.");
        if (fallidas > 0) {
            System.exit(1);
        }
    }
}
