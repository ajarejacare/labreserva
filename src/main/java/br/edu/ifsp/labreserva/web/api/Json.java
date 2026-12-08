package br.edu.ifsp.labreserva.web.api;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

/**
 * Configuração única do Gson. O Gson não sabe sozinho converter datas do java.time,
 * então ensinamos: data = AAAA-MM-DD, hora = HH:mm, data e hora = AAAA-MM-DDTHH:mm:ss.
 */
final class Json {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (valor, tipo, ctx) -> new JsonPrimitive(valor.toString()))
            .registerTypeAdapter(LocalDate.class,
                    (JsonDeserializer<LocalDate>) (json, tipo, ctx) -> converter(() -> LocalDate.parse(json.getAsString())))
            .registerTypeAdapter(LocalTime.class,
                    (JsonSerializer<LocalTime>) (valor, tipo, ctx) -> new JsonPrimitive(valor.format(HORA)))
            .registerTypeAdapter(LocalTime.class,
                    (JsonDeserializer<LocalTime>) (json, tipo, ctx) -> converter(() -> LocalTime.parse(json.getAsString())))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (valor, tipo, ctx) -> new JsonPrimitive(valor.toString()))
            .create();

    private Json() {
    }

    private interface Conversao<T> {
        T executar();
    }

    private static <T> T converter(Conversao<T> conversao) {
        try {
            return conversao.executar();
        } catch (RuntimeException e) {
            throw new JsonParseException("Formato de data ou hora inválido", e);
        }
    }
}
