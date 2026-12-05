package tikhonov.dev.service;

import tikhonov.dev.exception.UserNotFoundException;
import tikhonov.dev.model.User;
import tikhonov.dev.model.UserProfile;

import java.util.List;

/**
 * Сценарии работы с пользователями. Принимает и возвращает внутреннюю модель, без DTO и HTTP.
 */
public interface UserService {

	/**
	 * Создаёт пользователя. Идентификатор назначает хранилище, список питомцев у нового пользователя пуст.
	 *
	 * @param user данные пользователя; переданный id игнорируется
	 * @return сохранённый пользователь с id
	 */
	User createUser(User user);

	/**
	 * Возвращает пользователя вместе с актуальным списком питомцев.
	 *
	 * @param id идентификатор пользователя
	 * @return пользователь с питомцами
	 * @throws UserNotFoundException если пользователь не найден
	 */
	User getUser(Long id);

	/**
	 * Возвращает всех пользователей без списка питомцев.
	 *
	 * @return пользователи в порядке добавления; пустой список, если их нет
	 */
	List<User> getAllUsers();

	/**
	 * Обновляет имя, почту и возраст. Список питомцев этот вызов не меняет.
	 *
	 * @param id      идентификатор пользователя
	 * @param profile новые имя, почта и возраст
	 * @return обновлённый пользователь с прежними питомцами
	 * @throws UserNotFoundException если пользователь не найден
	 */
	User updateUser(Long id, UserProfile profile);

	/**
	 * Удаляет пользователя и всех его питомцев. При отсутствии пользователя данные не меняются.
	 *
	 * @param id идентификатор пользователя
	 * @throws UserNotFoundException если пользователь не найден
	 */
	void deleteUser(Long id);
}
