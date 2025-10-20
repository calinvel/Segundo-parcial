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

public class ReservaPractica extends Reserva {
    private int numEstudiantes;

    public ReservaPractica(int idReserva, LocalDate fecha, LocalTime hInicio, 
                           LocalTime hFin, Aula aula, String responsable, int numEstudiantes) {
        super(idReserva, fecha, hInicio, hFin, aula, responsable);
        this.numEstudiantes = numEstudiantes;
    }

    @Override
    public String obtenerDetallesTipo() {
        return "Práctica - Estudiantes: " + numEstudiantes;
    }

    @Override
    public void validar() throws ConflictoReservaException {
        super.validar();
        if (getAula().getTipo() != TipoAula.LABORATORIO) {
            throw new ConflictoReservaException("Las prácticas solo pueden ser en un LABORATORIO.");
        }
        if (numEstudiantes > getAula().getCapacidad()) {
            throw new ConflictoReservaException("El número de estudiantes (" + numEstudiantes + 
                                               ") excede la capacidad del aula (" + getAula().getCapacidad() + ").");
        }
    }

    public int getNumEstudiantes() { return numEstudiantes; }
    public void setNumEstudiantes(int numEstudiantes) { this.numEstudiantes = numEstudiantes; }
}