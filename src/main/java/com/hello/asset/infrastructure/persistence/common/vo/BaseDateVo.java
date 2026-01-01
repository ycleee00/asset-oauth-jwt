package com.hello.asset.infrastructure.persistence.common.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class BaseDateVo {
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
}
