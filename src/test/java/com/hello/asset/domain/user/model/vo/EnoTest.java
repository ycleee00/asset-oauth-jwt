package com.hello.asset.domain.user.model.vo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Eno 값 객체 테스트")
class EnoTest {

    @Test
    @DisplayName("유효한 eno 값으로 Eno 객체를 생성할 수 있다")
    void of_shouldCreateEnoWithValidValue() {
        // given
        String validEno = "abc123DEF456";

        // when
        Eno eno = Eno.of(validEno);

        // then
        assertThat(eno).isNotNull();
        assertThat(eno.getValue()).isEqualTo(validEno);
        assertThat(eno.toString()).isEqualTo(validEno);
    }

    @Test
    @DisplayName("동일한 값을 가진 두 Eno 객체는 동등하다")
    void equals_shouldReturnTrueForSameValue() {
        // given
        String value = "abc123DEF456";
        Eno eno1 = Eno.of(value);
        Eno eno2 = Eno.of(value);

        // when & then
        assertThat(eno1).isEqualTo(eno2);
        assertThat(eno1.hashCode()).isEqualTo(eno2.hashCode());
    }

    @Test
    @DisplayName("다른 값을 가진 두 Eno 객체는 동등하지 않다")
    void equals_shouldReturnFalseForDifferentValue() {
        // given
        Eno eno1 = Eno.of("abc123DEF456");
        Eno eno2 = Eno.of("xyz789GHI012");

        // when & then
        assertThat(eno1).isNotEqualTo(eno2);
        assertThat(eno1.hashCode()).isNotEqualTo(eno2.hashCode());
    }

    @Test
    @DisplayName("null 값으로 Eno 객체를 생성하면 예외가 발생한다")
    void of_shouldThrowExceptionWhenValueIsNull() {
        // when & then
        assertThatThrownBy(() -> Eno.of(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Eno value cannot be null");
    }

    @Test
    @DisplayName("빈 문자열로 Eno 객체를 생성하면 예외가 발생한다")
    void of_shouldThrowExceptionWhenValueIsEmpty() {
        // when & then
        assertThatThrownBy(() -> Eno.of(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Eno must be exactly 12 characters long");
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "abc123def45", "abc123DEF4567"})
    @DisplayName("12자리가 아닌 값으로 Eno 객체를 생성하면 예외가 발생한다")
    void of_shouldThrowExceptionWhenLengthIsNotTwelve(String invalidValue) {
        // when & then
        assertThatThrownBy(() -> Eno.of(invalidValue))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Eno must be exactly 12 characters long");
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc123!@#456", "abc 123 def ", "abc-123-def-"})
    @DisplayName("영숫자가 아닌 문자가 포함된 값으로 Eno 객체를 생성하면 예외가 발생한다")
    void of_shouldThrowExceptionWhenContainsNonAlphanumeric(String invalidValue) {
        // when & then
        assertThatThrownBy(() -> Eno.of(invalidValue))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Eno must contain only alphanumeric characters");
    }

    @Test
    @DisplayName("유효한 모든 영숫자 조합으로 Eno 객체를 생성할 수 있다")
    void of_shouldCreateEnoWithAllValidCharacters() {
        // given
        String allValidChars = "0aA1bB2cC3dD";

        // when
        Eno eno = Eno.of(allValidChars);

        // then
        assertThat(eno.getValue()).isEqualTo(allValidChars);
    }
}