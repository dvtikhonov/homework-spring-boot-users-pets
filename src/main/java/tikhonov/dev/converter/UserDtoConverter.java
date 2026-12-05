package tikhonov.dev.converter;

import org.springframework.stereotype.Component;
import tikhonov.dev.dto.PetDto;
import tikhonov.dev.dto.UserDto;
import tikhonov.dev.dto.UserRequest;
import tikhonov.dev.dto.UserShortDto;
import tikhonov.dev.model.Pet;
import tikhonov.dev.model.User;
import tikhonov.dev.model.UserProfile;

import java.util.List;

/**
 * Переводит запрос и модель пользователя между DTO и внутренней моделью.
 * Список питомцев в запросе не принимается: при создании он пустой, при обновлении его сохраняет сервис.
 */
@Component
public class UserDtoConverter {

	private final PetDtoConverter petDtoConverter;

	/**
	 * @param petDtoConverter конвертер питомцев для списка в ответе пользователя
	 */
	public UserDtoConverter(PetDtoConverter petDtoConverter) {

		this.petDtoConverter = petDtoConverter;
	}

	/**
	 * Создаёт модель пользователя из запроса. Идентификатор ещё не назначен, список питомцев пуст.
	 *
	 * @param request имя, почта и возраст
	 * @return модель без id
	 */
	public User toUser(UserRequest request) {
		return new User(
				null,
				request.name(),
				request.email(),
				request.age(),
				List.of());
	}

	/**
	 * Забирает из запроса только имя, почту и возраст.
	 *
	 * @param request тело обновления
	 * @return поля, которые можно изменить у существующего пользователя
	 */
	public UserProfile toProfile(UserRequest request) {
		return new UserProfile(request.name(), request.email(), request.age());
	}

	/**
	 * Собирает краткий ответ: только идентификатор и имя.
	 *
	 * @param user пользователь
	 * @return DTO списка
	 */
	public UserShortDto toShortDto(User user) {
		return new UserShortDto(user.id(), user.name());
	}

	/**
	 * Собирает ответ клиенту, включая питомцев.
	 *
	 * @param user пользователь с уже подставленным списком питомцев
	 * @return DTO ответа
	 */
	public UserDto toDto(User user) {
		List<Pet> pets = user.pets() == null ? List.of() : user.pets();
		List<PetDto> petDtos = pets.stream()
				.map(petDtoConverter::toDto)
				.toList();
		return new UserDto(
				user.id(),
				user.name(),
				user.email(),
				user.age(),
				petDtos);
	}
}
