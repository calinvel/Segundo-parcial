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

public class Aula {
    private String idAula;
    private String nombre;
    private TipoAula tipo; 
    private int capacidad;

    public Aula(String idAula, String nombre, TipoAula tipo, int capacidad) {
        this.idAula = idAula;
        this.nombre = nombre;
        this.tipo = tipo;
        this.capacidad = capacidad;
    }

    public String getIdAula() {
        return idAula;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoAula getTipo() {
        return tipo;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return "Aula [ID=" + idAula + ", Nombre='" + nombre + "', Tipo=" + tipo + ", Capacidad=" + capacidad + "]";
    }
}