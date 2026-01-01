package com.hello.asset.domain.user.model;

import com.hello.asset.domain.user.event.UserRoleAddedEvent;
import com.hello.asset.domain.user.event.UserRoleRemovedEvent;
import com.hello.asset.domain.user.exception.DuplicateRoleException;
import com.hello.asset.domain.user.exception.LastRoleRemovalException;
import com.hello.asset.domain.user.exception.RoleNotFoundException;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Getter
public class User {

    private Long idx;
    private SubjectId subjectId;
    private String name;
    private List<RoleType> roles;
    private String email;
    private Eno eno;
    private String createdEno;
    private String modifiedEno;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;

    /**
     * 도메인 이벤트 목록 (DB에 저장되지 않음)
     */
    private final List<Object> domainEvents = new ArrayList<>();

    @Builder
    public User(Long idx, SubjectId subjectId, String name, List<RoleType> roles, String email, Eno eno,
                String createdEno, String modifiedEno, LocalDateTime createdDate, LocalDateTime modifiedDate) {
        this.idx = idx;
        this.subjectId = subjectId;
        this.name = name;
        this.roles = roles != null ? new ArrayList<>(roles) : new ArrayList<>();
        this.email = email;
        this.eno = eno;
        this.createdEno = createdEno;
        this.modifiedEno = modifiedEno;
        this.createdDate = createdDate;
        this.modifiedDate = modifiedDate;
    }

    /**
     * 사용자에게 역할을 추가
     * 사용자는 동일한 역할을 중복으로 가질 수 없음
     *
     * @param role 추가할 역할
     * @throws DuplicateRoleException 이미 해당 역할을 보유한 경우
     * @throws IllegalArgumentException role이 null인 경우
     */
    public void addUserRole(RoleType role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        if (this.roles.contains(role)) {
            throw new DuplicateRoleException(
                String.format("User already has role: %s (eno: %s)", role.getName(), this.eno.getValue())
            );
        }

        this.roles.add(role);
        registerEvent(new UserRoleAddedEvent(this.eno.getValue(), role));
    }

    /**
     * 사용자로부터 역할을 제거
     * 사용자는 최소 1개 이상의 역할을 보유
     * 사용자가 보유하지 않은 역할은 제거할 수 없음
     *
     * @param role 제거할 역할
     * @throws LastRoleRemovalException 마지막 남은 역할을 제거하려는 경우
     * @throws RoleNotFoundException 해당 역할을 보유하지 않은 경우
     * @throws IllegalArgumentException role이 null인 경우
     */
    public void removeUserRole(RoleType role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        if (this.roles.size() <= 1) {
            throw new LastRoleRemovalException(
                String.format("Cannot remove last role: %s (eno: %s, user must have at least one role)",
                    role.getName(), this.eno.getValue())
            );
        }

        if (!this.roles.contains(role)) {
            throw new RoleNotFoundException(
                String.format("User does not have role: %s (eno: %s)", role.getName(), this.eno.getValue())
            );
        }

        this.roles.remove(role);
        registerEvent(new UserRoleRemovedEvent(this.eno.getValue(), role));
    }

    /**
     * 사용자가 특정 역할을 보유하고 있는지 확인
     *
     * @param role 확인할 역할
     * @return 역할을 보유한 경우 true, 그렇지 않으면 false
     */
    public boolean hasRole(RoleType role) {
        return this.roles.contains(role);
    }

    /**
     * 사용자가 관리자 권한을 가지고 있는지 확인
     *
     * @return ROLE_ADMIN을 보유한 경우 true, 그렇지 않으면 false
     */
    public boolean isAdmin() {
        return hasRole(RoleType.ROLE_ADMIN);
    }

    /**
     * 사용자가 보유한 역할의 개수를 반환
     *
     * @return 역할 개수
     */
    public int getRoleCount() {
        return this.roles.size();
    }

    /**
     * 도메인 이벤트를 등록
     *
     * @param event 등록할 도메인 이벤트
     */
    private void registerEvent(Object event) {
        this.domainEvents.add(event);
    }

    /**
     * 등록된 모든 도메인 이벤트를 반환
     * Infrastructure 계층(UserJpaEntity)에서 이 메서드를 사용하여 이벤트를 JPA Entity로 전달
     *
     * @return 도메인 이벤트 목록
     */
    public Collection<Object> getDomainEvents() {
        return new ArrayList<>(this.domainEvents);
    }

    /**
     * 도메인 이벤트 목록을 초기화
     * Infrastructure 계층(UserJpaEntity)에서 이벤트 발행 후 호출
     */
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    /**
     * 새로운 User 생성
     *
     * @param subjectId OAuth2 Provider에서 발급한 사용자 subject 식별자
     * @param name      사용자 이름
     * @param email     사용자 이메일
     * @param eno       사용자 고유번호
     * @return 생성된 User 객체
     */
    public static User create(SubjectId subjectId, String name, String email, Eno eno) {
        return User.builder()
                .subjectId(subjectId)
                .name(name)
                .email(email)
                .eno(eno)
                .build();
    }

    /**
     * 기본 역할이 할당된 새로운 User 생성
     * 초기 신규 사용자는 ROLE_ADMIN, ROLE_USER 역할을 가짐
     *
     * @param subjectId OAuth2 Provider에서 발급한 사용자 subject 식별자
     * @param name      사용자 이름
     * @param email     사용자 이메일
     * @param eno       사용자 고유번호
     * @return 기본 역할이 할당된 User 객체
     */
    public static User createWithDefaultRoles(SubjectId subjectId, String name, String email, Eno eno) {
        User user = User.create(subjectId, name, email, eno);
        user.addUserRole(RoleType.ROLE_USER);
        user.addUserRole(RoleType.ROLE_ADMIN);
        return user;
    }
}