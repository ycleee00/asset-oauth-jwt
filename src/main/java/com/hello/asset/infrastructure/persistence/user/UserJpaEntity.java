package com.hello.asset.infrastructure.persistence.user;

import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;
import com.hello.asset.infrastructure.persistence.common.BaseEntity;
import com.hello.asset.infrastructure.persistence.user.converter.RoleTypeConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;
import org.springframework.data.domain.AfterDomainEventPublication;
import org.springframework.data.domain.DomainEvents;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "asset_user")
public class UserJpaEntity extends BaseEntity {

    @Id
    @Comment("사용자 PK")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idx;

    @Comment("OAuth2 Provider에서 발급한 사용자 subject 식별자")
    @Column(name = "subject_id", updatable = false, nullable = false, unique = true)
    private SubjectId subjectId;

    @Comment("사용자 이름 (OAuth2 Provider 기준)")
    @Column(name = "name", nullable = false)
    private String name;

    @Convert(converter = RoleTypeConverter.class)
    @Comment("사용자 역할 목록 (다중 권한)")
    @Column(name = "role", nullable = false)
    private List<RoleType> roles = new ArrayList<>();

    @Comment("사용자 이메일 (OAuth2 Provider 기준)")
    @Column(name = "email", nullable = false)
    private String email;

    @Comment("사용자 고유번호")
    @Column(name = "eno", updatable = false, nullable = false, unique = true, columnDefinition = "varchar(12)")
    private Eno eno;

    /**
     * 도메인 이벤트 목록 (DB에 저장되지 않음)
     */
    @Transient
    private final List<Object> domainEvents = new ArrayList<>();

    @Builder
    public UserJpaEntity(Long idx, SubjectId subjectId, String name, List<RoleType> roles, String email, Eno eno) {
        this.idx = idx;
        this.subjectId = subjectId;
        this.name = name;
        this.roles = roles != null ? new ArrayList<>(roles) : new ArrayList<>();
        this.email = email;
        this.eno = eno;
    }

    /**
     * 역할 목록 업데이트
     *
     * @param roles 새로운 역할 목록
     */
    public void updateRoles(List<RoleType> roles) {
        this.roles = new ArrayList<>(roles);
    }

    /**
     * 도메인 이벤트를 등록
     *
     * @param event 등록할 도메인 이벤트
     */
    public void registerEvent(Object event) {
        this.domainEvents.add(event);
    }

    /**
     * 도메인 이벤트 목록을 설정
     *
     * @param events 설정할 도메인 이벤트 목록
     */
    public void setDomainEvents(Collection<Object> events) {
        this.domainEvents.clear();
        this.domainEvents.addAll(events);
    }

    /**
     * 등록된 모든 도메인 이벤트를 반환
     * Spring Data JPA가 엔티티 저장 시 이 메서드를 호출하여 이벤트를 발행
     *
     * @return 도메인 이벤트 목록
     */
    @DomainEvents
    public Collection<Object> getDomainEvents() {
        return new ArrayList<>(this.domainEvents);
    }

    /**
     * 도메인 이벤트 발행 후 이벤트 목록을 초기화
     * Spring Data JPA가 이벤트 발행 완료 후 이 메서드를 호출
     */
    @AfterDomainEventPublication
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
}