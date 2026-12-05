package tikhonov.dev.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tikhonov.dev.dto.ServerMessageError;

import java.time.LocalDateTime;

/**
 * Переводит исключения API в единый ответ {@link ServerMessageError}.
 * Ошибки {@code @Valid} дают 400, отсутствующий объект — 404, всё прочее — 500.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	/**
	 * Ошибки ограничений полей запроса.
	 *
	 * @param ex исключение проверки {@code @Valid}
	 * @return 400 и сообщение о неверных полях
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ServerMessageError> handleValidation(MethodArgumentNotValidException ex) {
		return ResponseEntity.badRequest().body(error("Bad Request", "Проверьте поля запроса"));
	}

	/**
	 * Нечитаемое тело запроса или неверный тип параметра пути, например строка вместо id.
	 *
	 * @param ex исключение разбора запроса
	 * @return 400 и сообщение о неверных полях
	 */
	@ExceptionHandler({
			HttpMessageNotReadableException.class,
			MethodArgumentTypeMismatchException.class
	})
	public ResponseEntity<ServerMessageError> handleBadRequest(Exception ex) {
		return ResponseEntity.badRequest().body(error("Bad Request", "Проверьте поля запроса"));
	}

	/**
	 * Пользователь или владелец питомца не найден.
	 *
	 * @param ex исключение с идентификатором пользователя
	 * @return 404 и пояснение, кого не нашли
	 */
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ServerMessageError> handleUserNotFound(UserNotFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(error("Not Found", "Пользователь с id " + ex.id() + " не найден"));
	}

	/**
	 * Питомец не найден.
	 *
	 * @param ex исключение с идентификатором питомца
	 * @return 404 и пояснение, кого не нашли
	 */
	@ExceptionHandler(PetNotFoundException.class)
	public ResponseEntity<ServerMessageError> handlePetNotFound(PetNotFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(error("Not Found", "Питомец с id " + ex.id() + " не найден"));
	}

	/**
	 * Любая другая ошибка. Клиенту уходит нейтральный текст, подробности пишутся в лог.
	 *
	 * @param ex непредвиденное исключение
	 * @return 500 без деталей реализации
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ServerMessageError> handleUnexpected(Exception ex) {
		log.error("Непредвиденная ошибка", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(error("Internal Server Error", "Внутренняя ошибка сервера"));
	}

	/**
	 * Собирает тело ошибки с текущим временем.
	 *
	 * @param message         краткий статус
	 * @param detailedMessage пояснение для клиента
	 * @return DTO ошибки
	 */
	private ServerMessageError error(String message, String detailedMessage) {
		return new ServerMessageError(message, detailedMessage, LocalDateTime.now());
	}
}
