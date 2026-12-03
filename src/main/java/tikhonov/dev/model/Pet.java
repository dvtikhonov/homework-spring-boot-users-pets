package tikhonov.dev.model;

/**
 * Внутренняя модель питомца. У питомца один владелец.
 *
 * @param id     идентификатор; {@code null}, пока питомца не сохранили
 * @param name   кличка
 * @param userId идентификатор владельца
 */
public record Pet(Long id, String name, Long userId) {
}
