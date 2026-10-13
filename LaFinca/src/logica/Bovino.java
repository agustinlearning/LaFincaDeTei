package logica;

import java.time.LocalDate;
import java.util.ArrayList;

public abstract class Bovino {
	protected String id;
	protected String nombre;
	protected LocalDate fechaNac;
	protected String urlImagen;
	protected String raza;
	protected String procedencia;
	protected ArrayList<Medicamento> misMedicamentos;
	protected Boolean vivo = true;

	public Bovino(String id, String nombre, String urlImagen, LocalDate fechaNac, String raza, String procedencia) {
		this.id = id;
		this.nombre = nombre;
		this.urlImagen = urlImagen;
		this.fechaNac = fechaNac;
		this.raza = raza;
		this.procedencia = procedencia;
		this.misMedicamentos = new ArrayList<>();
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public LocalDate getFechaNac() {
		return fechaNac;
	}

	public void setFechaNac(LocalDate fechaNac) {
		this.fechaNac = fechaNac;
	}

	public String getRaza() {
		return raza;
	}

	public void setRaza(String raza) {
		this.raza = raza;
	}

	public String getProcedencia() {
		return procedencia;
	}

	public void setProcedencia(String procedencia) {
		this.procedencia = procedencia;
	}

	public Boolean getVivo() {
		return vivo;
	}

	public void setVivo(Boolean vivo) {
		this.vivo = vivo;
	}

	public void setId(String id) {this.id = id;}

	public String getId() {return id;}

	public String getUrlImagen() {
		return urlImagen;
	}
	
	public ArrayList<Medicamento> getMisMedicamentos() {
        return misMedicamentos;
    }

	public void setUrlImagen(String urlImagen) {
		this.urlImagen = urlImagen;
	}

}
