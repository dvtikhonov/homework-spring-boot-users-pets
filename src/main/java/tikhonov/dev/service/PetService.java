package tikhonov.dev.service;

import tikhonov.dev.model.Pet;

/**
 * Сценарии работы с питомцами. Принимает и возвращает внутреннюю модель, без DTO и HTTP.
 */
public interface PetService {

	/**
	 * Создаёт питомца у существующего владельца. Идентификатор назначает хранилище.
	 *
	 * @param pet кличка и идентификатор владельца
	 * @return сохранённый питомец
	 * @throws java.util.NoSuchElementException если владелец не найден
	 */
	Pet createPet(Pet pet);

	/**
	 * Возвращает питомца по идентификатору.
	 *
	 * @param id идентификатор питомца
	 * @return найденный питомец
	 * @throws java.util.NoSuchElementException если питомец не найден
	 */
	Pet getPet(Long id);

	/**
	 * Меняет кличку питомца. Владелец остаётся прежним.
	 *
	 * @param id  идентификатор питомца
	 * @param pet модель, из которой берётся новая кличка
	 * @return обновлённый питомец
	 * @throws java.util.NoSuchElementException если питомец не найден
	 */
	Pet updatePet(Long id, Pet pet);

	/**
	 * Удаляет питомца. После этого его нет и в списке владельца.
	 *
	 * @param id идентификатор питомца
	 * @throws java.util.NoSuchElementException если питомец не найден
	 */
	void deletePet(Long id);
}
