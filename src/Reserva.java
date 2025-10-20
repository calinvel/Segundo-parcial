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
import java.time.Duration; 

public abstract class Reserva implements Validable {
    private int idReserva;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Aula aula;
    private String responsable;
    private EstadoReserva estado;

    public Reserva(int idReserva, LocalDate fecha, LocalTime hInicio, LocalTime hFin, Aula aula, String responsable) {
        this.idReserva = idReserva;
        this.fecha = fecha;
        this.horaInicio = hInicio;
        this.horaFin = hFin;
        this.aula = aula;
        this.responsable = responsable;
        this.estado = EstadoReserva.ACTIVA;
    }

    public abstract String obtenerDetallesTipo();

    @Override
    public void validar() throws ConflictoReservaException {
        if (horaInicio.isAfter(horaFin) || horaInicio.equals(horaFin)) {
            throw new ConflictoReservaException("La hora de inicio debe ser anterior a la hora de fin.");
        }
    }
    
    public long calcularDuracionHoras() {
       
        return Duration.between(horaInicio, horaFin).toHours(); 
    }
    
   
    public int getIdReserva() { return idReserva; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public Aula getAula() { return aula; }
    public String getResponsable() { return responsable; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
  
}