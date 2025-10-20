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

public class ReservaEvento extends Reserva {
    private TipoEvento tipoEvento;

    public ReservaEvento(int idReserva, LocalDate fecha, LocalTime hInicio, 
                         LocalTime hFin, Aula aula, String responsable, TipoEvento tipoEvento) {
        super(idReserva, fecha, hInicio, hFin, aula, responsable);
        this.tipoEvento = tipoEvento;
    }

    @Override
    public String obtenerDetallesTipo() {
        return "Evento: " + tipoEvento;
    }

    @Override
    public void validar() throws ConflictoReservaException {
        super.validar();
        if (tipoEvento == TipoEvento.CONFERENCIA && getAula().getTipo() == TipoAula.LABORATORIO) {
             throw new ConflictoReservaException("Una CONFERENCIA no puede realizarse en un LABORATORIO.");
        }
    }

    public TipoEvento getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(TipoEvento tipoEvento) { this.tipoEvento = tipoEvento; }
}