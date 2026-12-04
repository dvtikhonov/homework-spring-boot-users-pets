package tikhonov.dev.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tikhonov.dev.converter.PetDtoConverter;
import tikhonov.dev.dto.CreatePetRequest;
import tikhonov.dev.dto.PetDto;
import tikhonov.dev.dto.UpdatePetRequest;
import tikhonov.dev.model.Pet;
import tikhonov.dev.service.PetService;

/**
 * HTTP-операции с питомцами. Контроллер только переводит запрос в модель и ответ в DTO.
 */
@RestController
@RequestMapping("/pets")
public class PetController {

	private final PetService petService;
	private final PetDtoConverter petDtoConverter;

	/**
	 * @param petService      сценарии питомца
	 * @param petDtoConverter перевод между DTO и моделью
	 */
	public PetController(PetService petService, PetDtoConverter petDtoConverter) {
		this.petService = petService;
		this.petDtoConverter = petDtoConverter;
	}

	/**
	 * Создаёт питомца у указанного владельца.
	 *
	 * @param request кличка и идентификатор владельца
	 * @return 201 и созданный питомец
	 */
	@PostMapping
	public ResponseEntity<PetDto> createPet(@RequestBody @Valid CreatePetRequest request) {
		Pet savedPet = petService.createPet(petDtoConverter.toPet(request));
		return ResponseEntity.status(HttpStatus.CREATED).body(petDtoConverter.toDto(savedPet));
	}

	/**
	 * Возвращает питомца.
	 *
	 * @param id идентификатор питомца
	 * @return 200 и питомец
	 */
	@GetMapping("/{id}")
	public ResponseEntity<PetDto> getPet(@PathVariable Long id) {
		return ResponseEntity.ok(petDtoConverter.toDto(petService.getPet(id)));
	}

	/**
	 * Меняет кличку питомца. Владелец остаётся прежним.
	 *
	 * @param id      идентификатор питомца
	 * @param request новая кличка
	 * @return 200 и обновлённый питомец
	 */
	@PutMapping("/{id}")
	public ResponseEntity<PetDto> updatePet(@PathVariable Long id, @RequestBody @Valid UpdatePetRequest request) {
		Pet updatedPet = petService.updatePet(id, petDtoConverter.toPet(request));
		return ResponseEntity.ok(petDtoConverter.toDto(updatedPet));
	}

	/**
	 * Удаляет питомца. Из списка владельца он тоже исчезает.
	 *
	 * @param id идентификатор питомца
	 * @return 204 без тела
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePet(@PathVariable Long id) {
		petService.deletePet(id);
		return ResponseEntity.noContent().build();
	}
}
