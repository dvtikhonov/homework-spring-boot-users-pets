package tikhonov.dev.dto;

import java.time.LocalDateTime;

/**
 * Единое тело ответа об ошибке.
 *
 * @param message         краткий статус ошибки
 * @param detailedMessage пояснение для клиента
 * @param errorTime       момент формирования ответа
 */
public record ServerMessageError(String message, String detailedMessage, LocalDateTime errorTime) {
}
