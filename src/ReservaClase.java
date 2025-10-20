/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author crvel
 */
package gestorreservasitca;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaClase extends Reserva {
    private String materia;

    public ReservaClase(int idReserva, LocalDate fecha, LocalTime hInicio, 
                        LocalTime hFin, Aula aula, String responsable, String materia) {
        super(idReserva, fecha, hInicio, hFin, aula, responsable);
        this.materia = materia;
    }

    @Override
    public String obtenerDetallesTipo() {
        return "Clase: " + materia;
    }

    @Override
    public void validar() throws ConflictoReservaException {
        super.validar(); 
        if (getAula().getTipo() == TipoAula.AUDITORIO) {
            throw new ConflictoReservaException("Las clases no pueden reservarse en un AUDITORIO.");
        }
    }
    
    public String getMateria() { return materia; }
    public void setMateria(String materia) { this.materia = materia; }
}