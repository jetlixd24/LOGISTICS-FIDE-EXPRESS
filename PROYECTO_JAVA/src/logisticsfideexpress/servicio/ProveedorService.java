/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.servicio;

/**
 *
 * @author JETLI
 */
import java.util.List;
import logisticsfideexpress.dao.interfaz.IProveedorDAO;
import logisticsfideexpress.excepciones.OperacionNoPermitidaException;
import logisticsfideexpress.excepciones.RegistroDuplicadoException;
import logisticsfideexpress.excepciones.RegistroNoEncontradoException;
import logisticsfideexpress.excepciones.ValidacionException;
import logisticsfideexpress.modelo.Proveedor;
import logisticsfideexpress.modelo.enums.EstadoProveedor;
import logisticsfideexpress.util.Sesion;
import logisticsfideexpress.util.Validador;
import logisticsfideexpress.util.ValidadorDocumento;

/** RF35: gestion completa de proveedores. Solo administrador. */
public class ProveedorService {

    private final IProveedorDAO repo;

    public ProveedorService(IProveedorDAO repo) {
        this.repo = repo;
    }

    public Proveedor registrar(String ruc, String razonSocial, String telefono)
            throws ValidacionException, RegistroDuplicadoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        validar(ruc, razonSocial, telefono);
        if (repo.buscarPorRuc(ruc.trim()) != null) {
            throw new RegistroDuplicadoException("El RUC del proveedor ya esta registrado.");
        }
        Proveedor p = new Proveedor(ruc.trim(), razonSocial.trim(), telefono.trim());
        repo.guardar(p);
        return p;
    }

    public List<Proveedor> listar() throws OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        return repo.listar();
    }

    // Sobrecarga: filtro por texto (razon social o RUC)
    public List<Proveedor> listar(String texto) throws OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        return repo.buscar(texto);
    }

    public void modificar(int id, String ruc, String razonSocial, String telefono)
            throws ValidacionException, RegistroDuplicadoException,
            RegistroNoEncontradoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        Proveedor p = requerir(id);
        validar(ruc, razonSocial, telefono);
        Proveedor otro = repo.buscarPorRuc(ruc.trim());
        if (otro != null && otro.getId() != id) {
            throw new RegistroDuplicadoException("El RUC del proveedor ya esta registrado.");
        }
        p.setRuc(ruc.trim());
        p.setRazonSocial(razonSocial.trim());
        p.setTelefono(telefono.trim());
        repo.actualizar(p);
    }

    /** Elimina; si tiene productos o facturas asociados, aplica baja logica. true = borrado real. */
    public boolean eliminar(int id) throws RegistroNoEncontradoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        requerir(id);
        if (repo.eliminar(id)) {
            return true;
        }
        repo.darDeBaja(id);
        return false;
    }

    public void activar(int id) throws RegistroNoEncontradoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        Proveedor p = requerir(id);
        p.setEstado(EstadoProveedor.ACTIVO);
        repo.actualizar(p);
    }

    private Proveedor requerir(int id) throws RegistroNoEncontradoException {
        Proveedor p = repo.buscarPorId(id);
        if (p == null) {
            throw new RegistroNoEncontradoException("No existe el proveedor solicitado.");
        }
        return p;
    }

    private void validar(String ruc, String razonSocial, String telefono) throws ValidacionException {
        ValidadorDocumento.ruc(ruc, "RUC");
        Validador.noVacio(razonSocial, "Razon social");
        ValidadorDocumento.telefono(telefono, "Telefono");
    }
}