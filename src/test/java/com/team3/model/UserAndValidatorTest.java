package com.team3.model;

import com.team3.validation.UserValidator;
import com.team3.validation.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserAndValidatorTest {

    @Test
    void validatorAcceptsValidFieldsAndRejectsInvalid() {
        assertTrue(UserValidator.isValidId(1));
        assertFalse(UserValidator.isValidId(0));
        assertFalse(UserValidator.isValidId(-10));

        assertTrue(UserValidator.isValidName("Алексей"));
        assertTrue(UserValidator.isValidName("Ivan Petrov-2"));
        assertFalse(UserValidator.isValidName("1Ivan"));
        assertFalse(UserValidator.isValidName("A"));
        assertFalse(UserValidator.isValidName("   "));
        assertFalse(UserValidator.isValidName(null));

        assertTrue(UserValidator.isValidPassword("secret12"));
        assertFalse(UserValidator.isValidPassword("12345"));
        assertFalse(UserValidator.isValidPassword("pass word"));
        assertFalse(UserValidator.isValidPassword(null));

        assertTrue(UserValidator.isValidEmail("user.name+1@example.com"));
        assertFalse(UserValidator.isValidEmail("bad_email"));
        assertFalse(UserValidator.isValidEmail("user@domain"));
        assertFalse(UserValidator.isValidEmail(null));

        assertTrue(UserValidator.isValidLength(1));
        assertTrue(UserValidator.isValidLength(1_000_000));
        assertFalse(UserValidator.isValidLength(0));
        assertFalse(UserValidator.isValidLength(-5));
        assertFalse(UserValidator.isValidLength(1_000_001));
    }

    @Test
    void builderTrimsNameAndEmailAndEnforcesEqualsHashCode() {
        User u1 = User.builder()
                .id(10)
                .name("  Иван Петров  ")
                .password("qwerty123")
                .email("  ivan@gmail.com  ")
                .build();
        User u2 = User.builder()
                .id(10)
                .name("Иван Петров")
                .password("qwerty123")
                .email("ivan@gmail.com")
                .build();
        User u3 = User.builder()
                .id(11)
                .name("Анна")
                .password("abcdef12")
                .email("anna@yandex.ru")
                .build();

        assertEquals("Иван Петров", u1.getName());
        assertEquals("ivan@gmail.com", u1.getEmail());
        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
        assertNotEquals(u1, u3);
        assertNotEquals(u1, null);
        assertNotEquals(u1, "not a user");
    }

    @Test
    void builderThrowsValidationExceptionOnInvalidFields() {
        assertThrows(ValidationException.class, () ->
                User.builder().id(0).name("Иван").password("123456").email("a@b.ru").build());
        assertThrows(ValidationException.class, () ->
                User.builder().id(1).name("123").password("123456").email("a@b.ru").build());
        assertThrows(ValidationException.class, () ->
                User.builder().id(1).name("Иван").password("123").email("a@b.ru").build());
        assertThrows(ValidationException.class, () ->
                User.builder().id(1).name("Иван").password("123456").email("invalid").build());
    }

    @Test
    void searchResultValidatesArguments() {
        User user = User.builder().id(1).name("Иван").password("123456").email("a@b.ru").build();
        SearchResult sr1 = new SearchResult(user, 0);
        SearchResult sr2 = new SearchResult(user, 0);

        assertEquals(user, sr1.getTarget());
        assertEquals(0, sr1.getCount());
        assertEquals(sr1, sr2);
        assertEquals(sr1.hashCode(), sr2.hashCode());

        assertThrows(IllegalArgumentException.class, () -> new SearchResult(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new SearchResult(user, -1));
    }
}