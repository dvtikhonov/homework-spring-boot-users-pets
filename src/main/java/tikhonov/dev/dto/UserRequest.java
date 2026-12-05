package tikhonov.dev.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Тело создания и обновления пользователя. Идентификатор и список питомцев клиент здесь не передаёт.
 *
 * @param name  имя, обязательное и не пустое
 * @param email почта, обязательная и в корректном формате
 * @param age   возраст, обязательный и неотрицательный
 */
public record UserRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotNull @Min(0) Integer age
) {
}
