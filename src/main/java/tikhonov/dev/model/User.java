package tikhonov.dev.model;

import java.util.List;

/**
 * Внутренняя модель пользователя. Клиенту напрямую не отдаётся: наружу уходит {@code UserDto}.
 *
 * @param id    идентификатор; {@code null}, пока пользователя не сохранили и id не назначил сервер
 * @param name  имя
 * @param email почта
 * @param age   возраст
 * @param pets  питомцы владельца; хранилище пользователей этот список не хранит, его подставляет сервис
 */
public record User(Long id, String name, String email, Integer age, List<Pet> pets) {
}
