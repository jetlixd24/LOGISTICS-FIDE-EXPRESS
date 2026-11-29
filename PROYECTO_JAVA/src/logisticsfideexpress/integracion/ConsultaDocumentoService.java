/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.integracion;

/**
 *
 * @author JETLI
 */
/** Contrato para consultar un DNI (8 dígitos) o un RUC (11 dígitos) en línea. */
public interface ConsultaDocumentoService {

    /** true si la consulta está activada en config.properties y hay token. */
    boolean estaActiva();

    DatosDocumento consultar(String documento) throws ConsultaDocumentoException;
}