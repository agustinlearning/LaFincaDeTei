package logica;

import java.time.LocalDate;
import java.util.ArrayList;

public class GestionFinca {
	private ArrayList<Toro> losToros;
	private ArrayList<Vaca> lasVacas;
	private ArrayList<Becerrito> losBecerritos;
	private ArrayList<Medicamento> catalogoMedicamentos;
	private static GestionFinca finca = null;
	public static int idBovino = 1;

	public GestionFinca() {
		losToros = new ArrayList<>();
		lasVacas = new ArrayList<>();
		losBecerritos = new ArrayList<>();
		catalogoMedicamentos = new ArrayList<>();

		GestorBaseDatos.inicializarEstructura();
		catalogoMedicamentos = GestorBaseDatos.cargarCatalogoMedicamentos();

		lasVacas = GestorBaseDatos.cargarVacas();
		losToros = GestorBaseDatos.cargarToros();
		losBecerritos = GestorBaseDatos.cargarBecerritos(lasVacas, losToros);
		GestorBaseDatos.cargarEmbarazos(lasVacas, losToros);
		GestorBaseDatos.cargarHistorialMedico(this);
		idBovino = lasVacas.size() + losToros.size() + losBecerritos.size() + 1;
	}

	public boolean agregarVaca(Vaca v1) {
		if (v1 == null) {
			return false;
		}
		if (GestorBaseDatos.insertarVaca(v1) && v1.getId() != null) {
			lasVacas.add(v1);
			return true;
		}
		return false;
	}

	public boolean agregarToro(Toro t1) {
		if (t1 == null) {
			return false;
		}
		if (GestorBaseDatos.insertarToro(t1) && t1.getId() != null) {
			losToros.add(t1);
			return true;
		}
		return false;
	}

	public boolean agregarBecerrito(Becerrito b1) {
		if (b1 == null) {
			return false;
		}
		if (GestorBaseDatos.insertarBecerrito(b1) && b1.getId() != null) {
			losBecerritos.add(b1);
			return true;
		}
		return false;
	}

	public boolean registrarEmbarazo(Vaca vaca, LocalDate fechaEmbarazo) {
		if (vaca == null || fechaEmbarazo == null) {
			return false;
		}
		Embarazo nuevoEmbarazo = new Embarazo(fechaEmbarazo);
		if (GestorBaseDatos.insertarEmbarazo(nuevoEmbarazo, vaca.getId())) {
			vaca.getMisEmbarazos().add(nuevoEmbarazo);
			return true;
		}
		return false;
	}

	public Becerrito registrarParto(Vaca madre, Toro padre, LocalDate fechaParto, String nombreBecerro, String razaBecerro) {
		if (madre == null || fechaParto == null) {
			return null;
		}
		Embarazo embarazo = madre.getUltimoEmbarazo();
		if (embarazo == null || Boolean.TRUE.equals(embarazo.getFinalizado())) {
			return null;
		}

		embarazo.terminarEmbarazo(padre, fechaParto);
		String idToro = (padre != null) ? padre.getId() : null;
		if (!GestorBaseDatos.actualizarEmbarazoParto(embarazo, idToro)) {
			// Revertir estado en memoria si falló BD
			embarazo.setPadre(null);
			embarazo.setFechaParto(null);
			embarazo.setFinalizado(false);
			return null;
		}

		Becerrito nuevoBecerro = new Becerrito(null, nombreBecerro, "", fechaParto, razaBecerro, "Nacido en finca");
		nuevoBecerro.setMadre(madre);
		nuevoBecerro.setPadre(padre);

		if (agregarBecerrito(nuevoBecerro)) {
			madre.getMisHijos().add(nuevoBecerro);
			if (padre != null) {
				padre.getMisHijos().add(nuevoBecerro);
			}
			return nuevoBecerro;
		}
		return null;
	}

	public static synchronized GestionFinca getInstancia() {
		if (finca == null) {
			finca = new GestionFinca();
		}
		return finca;
	}

	public static synchronized void resetInstancia() {
		finca = null;
	}

	public Bovino buscarBovinoPorId(String id) {
		if (id == null) {
			return null;
		}
		for (Vaca vaca : lasVacas) if (id.equals(vaca.getId())) return vaca;
		for (Toro toro : losToros) if (id.equals(toro.getId())) return toro;
		for (Becerrito becerro : losBecerritos) if (id.equals(becerro.getId())) return becerro;
		return null;
	}

	public boolean eliminarBovino(Bovino bovino) {
		if (bovino == null || bovino.getId() == null) {
			return false;
		}
		if (!GestorBaseDatos.eliminarBovino(bovino.getId())) {
			return false;
		}
		if (bovino instanceof Vaca) lasVacas.remove(bovino);
		else if (bovino instanceof Toro) losToros.remove(bovino);
		else if (bovino instanceof Becerrito) losBecerritos.remove(bovino);
		return true;
	}

	public boolean eliminarMedicamentoCatalogo(Medicamento med) {
		if (med == null || med.getId() == null) {
			return false;
		}
		if (!GestorBaseDatos.eliminarMedicamentoCatalogo(med.getId())) {
			return false;
		}
		catalogoMedicamentos.remove(med);
		for (Vaca v : lasVacas) v.getMisMedicamentos().removeIf(m -> med.getId().equals(m.getId()));
		for (Toro t : losToros) t.getMisMedicamentos().removeIf(m -> med.getId().equals(m.getId()));
		for (Becerrito b : losBecerritos) b.getMisMedicamentos().removeIf(m -> med.getId().equals(m.getId()));
		return true;
	}

	public ArrayList<Toro> getLosToros() {
		return losToros;
	}

	public void setLosToros(ArrayList<Toro> losToros) {
		this.losToros = losToros;
	}

	public ArrayList<Vaca> getLasVacas() {
		return lasVacas;
	}

	public void setLasVacas(ArrayList<Vaca> lasVacas) {
		this.lasVacas = lasVacas;
	}

	public ArrayList<Becerrito> getLosBecerritos() {
		return losBecerritos;
	}

	public void setLosBecerritos(ArrayList<Becerrito> losBecerritos) {
		this.losBecerritos = losBecerritos;
	}

	public static int getIdBovino() {
		return idBovino;
	}

	public Toro buscarToroPorNombre(String nombre) {
		if (nombre == null) {
			return null;
		}
		for (Toro toro : losToros) if (toro.getNombre() != null && toro.getNombre().equalsIgnoreCase(nombre)) return toro;
		return null;
	}

	public ArrayList<Medicamento> getCatalogoMedicamentos() {
		return catalogoMedicamentos;
	}

	public boolean agregarMedicamentoCatalogo(Medicamento m) {
		if (m == null) {
			return false;
		}
		if (m.getId() == null || m.getId().trim().isEmpty()) {
			if (!GestorBaseDatos.insertarMedicamentoCatalogo(m)) {
				return false;
			}
		}
		catalogoMedicamentos.add(m);
		return true;
	}
}
