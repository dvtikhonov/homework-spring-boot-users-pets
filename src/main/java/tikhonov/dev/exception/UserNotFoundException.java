package tikhonov.dev.exception;

/**
 * Пользователь с указанным идентификатором отсутствует.
 * Текст ответа клиенту собирает обработчик HTTP, здесь хранится только id.
 */
public final class UserNotFoundException extends RuntimeException {

	private final Long id;

	/**
	 * @param id идентификатор, которого нет в хранилище
	 */
	public UserNotFoundException(Long id) {
		this.id = id;
	}

	/**
	 * @return идентификатор отсутствующего пользователя
	 */
	public Long id() {
		return id;
	}
}
