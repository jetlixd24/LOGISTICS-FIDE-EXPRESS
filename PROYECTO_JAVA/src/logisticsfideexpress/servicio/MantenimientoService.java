/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.servicio;

/**
 *
 * @author JETLI
 */
import java.time.LocalDate;
import java.util.List;
import logisticsfideexpress.dao.interfaz.IMantenimientoDAO;
import logisticsfideexpress.dao.interfaz.IVehiculoDAO;
import logisticsfideexpress.excepciones.OperacionNoPermitidaException;
import logisticsfideexpress.excepciones.RegistroNoEncontradoException;
import logisticsfideexpress.excepciones.ValidacionException;
import logisticsfideexpress.modelo.Mantenimiento;
import logisticsfideexpress.modelo.Vehiculo;
import logisticsfideexpress.modelo.enums.EstadoMantenimiento;
import logisticsfideexpress.modelo.enums.EstadoVehiculo;
import logisticsfideexpress.modelo.enums.TipoMantenimiento;
import logisticsfideexpress.util.Sesion;
import logisticsfideexpress.util.Validador;

/**
 * Mantenimiento de vehículos. Al iniciar, el vehículo pasa a MANTENIMIENTO; al
 * finalizar, vuelve a DISPONIBLE. Solo administrador.
 */
public class MantenimientoService {

    private final IMantenimientoDAO repo;
    private final IVehiculoDAO vehiculos;

    public MantenimientoService(IMantenimientoDAO repo, IVehiculoDAO vehiculos) {
        this.repo = repo;
        this.vehiculos = vehiculos;
    }

    /** Inicia un mantenimiento. fechaInicio en AAAA-MM-DD; si va vacía se usa hoy. */
    public Mantenimiento registrar(int idVehiculo, TipoMantenimiento tipo, String descripcion, String fechaInicio)
            throws ValidacionException, RegistroNoEncontradoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        Vehiculo v = vehiculos.buscarPorId(idVehiculo);
        if (v == null) {
            throw new RegistroNoEncontradoException("El vehiculo seleccionado no existe.");
        }
        if (tipo == null) {
            throw new ValidacionException("Debe indicar el tipo de mantenimiento.");
        }
        Validador.noVacio(descripcion, "Descripcion");
        LocalDate inicio = Validador.esVacio(fechaInicio) ? LocalDate.now()
                : Validador.aFecha(fechaInicio, "Fecha de inicio");
        if (v.getEstado() == EstadoVehiculo.EN_SERVICIO) {
            throw new OperacionNoPermitidaException("El vehiculo esta en servicio; espere a que termine el viaje.");
        }
        if (v.getEstado() == EstadoVehiculo.INACTIVO) {
            throw new OperacionNoPermitidaException("No se puede dar mantenimiento a un vehiculo inactivo.");
        }
        if (repo.buscarEnCurso(idVehiculo) != null) {
            throw new OperacionNoPermitidaException("El vehiculo ya tiene un mantenimiento en curso.");
        }
        Mantenimiento m = new Mantenimiento(v, tipo, descripcion.trim(), inicio);
        repo.guardar(m);
        v.setEstado(EstadoVehiculo.MANTENIMIENTO);
        vehiculos.actualizar(v);
        return m;
    }

    /** Cierra el mantenimiento: costo final y fecha de fin (vacía = hoy). El vehículo queda DISPONIBLE. */
    public void finalizar(int idMantenimiento, String costo, String fechaFin)
            throws ValidacionException, RegistroNoEncontradoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        Mantenimiento m = repo.buscarPorId(idMantenimiento);
        if (m == null) {
            throw new RegistroNoEncontradoException("No existe el mantenimiento solicitado.");
        }
        if (m.getEstado() != EstadoMantenimiento.EN_CURSO) {
            throw new OperacionNoPermitidaException("El mantenimiento ya esta finalizado.");
        }
        double importe = Validador.numeroNoNegativo(costo, "Costo");
        LocalDate fin = Validador.esVacio(fechaFin) ? LocalDate.now() : Validador.aFecha(fechaFin, "Fecha de fin");
        if (fin.isBefore(m.getFechaInicio())) {
            throw new ValidacionException("La fecha de fin no puede ser anterior a la de inicio.");
        }
        m.finalizar(fin, importe);
        repo.actualizar(m);
        Vehiculo v = m.getVehiculo();
        if (v.getEstado() == EstadoVehiculo.MANTENIMIENTO) {
            v.setEstado(EstadoVehiculo.DISPONIBLE);
            vehiculos.actualizar(v);
        }
    }

    public List<Mantenimiento> listar() throws OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        return repo.listar();
    }

    // Sobrecarga: filtro por estado
    public List<Mantenimiento> listar(EstadoMantenimiento estado) throws OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        return repo.buscar(estado);
    }

    // Sobrecarga: historial de un vehículo
    public List<Mantenimiento> listarPorVehiculo(int idVehiculo)
            throws RegistroNoEncontradoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        if (vehiculos.buscarPorId(idVehiculo) == null) {
            throw new RegistroNoEncontradoException("No existe el vehiculo solicitado.");
        }
        return repo.buscarPorVehiculo(idVehiculo);
    }
}