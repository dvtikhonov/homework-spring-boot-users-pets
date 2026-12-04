package tikhonov.dev;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tikhonov.dev.dto.CreatePetRequest;
import tikhonov.dev.dto.PetDto;
import tikhonov.dev.dto.UpdatePetRequest;
import tikhonov.dev.dto.UserDto;
import tikhonov.dev.dto.UserRequest;
import tikhonov.dev.model.User;
import tikhonov.dev.repository.PetRepository;
import tikhonov.dev.service.UserService;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Проверяет HTTP API через MockMvc и настоящие сервисы с коллекциями в памяти.
 * Владелец в тестах питомца создаётся сервисом только как подготовка данных.
 */
@SpringBootTest
@AutoConfigureMockMvc
class UsersAndPetsApiTest {

	private static final long MISSING_USER_ID = 999_999L;
	private static final long MISSING_PET_ID = 999_998L;

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JsonMapper json;

	@Autowired
	private UserService users;

	@Autowired
	private PetRepository pets;

	/**
	 * Создание пользователя возвращает 201, чтение по id — те же поля и пустой список питомцев.
	 */
	@Test
	void createAndGetUser() throws Exception {
		UserRequest request = new UserRequest("Pavel", "pavel@example.com", 25);
		UserDto user = postUser(request);

		assertEquals(request.name(), user.name());
		assertEquals(request.email(), user.email());
		assertEquals(request.age(), user.age());
		assertNotNull(user.id());
		assertTrue(user.pets().isEmpty());

		mvc.perform(get("/users/" + user.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(user.id()))
				.andExpect(jsonPath("$.name").value(request.name()))
				.andExpect(jsonPath("$.email").value(request.email()))
				.andExpect(jsonPath("$.age").value(request.age()))
				.andExpect(jsonPath("$.pets").isEmpty());
	}

	/**
	 * Созданный питомец появляется в списке владельца.
	 */
	@Test
	void createPetAppearsOnOwner() throws Exception {
		User owner = createOwner("pavel-pets@example.com");
		CreatePetRequest request = new CreatePetRequest("Barsik", owner.id());
		PetDto pet = postPet(request);

		assertEquals(request.name(), pet.name());
		assertEquals(owner.id(), pet.userId());

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pets[0].id").value(pet.id()))
				.andExpect(jsonPath("$.pets[0].name").value(request.name()));
	}

	/**
	 * После удаления питомца список владельца пуст, а повторное чтение питомца даёт 404.
	 */
	@Test
	void deletePetDisappearsFromOwner() throws Exception {
		User owner = createOwner("pavel-delete@example.com");
		PetDto pet = postPet(new CreatePetRequest("Barsik", owner.id()));

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(jsonPath("$.pets[0].id").value(pet.id()));

		mvc.perform(delete("/pets/" + pet.id()))
				.andExpect(status().isNoContent());

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pets").isEmpty());

		mvc.perform(get("/pets/" + pet.id()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Not Found"));
	}

	/**
	 * Удаление владельца возвращает 204 и удаляет его питомцев. Повторное чтение обоих даёт 404.
	 */
	@Test
	void deleteOwnerRemovesPets() throws Exception {
		UserDto owner = postUser(new UserRequest("Pavel", "pavel-delete-owner@example.com", 25));
		PetDto first = postPet(new CreatePetRequest("Barsik", owner.id()));
		PetDto second = postPet(new CreatePetRequest("Murzik", owner.id()));

		mvc.perform(delete("/users/" + owner.id()))
				.andExpect(status().isNoContent());

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Not Found"));

		mvc.perform(get("/pets/" + first.id()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Not Found"));

		mvc.perform(get("/pets/" + second.id()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Not Found"));

		assertTrue(pets.findByUserId(owner.id()).isEmpty());
	}

	/**
	 * Новая кличка видна и у питомца, и в списке владельца. Владелец при этом не меняется.
	 */
	@Test
	void renamePetIsVisibleOnOwner() throws Exception {
		User owner = createOwner("pavel-rename@example.com");
		PetDto pet = postPet(new CreatePetRequest("Barsik", owner.id()));
		UpdatePetRequest rename = new UpdatePetRequest("Murzik");

		mvc.perform(put("/pets/" + pet.id())
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(rename)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(pet.id()))
				.andExpect(jsonPath("$.name").value(rename.name()))
				.andExpect(jsonPath("$.userId").value(owner.id()));

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pets[0].id").value(pet.id()))
				.andExpect(jsonPath("$.pets[0].name").value(rename.name()));
	}

	/**
	 * Обновление пользователя меняет его поля и оставляет уже созданного питомца.
	 */
	@Test
	void updateUserKeepsPets() throws Exception {
		UserDto owner = postUser(new UserRequest("Pavel", "pavel-update@example.com", 25));
		PetDto pet = postPet(new CreatePetRequest("Barsik", owner.id()));
		UserRequest updateRequest = new UserRequest("Pavel Updated", "pavel-updated@example.com", 30);

		mvc.perform(put("/users/" + owner.id())
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(updateRequest)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(updateRequest.name()))
				.andExpect(jsonPath("$.email").value(updateRequest.email()))
				.andExpect(jsonPath("$.age").value(updateRequest.age()))
				.andExpect(jsonPath("$.pets[0].id").value(pet.id()))
				.andExpect(jsonPath("$.pets[0].name").value(pet.name()));
	}

	/**
	 * Неверные поля дают 400 и единый DTO ошибки. Сохранённый пользователь при этом не меняется.
	 */
	@Test
	void invalidFieldsReturnBadRequestAndKeepData() throws Exception {
		UserRequest valid = new UserRequest("Pavel", "pavel-invalid@example.com", 25);
		UserDto user = postUser(valid);

		UserRequest invalid = new UserRequest(" ", "not-an-email", -1);
		mvc.perform(put("/users/" + user.id())
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(invalid)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Bad Request"))
				.andExpect(jsonPath("$.detailedMessage").value("Проверьте поля запроса"))
				.andExpect(jsonPath("$.errorTime").exists());

		mvc.perform(get("/users/" + user.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(valid.name()))
				.andExpect(jsonPath("$.email").value(valid.email()))
				.andExpect(jsonPath("$.age").value(valid.age()))
				.andExpect(jsonPath("$.pets").isEmpty());

		CreatePetRequest invalidPet = new CreatePetRequest(" ", 0L);
		mvc.perform(post("/pets")
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(invalidPet)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Bad Request"));
	}

	/**
	 * Положительный, но неизвестный владелец даёт 404. Питомец при этом не создаётся.
	 */
	@Test
	void missingOwnerReturnsNotFound() throws Exception {
		CreatePetRequest request = new CreatePetRequest("Barsik", MISSING_USER_ID);

		mvc.perform(post("/pets")
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(request)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Not Found"))
				.andExpect(jsonPath("$.detailedMessage").value("Пользователь с id " + MISSING_USER_ID + " не найден"))
				.andExpect(jsonPath("$.errorTime").exists());

		assertTrue(pets.findByUserId(MISSING_USER_ID).isEmpty());
	}

	/**
	 * Чтение питомца по id возвращает его кличку и владельца.
	 */
	@Test
	void getPetById() throws Exception {
		User owner = createOwner("pavel-get-pet@example.com");
		PetDto pet = postPet(new CreatePetRequest("Barsik", owner.id()));

		mvc.perform(get("/pets/" + pet.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(pet.id()))
				.andExpect(jsonPath("$.name").value(pet.name()))
				.andExpect(jsonPath("$.userId").value(owner.id()));
	}

	/**
	 * Список пользователей отдаёт только id и имя, без почты и питомцев.
	 */
	@Test
	void getAllUsersReturnsShortList() throws Exception {
		UserDto user = postUser(new UserRequest("Pavel", "pavel-list@example.com", 25));

		mvc.perform(get("/users"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == " + user.id() + ")].name", hasItem(user.name())))
				.andExpect(jsonPath("$[?(@.id == " + user.id() + ")].email").isEmpty())
				.andExpect(jsonPath("$[?(@.id == " + user.id() + ")].pets").isEmpty());
	}

	/**
	 * Возраст ноль допустим.
	 */
	@Test
	void zeroAgeIsAccepted() throws Exception {
		UserRequest request = new UserRequest("Pavel", "pavel-zero@example.com", 0);
		UserDto user = postUser(request);

		assertEquals(0, user.age());
		mvc.perform(get("/users/" + user.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.age").value(0));
	}

	/**
	 * Неизвестный пользователь даёт 404 на чтении, обновлении и удалении. Другой пользователь не меняется.
	 */
	@Test
	void missingUserReturnsNotFound() throws Exception {
		UserDto existing = postUser(new UserRequest("Pavel", "pavel-stays@example.com", 25));
		UserRequest update = new UserRequest("Other", "other@example.com", 40);

		mvc.perform(get("/users/" + MISSING_USER_ID))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Not Found"))
				.andExpect(jsonPath("$.detailedMessage").value("Пользователь с id " + MISSING_USER_ID + " не найден"));

		mvc.perform(put("/users/" + MISSING_USER_ID)
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(update)))
				.andExpect(status().isNotFound());

		mvc.perform(delete("/users/" + MISSING_USER_ID))
				.andExpect(status().isNotFound());

		mvc.perform(get("/users/" + existing.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(existing.name()))
				.andExpect(jsonPath("$.email").value(existing.email()))
				.andExpect(jsonPath("$.age").value(existing.age()));
	}

	/**
	 * Неизвестный питомец даёт 404 на чтении, переименовании и удалении. Другой питомец не меняется.
	 */
	@Test
	void missingPetReturnsNotFound() throws Exception {
		User owner = createOwner("pavel-pet-stays@example.com");
		PetDto existing = postPet(new CreatePetRequest("Barsik", owner.id()));

		mvc.perform(get("/pets/" + MISSING_PET_ID))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Not Found"))
				.andExpect(jsonPath("$.detailedMessage").value("Питомец с id " + MISSING_PET_ID + " не найден"));

		mvc.perform(put("/pets/" + MISSING_PET_ID)
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(new UpdatePetRequest("Rex"))))
				.andExpect(status().isNotFound());

		mvc.perform(delete("/pets/" + MISSING_PET_ID))
				.andExpect(status().isNotFound());

		mvc.perform(get("/pets/" + existing.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(existing.name()))
				.andExpect(jsonPath("$.userId").value(owner.id()));
	}

	/**
	 * Неверное создание пользователя даёт 400, и новая запись не появляется.
	 */
	@Test
	void invalidUserIsNotCreated() throws Exception {
		int before = users.getAllUsers().size();
		UserRequest invalid = new UserRequest(" ", "not-an-email", -1);

		mvc.perform(post("/users")
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(invalid)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Bad Request"))
				.andExpect(jsonPath("$.detailedMessage").value("Проверьте поля запроса"));

		assertEquals(before, users.getAllUsers().size());
	}

	/**
	 * Пустая кличка при обновлении даёт 400, прежнее имя остаётся и у питомца, и у владельца.
	 */
	@Test
	void blankPetNameDoesNotRename() throws Exception {
		User owner = createOwner("pavel-blank-name@example.com");
		PetDto pet = postPet(new CreatePetRequest("Barsik", owner.id()));

		mvc.perform(put("/pets/" + pet.id())
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(new UpdatePetRequest(" "))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Bad Request"));

		mvc.perform(get("/pets/" + pet.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(pet.name()));

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(jsonPath("$.pets[0].name").value(pet.name()));
	}

	/**
	 * Отрицательный или отсутствующий userId даёт 400. У существующего владельца список питомцев не растёт.
	 */
	@Test
	void invalidOwnerIdIsRejected() throws Exception {
		User owner = createOwner("pavel-bad-owner@example.com");

		mvc.perform(post("/pets")
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(new CreatePetRequest("Barsik", -1L))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Bad Request"));

		mvc.perform(post("/pets")
						.contentType(APPLICATION_JSON)
						.content("{\"name\":\"Barsik\"}"))
				.andExpect(status().isBadRequest());

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pets").isEmpty());
	}

	/**
	 * Пустое тело и нечисловой id в пути дают 400.
	 */
	@Test
	void malformedRequestReturnsBadRequest() throws Exception {
		mvc.perform(post("/users")
						.contentType(APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Bad Request"))
				.andExpect(jsonPath("$.detailedMessage").value("Проверьте поля запроса"));

		mvc.perform(get("/users/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Bad Request"));
	}

	/**
	 * Удаление одного питомца оставляет второго в списке владельца.
	 */
	@Test
	void deletingOnePetKeepsTheOther() throws Exception {
		User owner = createOwner("pavel-two-pets@example.com");
		PetDto first = postPet(new CreatePetRequest("Barsik", owner.id()));
		PetDto second = postPet(new CreatePetRequest("Murzik", owner.id()));

		mvc.perform(delete("/pets/" + first.id()))
				.andExpect(status().isNoContent());

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pets.length()").value(1))
				.andExpect(jsonPath("$.pets[0].id").value(second.id()))
				.andExpect(jsonPath("$.pets[0].name").value(second.name()));

		mvc.perform(get("/pets/" + second.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value(second.name()));
	}

	/**
	 * Переименование одного питомца не меняет кличку второго.
	 */
	@Test
	void renamingOnePetKeepsTheOther() throws Exception {
		User owner = createOwner("pavel-rename-one@example.com");
		PetDto first = postPet(new CreatePetRequest("Barsik", owner.id()));
		PetDto second = postPet(new CreatePetRequest("Murzik", owner.id()));
		UpdatePetRequest rename = new UpdatePetRequest("Rex");

		mvc.perform(put("/pets/" + first.id())
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(rename)))
				.andExpect(status().isOk());

		mvc.perform(get("/users/" + owner.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pets[0].id").value(first.id()))
				.andExpect(jsonPath("$.pets[0].name").value(rename.name()))
				.andExpect(jsonPath("$.pets[1].id").value(second.id()))
				.andExpect(jsonPath("$.pets[1].name").value(second.name()));
	}

	/**
	 * Удаление одного владельца не трогает питомца другого.
	 */
	@Test
	void deletingOneOwnerKeepsAnotherOwnersPet() throws Exception {
		UserDto first = postUser(new UserRequest("Pavel", "pavel-owner-a@example.com", 25));
		PetDto firstPet = postPet(new CreatePetRequest("Barsik", first.id()));
		UserDto second = postUser(new UserRequest("Olga", "olga-owner-b@example.com", 30));
		PetDto secondPet = postPet(new CreatePetRequest("Murzik", second.id()));

		mvc.perform(delete("/users/" + first.id()))
				.andExpect(status().isNoContent());

		mvc.perform(get("/users/" + first.id()))
				.andExpect(status().isNotFound());
		mvc.perform(get("/pets/" + firstPet.id()))
				.andExpect(status().isNotFound());

		mvc.perform(get("/users/" + second.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pets[0].id").value(secondPet.id()))
				.andExpect(jsonPath("$.pets[0].name").value(secondPet.name()));
		mvc.perform(get("/pets/" + secondPet.id()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value(second.id()));
	}

	/**
	 * Готовит владельца через сервис. Почта передаётся снаружи: хранилище общее для всех тестов класса.
	 *
	 * @param email почта владельца
	 * @return сохранённый пользователь
	 */
	private User createOwner(String email) {
		return users.createUser(new User(null, "Pavel", email, 25, List.of()));
	}

	/**
	 * Создаёт пользователя и возвращает тело ответа. Статус 201 проверяется здесь, поля ответа — в тесте.
	 *
	 * @param request имя, почта и возраст
	 * @return созданный пользователь
	 */
	private UserDto postUser(UserRequest request) throws Exception {
		String body = mvc.perform(post("/users")
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return json.readValue(body, UserDto.class);
	}

	/**
	 * Создаёт питомца и возвращает тело ответа. Статус 201 проверяется здесь, поля ответа — в тесте.
	 *
	 * @param request кличка и идентификатор владельца
	 * @return созданный питомец
	 */
	private PetDto postPet(CreatePetRequest request) throws Exception {
		String body = mvc.perform(post("/pets")
						.contentType(APPLICATION_JSON)
						.content(json.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return json.readValue(body, PetDto.class);
	}
}
