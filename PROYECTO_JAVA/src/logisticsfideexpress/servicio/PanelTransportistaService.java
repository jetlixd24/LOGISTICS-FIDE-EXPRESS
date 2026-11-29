/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.servicio;

/**
 *
 * @author JETLI
 */
import java.util.ArrayList;
import java.util.List;
import logisticsfideexpress.dao.interfaz.IFacturaDAO;
import logisticsfideexpress.dao.interfaz.ILiquidacionDAO;
import logisticsfideexpress.dao.interfaz.IPagoDAO;
import logisticsfideexpress.dao.interfaz.IServicioDAO;
import logisticsfideexpress.dao.interfaz.ITransportistaDAO;
import logisticsfideexpress.dao.interfaz.IVehiculoDAO;
import logisticsfideexpress.excepciones.OperacionNoPermitidaException;
import logisticsfideexpress.excepciones.ValidacionException;
import logisticsfideexpress.modelo.AsignacionViaje;
import logisticsfideexpress.modelo.Factura;
import logisticsfideexpress.modelo.Liquidacion;
import logisticsfideexpress.modelo.Pago;
import logisticsfideexpress.modelo.ServicioTransporte;
import logisticsfideexpress.modelo.Transportista;
import logisticsfideexpress.modelo.Vehiculo;
import logisticsfideexpress.modelo.VehiculoAfiliado;
import logisticsfideexpress.util.Constantes;
import logisticsfideexpress.util.SeguridadUtil;
import logisticsfideexpress.util.Sesion;
import logisticsfideexpress.util.Validador;
import logisticsfideexpress.util.ValidadorDocumento;

/** RF41-RF50: operaciones del propio transportista. Cada uno solo ve lo suyo. */
public class PanelTransportistaService {

    private final ITransportistaDAO transportistas;
    private final IVehiculoDAO vehiculos;
    private final IServicioDAO servicios;
    private final ILiquidacionDAO liquidaciones;
    private final IFacturaDAO facturas;
    private final IPagoDAO pagos;

    public PanelTransportistaService(ITransportistaDAO transportistas, IVehiculoDAO vehiculos,
            IServicioDAO servicios, ILiquidacionDAO liquidaciones, IFacturaDAO facturas, IPagoDAO pagos) {
        this.transportistas = transportistas;
        this.vehiculos = vehiculos;
        this.servicios = servicios;
        this.liquidaciones = liquidaciones;
        this.facturas = facturas;
        this.pagos = pagos;
    }

    private int miId() throws OperacionNoPermitidaException {
        Sesion.exigirTransportista();
        return Sesion.getUsuario().getId();
    }

    public Transportista obtenerMisDatos() throws OperacionNoPermitidaException {
        return transportistas.buscarPorId(miId());
    }

    /** El transportista cambia su telefono y, opcionalmente, su contrasena. */
    public void actualizarMisDatos(String telefono, String nuevaClave)
            throws ValidacionException, OperacionNoPermitidaException {
        int id = miId();
        ValidadorDocumento.telefono(telefono, "Telefono");
        Transportista t = transportistas.buscarPorId(id);
        t.setTelefono(telefono.trim());
        if (!Validador.esVacio(nuevaClave)) {
            Validador.longitudMinima(nuevaClave, Constantes.CLAVE_MINIMA, "Contrasena");
            t.setClaveHash(SeguridadUtil.hash(nuevaClave));
        }
        transportistas.actualizar(t);
    }

    public List<Vehiculo> misVehiculos() throws OperacionNoPermitidaException {
        return vehiculos.buscarPorTransportista(miId());
    }

    /** Asignaciones de viaje hechas con vehiculos afiliados a este transportista. */
    public List<AsignacionViaje> misViajes() throws OperacionNoPermitidaException {
        int id = miId();
        List<AsignacionViaje> mios = new ArrayList<>();
        for (AsignacionViaje a : servicios.listarAsignaciones()) {
            if (esMio(a, id)) {
                mios.add(a);
            }
        }
        return mios;
    }

    /** Liquidaciones de los servicios transportados con sus vehiculos. */
    public List<Liquidacion> misLiquidaciones() throws OperacionNoPermitidaException {
        int id = miId();
        List<Liquidacion> mias = new ArrayList<>();
        for (Liquidacion l : liquidaciones.listar()) {
            ServicioTransporte s = l.getServicio();
            for (AsignacionViaje a : s.getAsignaciones()) {
                if (esMio(a, id)) {
                    mias.add(l);
                    break;
                }
            }
        }
        return mias;
    }

    /** Facturas de compra emitidas a nombre del transportista (lo que la empresa le debe pagar). */
    public List<Factura> misFacturas() throws OperacionNoPermitidaException {
        return facturas.buscarPorTercero(Factura.TERCERO_TRANSPORTISTA, miId());
    }

    public List<Pago> misPagos() throws OperacionNoPermitidaException {
        return pagos.buscarPorTercero(Factura.TERCERO_TRANSPORTISTA, miId());
    }

    private boolean esMio(AsignacionViaje a, int idTransportista) {
        return a.getVehiculo() instanceof VehiculoAfiliado va
                && va.getTransportista().getId() == idTransportista;
    }
}