/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.modelo;

/**
 *
 * @author JETLI
 */
import java.time.LocalDate;
import logisticsfideexpress.modelo.enums.EstadoMantenimiento;
import logisticsfideexpress.modelo.enums.TipoMantenimiento;

/** Mantenimiento de un vehículo (preventivo o correctivo). */
public class Mantenimiento {

    private int id;
    private Vehiculo vehiculo;
    private TipoMantenimiento tipo;
    private String descripcion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private double costo;
    private EstadoMantenimiento estado = EstadoMantenimiento.EN_CURSO;

    public Mantenimiento(int id, Vehiculo vehiculo, TipoMantenimiento tipo, String descripcion,
            LocalDate fechaInicio, double costo) {
        this.id = id;
        this.vehiculo = vehiculo;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fechaInicio = fechaInicio;
        this.costo = costo;
    }

    public Mantenimiento(Vehiculo vehiculo, TipoMantenimiento tipo, String descripcion, LocalDate fechaInicio) {
        this(0, vehiculo, tipo, descripcion, fechaInicio, 0);
    }

    /** Cierra el mantenimiento con su fecha de fin y su costo final. */
    public void finalizar(LocalDate fin, double costoFinal) {
        this.fechaFin = fin;
        this.costo = costoFinal;
        this.estado = EstadoMantenimiento.FINALIZADO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public TipoMantenimiento getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public double getCosto() {
        return costo;
    }

    public EstadoMantenimiento getEstado() {
        return estado;
    }

    public void setEstado(EstadoMantenimiento estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return tipo + " - " + vehiculo.getPlaca();
    }
}