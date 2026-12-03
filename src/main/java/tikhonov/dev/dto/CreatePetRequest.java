package tikhonov.dev.dto;

/**
 * Тело создания питомца. Идентификатор питомца назначает сервер.
 *
 * @param name   кличка
 * @param userId идентификатор существующего владельца
 */
public record CreatePetRequest(String name, Long userId) {
}
