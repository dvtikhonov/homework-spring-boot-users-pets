package tikhonov.dev.repository;

import org.springframework.stereotype.Repository;
import tikhonov.dev.model.Pet;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Хранит питомцев в {@link LinkedHashMap} в порядке добавления.
 * Данные пропадают при остановке приложения.
 * Хранилище не потокобезопасное: одновременные запросы могут испортить карту и счётчик id.
 */
@Repository
public class InMemoryPetRepository implements PetRepository {

	private final Map<Long, Pet> pets = new LinkedHashMap<>();
	private long nextId = 1L;

	/**
	 * {@inheritDoc}
	 * При замене по существующему id порядок питомца в карте сохраняется.
	 */
	@Override
	public Pet save(Pet pet) {
		Long id = pet.id() == null ? nextId++ : pet.id();
		if (id >= nextId) {
			nextId = id + 1;
		}
		Pet stored = new Pet(id, pet.name(), pet.userId());
		pets.put(id, stored);
		return stored;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Optional<Pet> findById(Long id) {
		if (id == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(pets.get(id));
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Pet> findByUserId(Long userId) {
		return pets.values().stream()
				.filter(pet -> userId != null && userId.equals(pet.userId()))
				.toList();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void deleteById(Long id) {
		pets.remove(id);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void deleteByUserId(Long userId) {
		pets.values().removeIf(pet -> userId != null && userId.equals(pet.userId()));
	}
}
