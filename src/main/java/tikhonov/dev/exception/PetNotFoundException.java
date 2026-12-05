package tikhonov.dev.exception;

/**
 * Питомец с указанным идентификатором отсутствует.
 * Текст ответа клиенту собирает обработчик HTTP, здесь хранится только id.
 */
public final class PetNotFoundException extends RuntimeException {

	private final Long id;

	/**
	 * @param id идентификатор, которого нет в хранилище
	 */
	public PetNotFoundException(Long id) {
		this.id = id;
	}

	/**
	 * @return идентификатор отсутствующего питомца
	 */
	public Long id() {
		return id;
	}
}
