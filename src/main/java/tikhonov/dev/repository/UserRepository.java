package tikhonov.dev.repository;

import tikhonov.dev.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Хранение пользователей. Список питомцев здесь не является источником данных:
 * питомцы лежат в {@link PetRepository} и собираются в сервисе.
 */
public interface UserRepository {

	/**
	 * Сохраняет пользователя. Если {@code id} равен {@code null}, назначает новый идентификатор.
	 *
	 * @param user пользователь для создания или замены
	 * @return сохранённый пользователь с идентификатором
	 */
	User save(User user);

	/**
	 * Ищет пользователя по идентификатору.
	 *
	 * @param id идентификатор; {@code null} считается отсутствием пользователя
	 * @return пользователь или пустой результат
	 */
	Optional<User> findById(Long id);

	/**
	 * Возвращает всех пользователей в порядке добавления.
	 *
	 * @return пользователи; пустой список, если их нет
	 */
	List<User> findAll();

	/**
	 * Удаляет пользователя. Отсутствие записи не является ошибкой.
	 *
	 * @param id идентификатор пользователя
	 */
	void deleteById(Long id);
}
