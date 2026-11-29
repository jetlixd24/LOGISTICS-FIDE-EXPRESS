/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.integracion;

/**
 *
 * @author JETLI
 */
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import logisticsfideexpress.excepciones.ValidacionException;
import logisticsfideexpress.util.Config;
import logisticsfideexpress.util.Validador;
import logisticsfideexpress.util.ValidadorDocumento;

/**
 * Cliente de la API de Decolecta (SUNAT y RENIEC). Lee url, token, timeout y
 * si está activa desde config.properties. Si falla, lanza un mensaje claro y
 * el usuario puede ingresar los datos a mano (respaldo manual).
 */
public class ApiDocumentoClient implements ConsultaDocumentoService {

    private final boolean activa;
    private final String url;
    private final String token;
    private final int timeoutMs;
    private final HttpClient http;

    public ApiDocumentoClient() {
        this.activa = Boolean.parseBoolean(Config.get("api.documentos.activa", "false").trim());
        this.url = Config.get("api.documentos.url", "https://api.decolecta.com").trim().replaceAll("/+$", "");
        this.token = Config.get("api.documentos.token", "").trim();
        this.timeoutMs = leerEntero(Config.get("api.documentos.timeout.ms", "5000"), 5000);
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(timeoutMs)).build();
    }

    private static int leerEntero(String texto, int porDefecto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    @Override
    public boolean estaActiva() {
        return activa && !token.isEmpty() && !"CAMBIAR".equalsIgnoreCase(token);
    }

    @Override
    public DatosDocumento consultar(String documento) throws ConsultaDocumentoException {
        if (!estaActiva()) {
            throw new ConsultaDocumentoException(
                    "La consulta en linea esta desactivada. Ingrese los datos manualmente.");
        }
        String doc = documento == null ? "" : documento.trim();
        boolean esRuc = doc.length() == 11;
        try {
            if (esRuc) {
                ValidadorDocumento.ruc(doc, "RUC");     // evita gastar una consulta con un RUC inválido
            } else if (doc.length() == 8) {
                Validador.digitosExactos(doc, 8, "DNI");
            } else {
                throw new ConsultaDocumentoException("Ingrese un DNI (8 digitos) o un RUC (11 digitos).");
            }
        } catch (ValidacionException e) {
            throw new ConsultaDocumentoException(e.getMessage());
        }

        String ruta = esRuc ? "/v1/sunat/ruc" : "/v1/reniec/dni";
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url + ruta + "?numero=" + doc))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        HttpResponse<String> respuesta;
        try {
            respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw new ConsultaDocumentoException("El servicio de consulta tardo demasiado en responder.");
        } catch (IOException e) {
            throw new ConsultaDocumentoException("No hay conexion con el servicio de consulta.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConsultaDocumentoException("La consulta fue interrumpida.");
        }

        switch (respuesta.statusCode()) {
            case 200 -> {
            }
            case 401, 403 ->
                throw new ConsultaDocumentoException("El token de la API es invalido o vencio.");
            case 400, 404, 422 ->
                throw new ConsultaDocumentoException("No se encontro informacion para ese documento.");
            case 429 ->
                throw new ConsultaDocumentoException("Se agoto el cupo de consultas. Ingrese los datos manualmente.");
            default ->
                throw new ConsultaDocumentoException(
                        "El servicio de consulta no esta disponible (codigo " + respuesta.statusCode() + ").");
        }

        String cuerpo = respuesta.body();
        DatosDocumento datos = esRuc
                ? new DatosDocumento(doc, campo(cuerpo, "razon_social"), campo(cuerpo, "direccion"),
                        campo(cuerpo, "estado"), campo(cuerpo, "condicion"))
                : new DatosDocumento(doc, campo(cuerpo, "full_name"), "", "", "");
        if (datos.getNombre().isEmpty()) {
            throw new ConsultaDocumentoException("La respuesta no trae datos para ese documento.");
        }
        return datos;
    }

    /** Lee un campo de texto de un JSON plano: "nombre": "valor". */
    private static String campo(String json, String nombre) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(nombre) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
                .matcher(json);
        return m.find() ? desescapar(m.group(1)).trim() : "";
    }

    /** Convierte \" \\ \/ \n y \\uXXXX (tildes y Ñ) en texto normal. */
    private static String desescapar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) {
                sb.append(c);
                continue;
            }
            char n = s.charAt(++i);
            switch (n) {
                case 'n', 't', 'r' ->
                    sb.append(' ');
                case 'u' -> {
                    try {
                        sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                        i += 4;
                    } catch (RuntimeException e) {
                        sb.append('u');
                    }
                }
                default ->
                    sb.append(n); // \" \\ \/
            }
        }
        return sb.toString();
    }
}