/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package logisticsfideexpress.dao.interfaz;

/**
 *
 * @author JETLI
 */
import java.util.List;
import logisticsfideexpress.dao.GenericDAO;
import logisticsfideexpress.modelo.Mantenimiento;
import logisticsfideexpress.modelo.enums.EstadoMantenimiento;

public interface IMantenimientoDAO extends GenericDAO<Mantenimiento> {

    List<Mantenimiento> buscarPorVehiculo(int idVehiculo);

    List<Mantenimiento> buscar(EstadoMantenimiento estado);

    /** Mantenimiento EN_CURSO de un vehículo (o null si no tiene). */
    Mantenimiento buscarEnCurso(int idVehiculo);
}