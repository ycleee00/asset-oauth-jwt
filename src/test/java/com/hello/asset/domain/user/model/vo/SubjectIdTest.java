package com.hello.asset.domain.user.model.vo;

import com.hello.asset.domain.user.model.SocialType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("SubjectId 값 객체 테스트")
class SubjectIdTest {

    @Test
    @DisplayName("provider와 providerId로 SubjectId 객체를 생성할 수 있다")
    void of_shouldCreateSubjectIdWithProviderAndProviderId() {
        // given
        SocialType provider = SocialType.GITHUB;
        String providerId = "12345";

        // when
        SubjectId subjectId = SubjectId.of(provider, providerId);

        // then
        assertThat(subjectId).isNotNull();
        assertThat(subjectId.getProvider()).isEqualTo(provider);
        assertThat(subjectId.getProviderId()).isEqualTo(providerId);
        assertThat(subjectId.getValue()).isEqualTo("github::12345");
        assertThat(subjectId.toString()).isEqualTo("github::12345");
    }

    @Test
    @DisplayName("문자열로부터 SubjectId 객체를 파싱할 수 있다")
    void from_shouldParseSubjectIdFromString() {
        // given
        String raw = "google::67890";

        // when
        SubjectId subjectId = SubjectId.from(raw);

        // then
        assertThat(subjectId).isNotNull();
        assertThat(subjectId.getProvider()).isEqualTo(SocialType.GOOGLE);
        assertThat(subjectId.getProviderId()).isEqualTo("67890");
        assertThat(subjectId.getValue()).isEqualTo("google::67890");
    }

    @Test
    @DisplayName("대소문자 구분 없이 문자열로부터 SubjectId 객체를 파싱할 수 있다")
    void from_shouldParseSubjectIdCaseInsensitive() {
        // given
        String raw = "KAKAO::abcdef";

        // when
        SubjectId subjectId = SubjectId.from(raw);

        // then
        assertThat(subjectId.getProvider()).isEqualTo(SocialType.KAKAO);
        assertThat(subjectId.getProviderId()).isEqualTo("abcdef");
        assertThat(subjectId.getValue()).isEqualTo("kakao::abcdef");
    }

    @Test
    @DisplayName("모든 SocialType으로 SubjectId 객체를 생성할 수 있다")
    void of_shouldCreateSubjectIdWithAllSocialTypes() {
        // when & then
        assertThat(SubjectId.of(SocialType.GITHUB, "id1").getValue()).isEqualTo("github::id1");
        assertThat(SubjectId.of(SocialType.GOOGLE, "id2").getValue()).isEqualTo("google::id2");
        assertThat(SubjectId.of(SocialType.KAKAO, "id3").getValue()).isEqualTo("kakao::id3");
        assertThat(SubjectId.of(SocialType.NAVER, "id4").getValue()).isEqualTo("naver::id4");
    }

    @Test
    @DisplayName("동일한 값을 가진 두 SubjectId 객체는 동등하다")
    void equals_shouldReturnTrueForSameValue() {
        // given
        SubjectId subjectId1 = SubjectId.of(SocialType.GITHUB, "12345");
        SubjectId subjectId2 = SubjectId.of(SocialType.GITHUB, "12345");

        // when & then
        assertThat(subjectId1).isEqualTo(subjectId2);
        assertThat(subjectId1.hashCode()).isEqualTo(subjectId2.hashCode());
    }

    @Test
    @DisplayName("다른 provider를 가진 두 SubjectId 객체는 동등하지 않다")
    void equals_shouldReturnFalseForDifferentProvider() {
        // given
        SubjectId subjectId1 = SubjectId.of(SocialType.GITHUB, "12345");
        SubjectId subjectId2 = SubjectId.of(SocialType.GOOGLE, "12345");

        // when & then
        assertThat(subjectId1).isNotEqualTo(subjectId2);
    }

    @Test
    @DisplayName("다른 providerId를 가진 두 SubjectId 객체는 동등하지 않다")
    void equals_shouldReturnFalseForDifferentProviderId() {
        // given
        SubjectId subjectId1 = SubjectId.of(SocialType.GITHUB, "12345");
        SubjectId subjectId2 = SubjectId.of(SocialType.GITHUB, "67890");

        // when & then
        assertThat(subjectId1).isNotEqualTo(subjectId2);
    }

    @Test
    @DisplayName("null provider로 SubjectId 객체를 생성하면 예외가 발생한다")
    void of_shouldThrowExceptionWhenProviderIsNull() {
        // when & then
        assertThatThrownBy(() -> SubjectId.of(null, "12345"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SubjectId provider cannot be null");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("null, 빈 문자열 또는 공백 providerId로 SubjectId 객체를 생성하면 예외가 발생한다")
    void of_shouldThrowExceptionWhenProviderIdIsNullOrBlank(String invalidProviderId) {
        // when & then
        assertThatThrownBy(() -> SubjectId.of(SocialType.GITHUB, invalidProviderId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SubjectId providerId cannot be null or blank");
    }

    @Test
    @DisplayName("null 문자열로부터 SubjectId를 파싱하면 예외가 발생한다")
    void from_shouldThrowExceptionWhenRawIsNull() {
        // when & then
        assertThatThrownBy(() -> SubjectId.from(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SubjectId raw value cannot be null");
    }

    @ParameterizedTest
    @ValueSource(strings = {"github", "github:", "github::", "::12345", "github::12345::extra"})
    @DisplayName("잘못된 형식의 문자열로부터 SubjectId를 파싱하면 예외가 발생한다")
    void from_shouldThrowExceptionWhenFormatIsInvalid(String invalidRaw) {
        // when & then
        assertThatThrownBy(() -> SubjectId.from(invalidRaw))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("알 수 없는 provider로 파싱하면 예외가 발생한다")
    void from_shouldThrowExceptionWhenProviderIsUnknown() {
        // when & then
        assertThatThrownBy(() -> SubjectId.from("facebook::12345"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}