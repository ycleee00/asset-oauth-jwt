package com.hello.asset.infrastructure.security.oauth.service;

import com.hello.asset.domain.user.model.SocialType;
import com.hello.asset.domain.user.model.User;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;
import com.hello.asset.domain.user.repository.UserRepository;
import com.hello.asset.infrastructure.common.utils.IdUtils;
import com.hello.asset.infrastructure.security.jwt.dto.OAuth2UserDto;
import com.hello.asset.infrastructure.security.oauth.model.CustomOAuth2User;
import com.hello.asset.infrastructure.security.oauth.model.OAuth2Response;
import com.hello.asset.infrastructure.security.oauth.model.client.GithubResponse;
import com.hello.asset.infrastructure.security.oauth.model.client.GoogleResponse;
import com.hello.asset.infrastructure.security.oauth.model.client.KakaoResponse;
import com.hello.asset.infrastructure.security.oauth.model.client.NaverResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    private static final int MAX_RETRY = 5;

    /**
     * OAuth2 Provider로부터 사용자 정보를 로드하고 CustomOAuth2User 생성
     * 신규 사용자인 경우 자동으로 회원가입 처리
     *
     * @param userRequest OAuth2 사용자 요청 정보
     * @return CustomOAuth2User 객체
     * @throws OAuth2AuthenticationException OAuth2 인증 실패 시
     */
    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        OAuth2Response oAuth2Response = toOAuth2Response(registrationId, oAuth2User);

        String subjectIdString = oAuth2Response.getSubject();
        SubjectId subjectId = SubjectId.from(subjectIdString);

        User user = userRepository.findBySubjectId(subjectId)
                .orElseGet(() -> registerUserWithRetry(subjectId, oAuth2Response));

        return new CustomOAuth2User(OAuth2UserDto.of(user));
    }

    /**
     * OAuth2 Provider별로 응답 데이터를 매핑
     *
     * @param registrationId OAuth2 Provider 식별자
     * @param oAuth2User     OAuth2User 객체
     * @return 변환된 OAuth2Response 객체
     */
    private OAuth2Response toOAuth2Response(String registrationId, OAuth2User oAuth2User) {
        SocialType socialType = SocialType.of(registrationId);

        return switch (socialType) {
            case GITHUB -> new GithubResponse(oAuth2User.getAttributes());
            case GOOGLE -> new GoogleResponse(oAuth2User.getAttributes());
            case KAKAO -> new KakaoResponse(oAuth2User.getAttributes());
            case NAVER -> new NaverResponse(oAuth2User.getAttributes());
        };
    }

    /**
     * 사용자를 등록하며 ENO 충돌 시 재시도
     * SHA-256 해시 충돌 방지를 위해 최대 5회 재시도
     *
     * @param subjectId      OAuth2 Subject ID (값 객체)
     * @param oAuth2Response OAuth2 응답 데이터
     * @return 생성된 User
     * @throws IllegalStateException 최대 재시도 횟수 초과 시
     */
    private User registerUserWithRetry(SubjectId subjectId, OAuth2Response oAuth2Response) {
        for (int attempt = 1; attempt <= MAX_RETRY; attempt++) {
            try {
                String enoString = IdUtils.generateEno(subjectId.getValue() + (attempt == 1 ? "" : ":" + (attempt - 1)));
                Eno eno = Eno.of(enoString);

                User user = User.createWithDefaultRoles(subjectId, oAuth2Response.getName(), oAuth2Response.getEmail(), eno);

                return userRepository.save(user);
            } catch (DataIntegrityViolationException e) {
                log.warn("ENO or SubjectId collision for subjectId: {}, attempt: {}/{}", subjectId.getValue(), attempt, MAX_RETRY);

                if (attempt == MAX_RETRY) {
                    throw new IllegalStateException(
                            String.format("Failed to register user after %d attempts: %s", MAX_RETRY, subjectId.getValue()), e
                    );
                }

                sleepWithBackoff(attempt);
            }
        }

        throw new IllegalStateException("Failed to register user: " + subjectId.getValue());
    }

    /**
     * Exponential backoff를 사용한 대기
     *
     * @param attempt 현재 시도 횟수
     * @throws IllegalStateException 대기 중 인터럽트 발생 시
     */
    private void sleepWithBackoff(int attempt) {
        try {
            Thread.sleep(10L * attempt);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("User registration interrupted", e);
        }
    }
}
