/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.servicio;

import logisticsfideexpress.dao.interfaz.ITransportistaDAO;
/**
 *
 * @author JETLI
 */
import java.util.List;

import logisticsfideexpress.excepciones.OperacionNoPermitidaException;
import logisticsfideexpress.excepciones.RegistroDuplicadoException;
import logisticsfideexpress.excepciones.RegistroNoEncontradoException;
import logisticsfideexpress.excepciones.ValidacionException;
import logisticsfideexpress.modelo.Transportista;
import logisticsfideexpress.dao.interfaz.IUsuarioDAO;
import logisticsfideexpress.util.SeguridadUtil;
import logisticsfideexpress.util.Sesion;
import logisticsfideexpress.util.Validador;
import logisticsfideexpress.modelo.enums.EstadoUsuario;
import logisticsfideexpress.util.ValidadorDocumento;
import logisticsfideexpress.util.Constantes;

/**
 * RF08-RF09. El transportista no tiene panel propio: lo registra el
 * administrador.
 */
public class TransportistaService {

    private final ITransportistaDAO repo;
    private final IUsuarioDAO usuarios;

    public TransportistaService(ITransportistaDAO repo, IUsuarioDAO usuarios) {
        this.repo = repo;
        this.usuarios = usuarios;
    }

 public Transportista registrar(String nombre, String correo, String clave, String ruc,
        String razonSocial, String telefono)
        throws ValidacionException, RegistroDuplicadoException, OperacionNoPermitidaException {
    Sesion.exigirAdministrador();
    Validador.noVacio(nombre, "Nombre de contacto");
    Validador.correoValido(correo);
    Validador.longitudMinima(clave, Constantes.CLAVE_MINIMA, "Contrasena");
    ValidadorDocumento.ruc(ruc, "RUC");
    Validador.noVacio(razonSocial, "Razon social");
    ValidadorDocumento.telefono(telefono, "Telefono");
    if (repo.buscarPorRuc(ruc.trim()) != null) {
        throw new RegistroDuplicadoException("El RUC ya esta registrado.");
    }
    if (usuarios.buscarPorCorreo(correo) != null) {
        throw new RegistroDuplicadoException("El correo ya esta registrado.");
    }
    Transportista t = new Transportista(nombre.trim(), correo.trim().toLowerCase(),
            SeguridadUtil.hash(clave), ruc.trim(), razonSocial.trim(), telefono.trim());
    t.setRegistradoPor(Sesion.getUsuario());
    repo.guardar(t);
    return t;
}
    public List<Transportista> listar() throws OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        return repo.listar();
    }

    // Sobrecarga: con filtro (razon social o RUC)
    public List<Transportista> listar(String texto) throws OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        return repo.buscar(texto);
    }

    public Transportista buscarPorId(int id) throws RegistroNoEncontradoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        Transportista t = repo.buscarPorId(id);
        if (t == null) {
            throw new RegistroNoEncontradoException("No existe el transportista solicitado.");
        }
        return t;
    }
      public void modificar(int id, String nombre, String ruc, String razonSocial, String telefono)
            throws ValidacionException, RegistroDuplicadoException,
            RegistroNoEncontradoException, OperacionNoPermitidaException {
        Sesion.exigirAdministrador();
        Transportista t = requerir(id);
        Validador.noVacio(nombre, "Nombre de contacto");
        ValidadorDocumento.ruc(ruc, "RUC");
        Validador.noVacio(razonSocial, "Razon social");
        ValidadorDocumento.telefono(telefono, "Telefono");
        Transportista otro = repo.buscarPorRuc(ruc.trim());
        if (otro != null && otro.getId() != id) {
            throw new RegistroDuplicadoException("El RUC ya esta registrado.");
        }
        t.setNombre(nombre.trim());
        t.setRuc(ruc.trim());
        t.setRazonSocial(razonSocial.trim());
        t.setTelefono(telefono.trim());
        repo.actualizar(t);
    }

    /** Elimina; si tiene vehículos o facturas asociados, aplica baja lógica. true = borrado real. */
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
        Transportista t = requerir(id);
        t.setEstado(EstadoUsuario.ACTIVO);
        repo.actualizar(t);
    }

    private Transportista requerir(int id) throws RegistroNoEncontradoException {
        Transportista t = repo.buscarPorId(id);
        if (t == null) {
            throw new RegistroNoEncontradoException("No existe el transportista solicitado.");
        }
        return t;
    }
    
    public void restablecerClave(int id, String nuevaClave)
        throws ValidacionException, RegistroNoEncontradoException, OperacionNoPermitidaException {
    Sesion.exigirAdministrador();
    Transportista t = requerir(id);
    Validador.longitudMinima(nuevaClave, Constantes.CLAVE_MINIMA, "Contrasena");
    t.setClaveHash(SeguridadUtil.hash(nuevaClave));
    repo.actualizar(t);
}
}
