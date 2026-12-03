package tikhonov.dev.dto;

/**
 * Ответ с данными питомца.
 *
 * @param id     идентификатор, назначенный сервером
 * @param name   кличка
 * @param userId идентификатор владельца
 */
public record PetDto(Long id, String name, Long userId) { }
