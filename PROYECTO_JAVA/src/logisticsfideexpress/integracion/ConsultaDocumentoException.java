/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.integracion;

/**
 *
 * @author JETLI
 */

/** Error al consultar un documento en línea. El mensaje ya es claro para el usuario. */
public class ConsultaDocumentoException extends Exception {

    public ConsultaDocumentoException(String mensaje) {
        super(mensaje);
    }
}