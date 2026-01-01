package com.hello.asset.infrastructure.persistence.common;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
public class BaseEntity extends BaseDateEntity {

    @CreatedBy
    @Comment("최초 등록 사용자 고유번호")
    @Column(updatable = false, nullable = false, columnDefinition = "varchar(12)")
    private String createdEno;

    @LastModifiedBy
    @Comment("최종 변경 사용자 고유번호")
    @Column(nullable = false, columnDefinition = "varchar(12)")
    private String modifiedEno;
}
