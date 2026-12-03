package tikhonov.dev.dto;

/**
 * Тело обновления питомца. Меняется только кличка, владелец остаётся прежним.
 *
 * @param name новая кличка
 */
public record UpdatePetRequest(String name) {
}
