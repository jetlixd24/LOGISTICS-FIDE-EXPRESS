/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.integracion;

/**
 *
 * @author JETLI
 */
/** Datos devueltos por la consulta de un DNI o un RUC. */
public class DatosDocumento {

    private final String documento;
    private final String nombre;     // razón social (RUC) o nombre completo (DNI)
    private final String direccion;  // solo RUC
    private final String estado;     // solo RUC: ACTIVO, BAJA...
    private final String condicion;  // solo RUC: HABIDO, NO HABIDO...

    public DatosDocumento(String documento, String nombre, String direccion, String estado, String condicion) {
        this.documento = documento;
        this.nombre = nombre;
        this.direccion = direccion;
        this.estado = estado;
        this.condicion = condicion;
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getEstado() {
        return estado;
    }

    public String getCondicion() {
        return condicion;
    }
    
        public boolean esRuc() {
        return documento.length() == 11;
    }
}