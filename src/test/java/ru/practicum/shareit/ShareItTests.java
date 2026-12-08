package ru.practicum.shareit;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.exceptions.ConflictException;
import ru.practicum.shareit.exceptions.NotFoundException;
import ru.practicum.shareit.exceptions.ValidException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.repository.ItemRepositoryImpl;
import ru.practicum.shareit.item.service.ItemServiceImpl;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.repository.UserRepositoryImpl;
import ru.practicum.shareit.user.service.UserServiceImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShareItServiceTest {

	private static final ValidatorFactory VALIDATOR_FACTORY =
			Validation.buildDefaultValidatorFactory();

	private UserServiceImpl userService;
	private ItemServiceImpl itemService;

	@BeforeEach
	void setUp() {
		UserRepositoryImpl userRepository = new UserRepositoryImpl();
		ItemRepositoryImpl itemRepository = new ItemRepositoryImpl();

		userService = new UserServiceImpl(
				userRepository,
				VALIDATOR_FACTORY.getValidator()
		);

		itemService = new ItemServiceImpl(
				itemRepository,
				userRepository
		);
	}

	@AfterAll
	static void closeValidatorFactory() {
		VALIDATOR_FACTORY.close();
	}

	// ---------- Пользователи: 10 тестов ----------

	@Test
	void shouldCreateAndGetUser() {
		UserDto created = createUser("Максим", "max@mail.ru");

		UserDto found = userService.getUser(created.getId());

		assertNotNull(created.getId());
		assertEquals(created.getId(), found.getId());
		assertEquals("Максим", found.getName());
		assertEquals("max@mail.ru", found.getEmail());
	}

	@Test
	void shouldRejectDuplicateEmailOnCreation() {
		createUser("Максим", "max@mail.ru");

		assertThrows(
				ConflictException.class,
				() -> createUser("Иван", "max@mail.ru")
		);
	}

	@Test
	void shouldUpdateEmailAndPreserveName() {
		UserDto created = createUser("Максим", "old@mail.ru");
		User changes = newUser(null, "new@mail.ru");

		userService.updateUser(created.getId(), changes);

		UserDto found = userService.getUser(created.getId());

		assertEquals(created.getId(), found.getId());
		assertEquals("Максим", found.getName());
		assertEquals("new@mail.ru", found.getEmail());
	}

	@Test
	void shouldUpdateNameAndPreserveEmail() {
		UserDto created = createUser("Максим", "max@mail.ru");
		User changes = newUser("Иван", null);

		userService.updateUser(created.getId(), changes);

		UserDto found = userService.getUser(created.getId());

		assertEquals("Иван", found.getName());
		assertEquals("max@mail.ru", found.getEmail());
	}

	@Test
	void shouldRejectDuplicateEmailOnUpdateWithoutChangingUser() {
		UserDto first = createUser("Максим", "max@mail.ru");
		createUser("Иван", "ivan@mail.ru");

		User changes = newUser("Новое имя", "ivan@mail.ru");

		assertThrows(
				ConflictException.class,
				() -> userService.updateUser(first.getId(), changes)
		);

		UserDto found = userService.getUser(first.getId());

		assertEquals("Максим", found.getName());
		assertEquals("max@mail.ru", found.getEmail());
	}

	@Test
	void shouldAllowUpdatingUserWithOwnEmail() {
		UserDto created = createUser("Максим", "max@mail.ru");
		User changes = newUser("Новое имя", "max@mail.ru");

		UserDto updated = userService.updateUser(
				created.getId(), changes);

		assertEquals("Новое имя", updated.getName());
		assertEquals("max@mail.ru", updated.getEmail());
	}

	@Test
	void shouldRejectInvalidEmailWithoutChangingUser() {
		UserDto created = createUser("Максим", "max@mail.ru");
		User changes = newUser("Новое имя", "invalid-email");

		assertThrows(
				ValidException.class,
				() -> userService.updateUser(created.getId(), changes)
		);

		UserDto found = userService.getUser(created.getId());

		assertEquals("Максим", found.getName());
		assertEquals("max@mail.ru", found.getEmail());
	}

	@Test
	void shouldRejectGettingUnknownUser() {
		assertThrows(
				NotFoundException.class,
				() -> userService.getUser(999L)
		);
	}

	@Test
	void shouldDeleteUser() {
		UserDto created = createUser("Максим", "max@mail.ru");

		userService.deleteUser(created.getId());

		assertThrows(
				NotFoundException.class,
				() -> userService.getUser(created.getId())
		);
	}

	@Test
	void shouldRejectDeletingUnknownUser() {
		assertThrows(
				NotFoundException.class,
				() -> userService.deleteUser(999L)
		);
	}

	// ---------- Вещи: 10 тестов ----------

	@Test
	void shouldCreateItemWithOwnerFromHeader() {
		UserDto owner = createUser("Максим", "max@mail.ru");
		UserDto another = createUser("Иван", "ivan@mail.ru");

		ItemDto input = newItem("Дрель", "Ударная дрель", true);

		// Переданный в JSON владелец должен игнорироваться.
		User fakeOwner = new User();
		fakeOwner.setId(another.getId());
		input.setOwner(fakeOwner);

		ItemDto created = itemService.createItem(owner.getId(), input);
		ItemDto found = itemService.getUserItem(created.getId());

		assertNotNull(created.getId());
		assertEquals(created.getId(), found.getId());
		assertEquals("Дрель", found.getName());
		assertEquals("Ударная дрель", found.getDescription());
		assertEquals(Boolean.TRUE, found.getAvailable());
		assertEquals(owner.getId(), found.getOwner().getId());
	}

	@Test
	void shouldRejectCreatingItemForUnknownUser() {
		ItemDto input = newItem("Дрель", "Описание", true);

		assertThrows(
				NotFoundException.class,
				() -> itemService.createItem(999L, input)
		);
	}

	@Test
	void shouldUpdateAllEditableItemFields() {
		UserDto owner = createUser("Максим", "max@mail.ru");

		ItemDto created = itemService.createItem(
				owner.getId(),
				newItem("Дрель", "Старое описание", true)
		);

		ItemDto changes = newItem(
				"Отвертка", "Новое описание", false);

		itemService.updateItem(owner.getId(), created.getId(), changes);

		ItemDto found = itemService.getUserItem(created.getId());

		assertEquals(created.getId(), found.getId());
		assertEquals("Отвертка", found.getName());
		assertEquals("Новое описание", found.getDescription());
		assertEquals(Boolean.FALSE, found.getAvailable());
		assertEquals(owner.getId(), found.getOwner().getId());
	}

	@Test
	void shouldUpdateAvailabilityAndPreserveOtherFields() {
		UserDto owner = createUser("Максим", "max@mail.ru");

		ItemDto created = itemService.createItem(
				owner.getId(),
				newItem("Дрель", "Ударная дрель", true)
		);

		ItemDto changes = new ItemDto();
		changes.setAvailable(false);

		itemService.updateItem(owner.getId(), created.getId(), changes);

		ItemDto found = itemService.getUserItem(created.getId());

		assertEquals("Дрель", found.getName());
		assertEquals("Ударная дрель", found.getDescription());
		assertEquals(Boolean.FALSE, found.getAvailable());
	}

	@Test
	void shouldRejectUpdatingAnotherUsersItem() {
		UserDto owner = createUser("Максим", "max@mail.ru");
		UserDto another = createUser("Иван", "ivan@mail.ru");

		ItemDto created = itemService.createItem(
				owner.getId(),
				newItem("Дрель", "Описание", true)
		);

		ItemDto changes = new ItemDto();
		changes.setName("Новое название");

		assertThrows(
				NotFoundException.class,
				() -> itemService.updateItem(
						another.getId(), created.getId(), changes)
		);

		ItemDto found = itemService.getUserItem(created.getId());

		assertEquals("Дрель", found.getName());
		assertEquals(owner.getId(), found.getOwner().getId());
	}

	@Test
	void shouldRejectGettingUnknownItem() {
		assertThrows(
				NotFoundException.class,
				() -> itemService.getUserItem(999L)
		);
	}

	@Test
	void shouldReturnOnlyOwnersItems() {
		UserDto owner = createUser("Максим", "max@mail.ru");
		UserDto another = createUser("Иван", "ivan@mail.ru");

		ItemDto first = itemService.createItem(
				owner.getId(),
				newItem("Дрель", "Описание", true)
		);

		itemService.createItem(
				another.getId(),
				newItem("Пила", "Чужая вещь", true)
		);

		ItemDto second = itemService.createItem(
				owner.getId(),
				newItem("Молоток", "Описание", false)
		);

		List<ItemDto> result =
				itemService.getAllUserItems(owner.getId());

		assertEquals(2, result.size());
		assertEquals(
				List.of(first.getId(), second.getId()),
				result.stream().map(ItemDto::getId).toList()
		);
	}

	@Test
	void shouldSearchByNameIgnoringCaseAndExcludeUnavailableItems() {
		UserDto owner = createUser("Максим", "max@mail.ru");

		ItemDto expected = itemService.createItem(
				owner.getId(),
				newItem("Ударная дрель", "Для ремонта", true)
		);

		itemService.createItem(
				owner.getId(),
				newItem("Дрель запасная", "Для ремонта", false)
		);

		itemService.createItem(
				owner.getId(),
				newItem("Молоток", "Для гвоздей", true)
		);

		List<ItemDto> result = itemService.searchItem("ДРЕЛ");

		assertEquals(1, result.size());
		assertEquals(expected.getId(), result.get(0).getId());
	}

	@Test
	void shouldSearchByDescriptionIgnoringCase() {
		UserDto owner = createUser("Максим", "max@mail.ru");

		ItemDto expected = itemService.createItem(
				owner.getId(),
				newItem("Инструмент", "Аккумуляторная отвертка", true)
		);

		itemService.createItem(
				owner.getId(),
				newItem("Другой инструмент", "Ручная пила", true)
		);

		List<ItemDto> result = itemService.searchItem("ОТВЕРТ");

		assertEquals(1, result.size());
		assertEquals(expected.getId(), result.get(0).getId());
	}

	@Test
	void shouldReturnEmptyListForBlankSearch() {
		UserDto owner = createUser("Максим", "max@mail.ru");

		itemService.createItem(
				owner.getId(),
				newItem("Дрель", "Для ремонта", true)
		);

		assertTrue(itemService.searchItem("").isEmpty());
		assertTrue(itemService.searchItem("   ").isEmpty());
	}

	// ---------- Вспомогательные методы ----------

	private UserDto createUser(String name, String email) {
		return userService.createUser(newUser(name, email));
	}

	private User newUser(String name, String email) {
		User user = new User();
		user.setName(name);
		user.setEmail(email);
		return user;
	}

	private ItemDto newItem(
			String name,
			String description,
			Boolean available) {

		ItemDto item = new ItemDto();
		item.setName(name);
		item.setDescription(description);
		item.setAvailable(available);
		return item;
	}
}