package tikhonov.dev.model;

/**
 * Имя, почта и возраст пользователя. Идентификатора и списка питомцев здесь нет:
 * обновление меняет только эти три поля.
 *
 * @param name  имя
 * @param email почта
 * @param age   возраст
 */
public record UserProfile(String name, String email, Integer age) {
}
