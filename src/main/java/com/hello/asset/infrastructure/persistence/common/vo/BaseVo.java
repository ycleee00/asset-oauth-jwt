package com.hello.asset.infrastructure.persistence.common.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BaseVo extends BaseDateVo {
    private String createdEno;
    private String modifiedEno;
}
