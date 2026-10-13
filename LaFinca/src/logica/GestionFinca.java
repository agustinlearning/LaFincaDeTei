package logica;

import java.util.ArrayList;

public class GestionFinca {
	private ArrayList<Toro> losToros;
	private ArrayList<Vaca> lasVacas;
	private ArrayList<Becerrito> losBecerritos;
	private ArrayList<Medicamento> catalogoMedicamentos;
	public static GestionFinca finca = null;
	public static int idBovino=1;
	
	public GestionFinca() {
        losToros = new ArrayList<>();
        lasVacas = new ArrayList<>();
        losBecerritos = new ArrayList<>();
        catalogoMedicamentos = new ArrayList<>();

        GestorBaseDatos.inicializarEstructura();
        catalogoMedicamentos = GestorBaseDatos.cargarCatalogoMedicamentos();

        lasVacas = GestorBaseDatos.cargarVacas();
        losToros = GestorBaseDatos.cargarToros();
        losBecerritos = GestorBaseDatos.cargarBecerritos();
        GestorBaseDatos.cargarEmbarazos(lasVacas); 
        GestorBaseDatos.cargarHistorialMedico(this);
        idBovino = lasVacas.size() + losToros.size() + losBecerritos.size() + 1;
    }
	
	public void agregarVaca(Vaca V1)
	{
		GestorBaseDatos.insertarVaca(V1);
		lasVacas.add(V1);
	}
	
	public void agregarToro(Toro T1)
	{
		GestorBaseDatos.insertarToro(T1);
		losToros.add(T1);
	}
	public void agregarBecerrito(Becerrito B1)
	{
		GestorBaseDatos.insertarBecerrito(B1);
		losBecerritos.add(B1);
	}
	
	public static GestionFinca getInstancia()
	{
		if(finca == null)
		{
			finca = new GestionFinca();
		}
		return finca;
	}
	
	public Bovino buscarBovinoPorId(String id) {
	    for (Vaca vaca : lasVacas) if (vaca.getId().equals(id)) return vaca;
	    for (Toro toro : losToros) if (toro.getId().equals(id)) return toro;
	    for (Becerrito becerro : losBecerritos) if (becerro.getId().equals(id)) return becerro;
	    return null;
	}

	public void eliminarBovino(Bovino bovino) {
	    if (bovino instanceof Vaca) lasVacas.remove(bovino);
	    else if (bovino instanceof Toro) losToros.remove(bovino);
	    else if (bovino instanceof Becerrito) losBecerritos.remove(bovino);
	    GestorBaseDatos.eliminarBovino(bovino.getId());
	}
	
	public void eliminarMedicamentoCatalogo(logica.Medicamento med) {
        catalogoMedicamentos.remove(med);
        GestorBaseDatos.eliminarMedicamentoCatalogo(med.getId());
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
		for (Toro toro : losToros) if (toro.getNombre().equalsIgnoreCase(nombre)) return toro;
		return null;
	}
	
	public ArrayList<Medicamento> getCatalogoMedicamentos() {
        return catalogoMedicamentos;
    }
    
    public void agregarMedicamentoCatalogo(Medicamento m) {
        catalogoMedicamentos.add(m);
    }
	
}
