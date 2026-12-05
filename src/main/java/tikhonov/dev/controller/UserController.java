package tikhonov.dev.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tikhonov.dev.converter.UserDtoConverter;
import tikhonov.dev.dto.UserDto;
import tikhonov.dev.dto.UserRequest;
import tikhonov.dev.dto.UserShortDto;
import tikhonov.dev.model.User;
import tikhonov.dev.service.UserService;

import java.util.List;

/**
 * HTTP-операции с пользователями. Контроллер только переводит запрос в модель и ответ в DTO.
 */
@RestController
@RequestMapping("/users")
public class UserController {

	private final UserService userService;
	private final UserDtoConverter userDtoConverter;

	/**
	 * @param userService      сценарии пользователя
	 * @param userDtoConverter перевод между DTO и моделью
	 */
	public UserController(UserService userService, UserDtoConverter userDtoConverter) {
		this.userService = userService;
		this.userDtoConverter = userDtoConverter;
	}

	/**
	 * Возвращает всех пользователей: идентификатор и имя.
	 *
	 * @return 200 и список пользователей
	 */
	@GetMapping
	public List<UserShortDto> getAllUsers() {
		return userService.getAllUsers().stream()
				.map(userDtoConverter::toShortDto)
				.toList();
	}

	/**
	 * Создаёт пользователя.
	 *
	 * @param request имя, почта и возраст
	 * @return 201 и созданный пользователь
	 */
	@PostMapping
	public ResponseEntity<UserDto> createUser(@RequestBody @Valid UserRequest request) {
		User savedUser = userService.createUser(userDtoConverter.toUser(request));
		return ResponseEntity.status(HttpStatus.CREATED).body(userDtoConverter.toDto(savedUser));
	}

	/**
	 * Возвращает пользователя с питомцами.
	 *
	 * @param id идентификатор пользователя
	 * @return 200 и пользователь
	 */
	@GetMapping("/{id}")
	public ResponseEntity<UserDto> getUser(@PathVariable Long id) {
		return ResponseEntity.ok(userDtoConverter.toDto(userService.getUser(id)));
	}

	/**
	 * Обновляет имя, почту и возраст. Список питомцев запрос не меняет.
	 *
	 * @param id      идентификатор пользователя
	 * @param request новые имя, почта и возраст
	 * @return 200 и обновлённый пользователь
	 */
	@PutMapping("/{id}")
	public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @RequestBody @Valid UserRequest request) {
		User updatedUser = userService.updateUser(id, userDtoConverter.toProfile(request));
		return ResponseEntity.ok(userDtoConverter.toDto(updatedUser));
	}

	/**
	 * Удаляет пользователя и его питомцев.
	 *
	 * @param id идентификатор пользователя
	 * @return 204 без тела
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
		userService.deleteUser(id);
		return ResponseEntity.noContent().build();
	}
}
