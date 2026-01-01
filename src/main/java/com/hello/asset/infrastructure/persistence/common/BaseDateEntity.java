package com.hello.asset.infrastructure.persistence.common;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
public class BaseDateEntity {

    @CreatedDate
    @Comment("최초 등록 일자")
    @Column(updatable = false, nullable = false, columnDefinition = "datetime(6)")
    private LocalDateTime createdDate;

    @LastModifiedDate
    @Comment("최종 변경 일자")
    @Column(nullable = false, columnDefinition = "datetime(6)")
    private LocalDateTime modifiedDate;
}
