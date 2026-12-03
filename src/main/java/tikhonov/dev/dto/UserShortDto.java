package tikhonov.dev.dto;

/**
 * Краткий ответ со списком пользователей: только идентификатор и имя.
 *
 * @param id   идентификатор, назначенный сервером
 * @param name имя
 */
public record UserShortDto(Long id, String name) {
}
