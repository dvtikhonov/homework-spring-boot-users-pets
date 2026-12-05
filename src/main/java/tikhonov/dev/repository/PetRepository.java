package tikhonov.dev.repository;

import tikhonov.dev.model.Pet;

import java.util.List;
import java.util.Optional;

/**
 * Хранение питомцев. По этому хранилищу сервис собирает список питомцев владельца.
 */
public interface PetRepository {

	/**
	 * Сохраняет питомца. Если {@code id} равен {@code null}, назначает новый идентификатор.
	 *
	 * @param pet питомец для создания или замены
	 * @return сохранённый питомец с идентификатором
	 */
	Pet save(Pet pet);

	/**
	 * Ищет питомца по идентификатору.
	 *
	 * @param id идентификатор; {@code null} считается отсутствием питомца
	 * @return питомец или пустой результат
	 */
	Optional<Pet> findById(Long id);

	/**
	 * Возвращает питомцев владельца в порядке добавления.
	 *
	 * @param userId идентификатор владельца
	 * @return питомцы этого владельца; пустой список, если их нет
	 */
	List<Pet> findByUserId(Long userId);

	/**
	 * Удаляет питомца. Отсутствие записи не является ошибкой.
	 *
	 * @param id идентификатор питомца
	 */
	void deleteById(Long id);

	/**
	 * Удаляет всех питомцев владельца.
	 *
	 * @param userId идентификатор владельца
	 */
	void deleteByUserId(Long userId);
}
