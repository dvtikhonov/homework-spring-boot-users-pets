package tikhonov.dev.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Тело создания питомца. Идентификатор питомца назначает сервер.
 * Существование владельца проверяет сервис: неизвестный пользователь даёт 404, а не ошибку полей.
 *
 * @param name   кличка, обязательная и не пустая
 * @param userId идентификатор владельца, обязательный и положительный
 */
public record CreatePetRequest(
		@NotBlank String name,
		@NotNull @Positive Long userId
) {
}
