package tikhonov.dev.service;

import org.springframework.stereotype.Service;
import tikhonov.dev.exception.UserNotFoundException;
import tikhonov.dev.model.User;
import tikhonov.dev.model.UserProfile;
import tikhonov.dev.repository.PetRepository;
import tikhonov.dev.repository.UserRepository;

import java.util.List;

/**
 * Реализация сценариев пользователя поверх хранилищ в памяти.
 * Питомцев читает из {@link PetRepository}, а не из записи пользователя.
 */
@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PetRepository petRepository;

	/**
	 * @param userRepository хранилище пользователей
	 * @param petRepository  хранилище питомцев
	 */
	public UserServiceImpl(UserRepository userRepository, PetRepository petRepository) {
		this.userRepository = userRepository;
		this.petRepository = petRepository;
	}

	/**
	 * {@inheritDoc}
	 * В хранилище уходит пользователь без заранее заданного id.
	 */
	@Override
	public User createUser(User user) {
		User created = userRepository.save(new User(null, user.name(), user.email(), user.age(), user.pets()));
		return withPets(created);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public User getUser(Long id) {
		return withPets(findUser(id));
	}

	/**
	 * {@inheritDoc}
	 * Питомцы в этот список не подставляются: для краткого ответа они не нужны.
	 */
	@Override
	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	/**
	 * {@inheritDoc}
	 * В сохраняемую запись подставляются поля профиля и уже существующий id.
	 * Список питомцев заново читается из хранилища питомцев.
	 */
	@Override
	public User updateUser(Long id, UserProfile profile) {
		User existing = findUser(id);
		User updated = userRepository.save(new User(
				existing.id(),
				profile.name(),
				profile.email(),
				profile.age(),
				existing.pets()
		));
		return withPets(updated);
	}

	/**
	 * {@inheritDoc}
	 * Сначала удаляются питомцы, затем сам пользователь.
	 * Проверка существования выполняется до удаления.
	 */
	@Override
	public void deleteUser(Long id) {
		findUser(id);
		petRepository.deleteByUserId(id);
		userRepository.deleteById(id);
	}

	/**
	 * Загружает пользователя или сообщает, что его нет.
	 *
	 * @param id идентификатор пользователя
	 * @return найденный пользователь
	 * @throws UserNotFoundException если пользователь не найден
	 */
	private User findUser(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException(id));
	}

	/**
	 * Собирает модель пользователя со списком питомцев из хранилища питомцев.
	 *
	 * @param user пользователь без актуального списка питомцев
	 * @return копия пользователя с питомцами этого владельца
	 */
	private User withPets(User user) {
		return new User(
				user.id(),
				user.name(),
				user.email(),
				user.age(),
				petRepository.findByUserId(user.id())
		);
	}
}
