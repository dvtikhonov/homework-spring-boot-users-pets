package tikhonov.dev.dto;

/**
 * Тело создания и обновления пользователя. Идентификатор и список питомцев клиент здесь не передаёт.
 *
 * @param name  имя
 * @param email почта
 * @param age   возраст
 */
public record UserRequest(String name, String email, Integer age) {
}
