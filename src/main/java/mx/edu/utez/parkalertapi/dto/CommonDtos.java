package mx.edu.utez.parkalertapi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/** Respuestas genéricas de la API. */
public final class CommonDtos {

    private CommonDtos() {
    }

    /** Las listas se envuelven en {"items": [...]}. */
    public record ItemsResponse<T>(List<T> items) {
    }

    /** Mensaje simple; parking_id solo se envía al liberar un cupo. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record MessageResponse(String message, Long parkingId) {
        public MessageResponse(String message) {
            this(message, null);
        }
    }
}
