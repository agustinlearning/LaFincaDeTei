package logica;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Embarazo {
    private String id;
    private Toro padre;
    private LocalDate fechaEmbarazo;
    private LocalDate fechaParto;
    private Boolean finalizado;

    private static final int DIAS_GESTACION = 283;

    public Embarazo(LocalDate fechaEmbarazo) {
        this.fechaEmbarazo = fechaEmbarazo;
        this.finalizado = false; 
    }


    public LocalDate getFechaPartoEsperada() {
        if (fechaEmbarazo != null) {
            return fechaEmbarazo.plusDays(DIAS_GESTACION);
        }
        return null;
    }

    public String obtenerEstadoEmbarazo() {
        if (finalizado != null && finalizado) {
            return "Finalizado";
        }
        if (fechaEmbarazo == null) {
            return "N/A";
        }

        long diasTranscurridos = ChronoUnit.DAYS.between(fechaEmbarazo, LocalDate.now());
        int DIAS_GESTACION = 283;

        if (diasTranscurridos >= (DIAS_GESTACION + 2)) {
            return "¡PELIGRO ROJO! (" + diasTranscurridos + " días)";
        } else if (diasTranscurridos >= 270) {
            return "Pre-Parto (" + diasTranscurridos + " días)";
        } else if (diasTranscurridos >= 220) {
            return "Secado (" + diasTranscurridos + " días)";
        } else {
            return "En curso (" + diasTranscurridos + " días)";
        }
    }
    
    public void terminarEmbarazo(String nombre, LocalDate nacimiento) {
        this.setPadre(GestionFinca.getInstancia().buscarToroPorNombre(nombre));
        this.setFechaParto(nacimiento);
        this.setFinalizado(true);
    }

	public Toro getPadre() {
		return padre;
	}

	public void setPadre(Toro padre) {
		this.padre = padre;
	}

	public LocalDate getFechaEmbarazo() {
		return fechaEmbarazo;
	}

	public void setFechaEmbarazo(LocalDate fechaEmbarazo) {
		this.fechaEmbarazo = fechaEmbarazo;
	}

	public LocalDate getFechaParto() {
		return fechaParto;
	}

	public void setFechaParto(LocalDate fechaParto) {
		this.fechaParto = fechaParto;
	}

	public Boolean getFinalizado() {
		return finalizado;
	}

	public void setFinalizado(Boolean finalizado) {
		this.finalizado = finalizado;
	}

	public String getId() {
		return id;
	}	
	
	
}
