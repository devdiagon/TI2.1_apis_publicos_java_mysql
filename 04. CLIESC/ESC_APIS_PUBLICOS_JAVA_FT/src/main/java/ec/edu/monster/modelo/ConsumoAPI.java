package ec.edu.monster.modelo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import ec.edu.monster.excepciones.ExcepcionMonster;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ConsumoAPI {

    public static final String VARIABLE_CLAVE = "RESTCOUNTRIES_API_KEY";

    private static final String BASE = "https://api.restcountries.com/countries/v5";
    private static final String CAMPOS =
            "response_fields=names.common,capitals,region,population,currencies";
    private static final int TAMANO_PAGINA = 100;
    private static final int MAXIMO_PAGINAS = 20;
    private static final Duration TIEMPO_LIMITE = Duration.ofSeconds(10);

    private static final String MSG_RED = "El servicio de países no está disponible, intente más tarde";
    private static final String MSG_ILEGIBLE = "No se pudo interpretar la respuesta del servicio de países";
    
    record Pagina(List<Pais> paises, boolean hayMas) {
    }

    private final Entorno entorno;
    private final HttpClient cliente = HttpClient.newBuilder().connectTimeout(TIEMPO_LIMITE).build();

    public ConsumoAPI(Entorno entorno) {
        this.entorno = entorno;
    }

    public List<Pais> obtenerTodos() {
        List<Pais> todos = new ArrayList<>();
        for (int pagina = 0; pagina < MAXIMO_PAGINAS; pagina++) {
            String url = BASE + "?limit=" + TAMANO_PAGINA + "&offset=" + (pagina * TAMANO_PAGINA) + "&" + CAMPOS;
            Pagina resultado = convertirPagina(consultar(url));
            todos.addAll(resultado.paises());
            if (!resultado.hayMas()) {
                break;
            }
        }
        return todos;
    }

    public List<Pais> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ExcepcionMonster("Escriba el nombre del país");
        }
        String codificado = URLEncoder.encode(nombre.trim(), StandardCharsets.UTF_8).replace("+", "%20");
        return convertir(consultar(BASE + "/names.common/" + codificado + "?" + CAMPOS));
    }

    public List<Pais> convertir(String json) {
        return convertirPagina(json).paises();
    }

    Pagina convertirPagina(String json) {
        try {
            JsonObject data = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("data");
            JsonArray objetos = data.getAsJsonArray("objects");
            List<Pais> paises = new ArrayList<>();
            for (JsonElement elemento : objetos) {
                paises.add(aPais(elemento.getAsJsonObject()));
            }
            return new Pagina(paises, hayMas(data));
        } catch (JsonParseException | IllegalStateException | ClassCastException | NullPointerException e) {
            throw new ExcepcionMonster(MSG_ILEGIBLE, e);
        }
    }

    private Pais aPais(JsonObject objeto) {
        String nombre = objeto.getAsJsonObject("names").get("common").getAsString();
        return new Pais(
                recortar(nombre),
                recortar(primeraCapital(objeto)),
                recortar(texto(objeto, "region")),
                poblacion(objeto),
                recortar(monedas(objeto)));
    }

    private String primeraCapital(JsonObject objeto) {
        JsonElement capitales = objeto.get("capitals");
        if (capitales == null || !capitales.isJsonArray() || capitales.getAsJsonArray().isEmpty()) {
            return null;
        }
        return texto(capitales.getAsJsonArray().get(0).getAsJsonObject(), "name");
    }

    private String monedas(JsonObject objeto) {
        JsonElement monedas = objeto.get("currencies");
        if (monedas == null || !monedas.isJsonArray() || monedas.getAsJsonArray().isEmpty()) {
            return null;
        }
        List<String> nombres = new ArrayList<>();
        for (JsonElement moneda : monedas.getAsJsonArray()) {
            JsonObject m = moneda.getAsJsonObject();
            String nombre = texto(m, "name");
            nombres.add(nombre != null ? nombre : texto(m, "code"));
        }
        nombres.removeIf(n -> n == null || n.isBlank());
        return nombres.isEmpty() ? null : String.join(", ", nombres);
    }

    private long poblacion(JsonObject objeto) {
        JsonElement poblacion = objeto.get("population");
        return (poblacion == null || poblacion.isJsonNull()) ? 0L : poblacion.getAsLong();
    }

    private boolean hayMas(JsonObject data) {
        JsonElement meta = data.get("meta");
        if (meta == null || !meta.isJsonObject()) {
            return false;
        }
        JsonElement mas = meta.getAsJsonObject().get("more");
        return mas != null && !mas.isJsonNull() && mas.getAsBoolean();
    }

    private String texto(JsonObject objeto, String campo) {
        JsonElement elemento = objeto.get(campo);
        return (elemento == null || elemento.isJsonNull()) ? null : elemento.getAsString();
    }

    private String recortar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.length() > Pais.LONGITUD_MAXIMA ? limpio.substring(0, Pais.LONGITUD_MAXIMA) : limpio;
    }
    
    private String consultar(String url) {
        String clave = entorno.obtener(VARIABLE_CLAVE)
                .orElseThrow(() -> new ExcepcionMonster("Falta configurar la API key"));
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                .timeout(TIEMPO_LIMITE)
                .header("Authorization", "Bearer " + clave)
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> respuesta = cliente.send(peticion,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            switch (respuesta.statusCode()) {
                case 200:
                    return respuesta.body();
                case 401:
                    throw new ExcepcionMonster("La API key no es válida");
                case 403:
                case 429:
                    throw new ExcepcionMonster("Se superó el límite de consultas de la API, intente más tarde");
                default:
                    throw new ExcepcionMonster(MSG_ILEGIBLE);
            }
        } catch (IOException e) {
            throw new ExcepcionMonster(MSG_RED, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcepcionMonster(MSG_RED, e);
        }
    }
}
