package tikhonov.dev.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Тело обновления питомца. Меняется только кличка, владелец остаётся прежним.
 *
 * @param name новая кличка, обязательная и не пустая
 */
public record UpdatePetRequest(@NotBlank String name) {
}
