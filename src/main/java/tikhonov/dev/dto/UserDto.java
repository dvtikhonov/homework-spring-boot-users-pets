package tikhonov.dev.dto;

import java.util.List;

/**
 * Ответ с данными пользователя и его питомцами.
 *
 * @param id    идентификатор, назначенный сервером
 * @param name  имя
 * @param email почта
 * @param age   возраст
 * @param pets  питомцы владельца
 */
public record UserDto(Long id, String name, String email, Integer age, List<PetDto> pets) {
}
