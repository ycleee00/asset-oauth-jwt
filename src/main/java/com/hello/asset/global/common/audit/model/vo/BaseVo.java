package com.hello.asset.global.common.audit.model.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BaseVo extends BaseDateVo {
    private String createdEno;
    private String modifiedEno;
}
