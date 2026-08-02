package com.realestate.erp.validation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StrongPasswordValidatorTest {

    private final StrongPasswordValidator validator = new StrongPasswordValidator();

    @Test
    void acceptsStrongPassword() {
        assertThat(validator.isValid("ChangeMe@123", null)).isTrue();
    }

    @Test
    void rejectsWeakPassword() {
        assertThat(validator.isValid("password", null)).isFalse();
        assertThat(validator.isValid("Password1", null)).isFalse();
        assertThat(validator.isValid("SHORT1!", null)).isFalse();
    }
}
