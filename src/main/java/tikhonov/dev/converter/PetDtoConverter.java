package tikhonov.dev.converter;

import org.springframework.stereotype.Component;
import tikhonov.dev.dto.CreatePetRequest;
import tikhonov.dev.dto.PetDto;
import tikhonov.dev.dto.UpdatePetRequest;
import tikhonov.dev.model.Pet;

/**
 * Переводит запросы и модель питомца между DTO и внутренней моделью.
 */
@Component
public class PetDtoConverter {

	/**
	 * Создаёт модель для нового питомца. Идентификатор назначит хранилище.
	 *
	 * @param request кличка и идентификатор владельца
	 * @return модель без id
	 */
	public Pet toPet(CreatePetRequest request) {

		return new Pet(
				null,
				request.name(),
				request.userId());
	}

	/**
	 * Создаёт модель для смены клички. Владельца в запросе нет, поэтому {@code userId} здесь {@code null}:
	 * прежнего владельца подставит сервис.
	 *
	 * @param request новая кличка
	 * @return модель только с новой кличкой
	 */
	public Pet toPet(UpdatePetRequest request) {

		return new Pet(
				null,
				request.name(),
				null);
	}

	/**
	 * Собирает ответ клиенту.
	 *
	 * @param pet сохранённый питомец
	 * @return DTO ответа
	 */
	public PetDto toDto(Pet pet) {

		return new PetDto(
				pet.id(),
				pet.name(),
				pet.userId());
	}
}
