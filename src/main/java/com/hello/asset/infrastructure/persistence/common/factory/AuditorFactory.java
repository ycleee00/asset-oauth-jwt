package com.hello.asset.infrastructure.persistence.common.factory;

import com.hello.asset.infrastructure.persistence.common.vo.BaseVo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class AuditorFactory {

    private static final String SYSTEM = "SYSTEM";

    private final AuditorAware<String> auditorProvider;
    private final Clock clock;

    /**
     * 생성 시점의 감사 정보를 VO에 설정
     * 생성자, 수정자, 생성일시, 수정일시를 현재 인증된 사용자와 시각으로 설정
     *
     * @param vo  감사 정보를 설정할 VO 객체
     * @param <T> BaseVo를 상속한 타입
     * @return 감사 정보가 설정된 VO 객체
     */
    public <T extends BaseVo> T setCreateAudit(T vo) {
        String auditor = auditorProvider.getCurrentAuditor().orElse(SYSTEM);
        LocalDateTime now = LocalDateTime.now(clock);

        vo.setCreatedEno(auditor);
        vo.setModifiedEno(auditor);
        vo.setCreatedDate(now);
        vo.setModifiedDate(now);

        return vo;
    }

    /**
     * 수정 시점의 감사 정보를 VO에 설정
     * 수정자와 수정일시만 현재 인증된 사용자와 시각으로 설정
     *
     * @param vo  감사 정보를 설정할 VO 객체
     * @param <T> BaseVo를 상속한 타입
     * @return 감사 정보가 설정된 VO 객체
     */
    public <T extends BaseVo> T setUpdateAudit(T vo) {
        String auditor = auditorProvider.getCurrentAuditor().orElse(SYSTEM);
        LocalDateTime now = LocalDateTime.now(clock);

        vo.setModifiedEno(auditor);
        vo.setModifiedDate(now);

        return vo;
    }
}
