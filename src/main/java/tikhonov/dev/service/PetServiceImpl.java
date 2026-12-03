package tikhonov.dev.service;

import org.springframework.stereotype.Service;
import tikhonov.dev.model.Pet;
import tikhonov.dev.repository.PetRepository;
import tikhonov.dev.repository.UserRepository;

import java.util.NoSuchElementException;

/**
 * Реализация сценариев питомца. Перед созданием проверяет, что владелец есть.
 * При обновлении подставляет прежнего владельца и не берёт его из запроса.
 */
@Service
public class PetServiceImpl implements PetService {

	private final PetRepository petRepository;
	private final UserRepository userRepository;

	/**
	 * @param petRepository  хранилище питомцев
	 * @param userRepository хранилище пользователей, нужно для проверки владельца
	 */
	public PetServiceImpl(PetRepository petRepository, UserRepository userRepository) {
		this.petRepository = petRepository;
		this.userRepository = userRepository;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Pet createPet(Pet pet) {
		requireOwner(pet.userId());
		return petRepository.save(new Pet(null, pet.name(), pet.userId()));
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Pet getPet(Long id) {
		return findPet(id);
	}

	/**
	 * {@inheritDoc}
	 * Новая кличка берётся из {@code pet}, идентификатор и владелец — из уже сохранённого питомца.
	 */
	@Override
	public Pet updatePet(Long id, Pet pet) {
		Pet existing = findPet(id);
		return petRepository.save(new Pet(existing.id(), pet.name(), existing.userId()));
	}

	/**
	 * {@inheritDoc}
	 * Удаление выполняется только после проверки, что питомец существует.
	 */
	@Override
	public void deletePet(Long id) {
		findPet(id);
		petRepository.deleteById(id);
	}

	/**
	 * Проверяет, что владелец с таким идентификатором сохранён.
	 *
	 * @param userId идентификатор владельца
	 * @throws NoSuchElementException если пользователь не найден
	 */
	private void requireOwner(Long userId) {
		userRepository.findById(userId)
				.orElseThrow(() -> new NoSuchElementException("Пользователь с id " + userId + " не найден"));
	}

	/**
	 * Загружает питомца или сообщает, что его нет.
	 *
	 * @param id идентификатор питомца
	 * @return найденный питомец
	 * @throws NoSuchElementException если питомец не найден
	 */
	private Pet findPet(Long id) {
		return petRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Питомец с id " + id + " не найден"));
	}
}
