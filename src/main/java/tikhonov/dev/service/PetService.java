package tikhonov.dev.service;

import tikhonov.dev.exception.PetNotFoundException;
import tikhonov.dev.exception.UserNotFoundException;
import tikhonov.dev.model.Pet;

/**
 * Сценарии работы с питомцами. DTO и HTTP сюда не попадают: создание принимает модель, смена клички — только имя.
 */
public interface PetService {

	/**
	 * Создаёт питомца у существующего владельца. Идентификатор назначает хранилище.
	 *
	 * @param pet кличка и идентификатор владельца
	 * @return сохранённый питомец
	 * @throws UserNotFoundException если владелец не найден
	 */
	Pet createPet(Pet pet);

	/**
	 * Возвращает питомца по идентификатору.
	 *
	 * @param id идентификатор питомца
	 * @return найденный питомец
	 * @throws PetNotFoundException если питомец не найден
	 */
	Pet getPet(Long id);

	/**
	 * Меняет кличку питомца. Владелец остаётся прежним.
	 *
	 * @param id   идентификатор питомца
	 * @param name новая кличка
	 * @return обновлённый питомец
	 * @throws PetNotFoundException если питомец не найден
	 */
	Pet updatePet(Long id, String name);

	/**
	 * Удаляет питомца. После этого его нет и в списке владельца.
	 *
	 * @param id идентификатор питомца
	 * @throws PetNotFoundException если питомец не найден
	 */
	void deletePet(Long id);
}
