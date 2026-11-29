/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.servicio;

/**
 *
 * @author JETLI
 */
import logisticsfideexpress.dao.ClienteDAO;
import logisticsfideexpress.dao.ConductorDAO;
import logisticsfideexpress.dao.CostoDAO;
import logisticsfideexpress.dao.FacturaDAO;
import logisticsfideexpress.dao.interfaz.IProductoDAO;
import logisticsfideexpress.dao.interfaz.IPagoDAO;
import logisticsfideexpress.dao.interfaz.IFacturaDAO;
import logisticsfideexpress.dao.interfaz.ILiquidacionDAO;
import logisticsfideexpress.dao.interfaz.ICostoDAO;
import logisticsfideexpress.dao.interfaz.ISeguimientoDAO;
import logisticsfideexpress.dao.LiquidacionDAO;
import logisticsfideexpress.dao.PagoDAO;
import logisticsfideexpress.dao.ProductoDAO;
import logisticsfideexpress.dao.ProveedorDAO;
import logisticsfideexpress.dao.SeguimientoDAO;
import logisticsfideexpress.dao.ServicioDAO;
import logisticsfideexpress.dao.TransportistaDAO;
import logisticsfideexpress.dao.UsuarioDAO;
import logisticsfideexpress.dao.VehiculoDAO;
import logisticsfideexpress.dao.interfaz.IClienteDAO;
import logisticsfideexpress.dao.interfaz.IConductorDAO;
import logisticsfideexpress.dao.interfaz.IProveedorDAO;
import logisticsfideexpress.dao.interfaz.IServicioDAO;
import logisticsfideexpress.dao.interfaz.ITransportistaDAO;
import logisticsfideexpress.dao.interfaz.IUsuarioDAO;
import logisticsfideexpress.dao.interfaz.IVehiculoDAO;
import logisticsfideexpress.dao.interfaz.IMantenimientoDAO;
import logisticsfideexpress.dao.MantenimientoDAO;
import logisticsfideexpress.servicio.MantenimientoService;
import logisticsfideexpress.integracion.ConsultaDocumentoService;
import logisticsfideexpress.integracion.ApiDocumentoClient;

/**
 * Fachada principal: crea todos los repositorios (cargan sus archivos de data/)
 * y todos los gestores. Main y las ventanas solo hablan con esta clase. El
 * orden de creacion importa: cada repositorio necesita los que referencia.
 */
public class ServiceFactory {

    private final UsuarioService usuarios;
    private final ClienteService clientes;
    private final TransportistaService transportistas;
    private final VehiculoService vehiculos;
    private final ConductorService conductores;
    private final AlmacenService almacen;
    private final ServicioService servicios;
    private final SeguimientoService seguimiento;
    private final CostoService costos;
    private final LiquidacionService liquidaciones;
    private final FacturacionService facturacion;
    private final ReporteService reportes;
    private final ProveedorService proveedores;                       // junto a los otros campos
    private final MantenimientoService mantenimientos;   // junto a los otros campos
    private final ConsultaDocumentoService consultaDocumento;   // junto a los otros campos
    private final PanelTransportistaService panelTransportista;

    public ServiceFactory() {
        // --- semana 10: usuarios, flota y conductores
        IUsuarioDAO usuarioRepo = new UsuarioDAO();
        IClienteDAO clienteRepo = new ClienteDAO(usuarioRepo);
        ITransportistaDAO transportistaRepo = new TransportistaDAO(usuarioRepo);
        IVehiculoDAO vehiculoRepo = new VehiculoDAO(transportistaRepo);
        IConductorDAO conductorRepo = new ConductorDAO(vehiculoRepo);

        // --- semana 12: almacen, servicios y seguimiento
        IProveedorDAO proveedorRepo = new ProveedorDAO();
        IProductoDAO productoRepo = new ProductoDAO(proveedorRepo);
        IServicioDAO servicioRepo = new ServicioDAO(clienteRepo, vehiculoRepo, conductorRepo);
        ISeguimientoDAO seguimientoRepo = new SeguimientoDAO(servicioRepo);
  // súbela si estaba más abajo
        // --- semana 13: costos, liquidaciones, facturas y pagos
      ICostoDAO costoRepo = new CostoDAO(servicioRepo, usuarioRepo);
        ILiquidacionDAO liquidacionRepo = new LiquidacionDAO(servicioRepo);
        IFacturaDAO facturaRepo = new FacturaDAO();
        IPagoDAO pagoRepo = new PagoDAO(facturaRepo);
        IMantenimientoDAO mantenimientoRepo = new MantenimientoDAO(vehiculoRepo);

        this.consultaDocumento = new ApiDocumentoClient();
        this.mantenimientos = new MantenimientoService(mantenimientoRepo, vehiculoRepo);
        this.clientes = new ClienteService(clienteRepo, usuarioRepo);
        this.usuarios = new UsuarioService(usuarioRepo, clientes);
        this.transportistas = new TransportistaService(transportistaRepo, usuarioRepo);
        this.vehiculos = new VehiculoService(vehiculoRepo, transportistaRepo, mantenimientoRepo);
        this.conductores = new ConductorService(conductorRepo, vehiculoRepo);
        this.almacen = new AlmacenService(productoRepo, proveedorRepo);
        this.servicios = new ServicioService(servicioRepo, clienteRepo, vehiculoRepo, conductorRepo, seguimientoRepo);
        this.seguimiento = new SeguimientoService(seguimientoRepo, servicioRepo, vehiculoRepo, conductorRepo);
        this.costos = new CostoService(costoRepo, servicioRepo);
        this.liquidaciones = new LiquidacionService(liquidacionRepo, servicioRepo, costoRepo);
        this.facturacion = new FacturacionService(facturaRepo, pagoRepo, servicioRepo, clienteRepo,
                proveedorRepo, transportistaRepo);
        this.reportes = new ReporteService(servicioRepo, vehiculoRepo, productoRepo, costoRepo,
                liquidacionRepo, facturaRepo);
        this.proveedores = new ProveedorService(proveedorRepo);          // en el constructor, antes de usuarios.asegurar...
        this.panelTransportista = new PanelTransportistaService(transportistaRepo, vehiculoRepo,
        servicioRepo, liquidacionRepo, facturaRepo, pagoRepo);
        usuarios.asegurarAdministradorInicial();
    }

    public UsuarioService getUsuarios() {
        return usuarios;
    }

    public ClienteService getClientes() {
        return clientes;
    }

    public TransportistaService getTransportistas() {
        return transportistas;
    }

    public VehiculoService getVehiculos() {
        return vehiculos;
    }

    public ConductorService getConductores() {
        return conductores;
    }

    public AlmacenService getAlmacen() {
        return almacen;
    }

    public ServicioService getServicios() {
        return servicios;
    }

    public SeguimientoService getSeguimiento() {
        return seguimiento;
    }

    public CostoService getCostos() {
        return costos;
    }

    public LiquidacionService getLiquidaciones() {
        return liquidaciones;
    }

    public FacturacionService getFacturacion() {
        return facturacion;
    }

    public ReporteService getReportes() {
        return reportes;
    }

    public ProveedorService getProveedores() {
        return proveedores;
    } // junto a los otros getters

    public MantenimientoService getMantenimientos() {
        return mantenimientos;
    }

    public ConsultaDocumentoService getConsultaDocumento() {
        return consultaDocumento;
    }

    public PanelTransportistaService getPanelTransportista() {
        return panelTransportista;
    } // con los getters
}
