package tikhonov.dev.repository;

import org.springframework.stereotype.Repository;
import tikhonov.dev.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Хранит пользователей в {@link LinkedHashMap}. Данные пропадают при остановке приложения.
 * Хранилище не потокобезопасное: одновременные запросы могут испортить карту и счётчик id.
 */
@Repository
public class InMemoryUserRepository implements UserRepository {

	private final Map<Long, User> users = new LinkedHashMap<>();
	private long nextId = 1L;

	/**
	 * {@inheritDoc}
	 * Список питомцев в сохранённую запись не копируется: его источник — хранилище питомцев.
	 */
	@Override
	public User save(User user) {
		Long id = user.id() == null ? nextId++ : user.id();
		if (id >= nextId) {
			nextId = id + 1;
		}
		User stored = new User(id, user.name(), user.email(), user.age(), List.of());
		users.put(id, stored);
		return stored;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<User> findById(Long id) {
		if (id == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(users.get(id));
	}

	/**
	 * {@inheritDoc}
	 */
	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<User> findAll() {
		return List.copyOf(users.values());
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void deleteById(Long id) {
		users.remove(id);
	}
}
