package com.hello.asset.infrastructure.common.logging.p6spy;

import com.p6spy.engine.common.ConnectionInformation;
import com.p6spy.engine.event.JdbcEventListener;
import com.p6spy.engine.spy.P6SpyOptions;

import java.sql.SQLException;

public class P6SpyEventListener extends JdbcEventListener {

    /**
     * 커넥션 획득 후 호출되는 메서드
     * P6SpyFormatter를 로그 메시지 포맷으로 설정
     *
     * @param connectionInformation 커넥션 정보
     * @param e                     SQLException (발생 시)
     */
    @Override
    public void onAfterGetConnection(ConnectionInformation connectionInformation, SQLException e) {
        P6SpyOptions.getActiveInstance().setLogMessageFormat(P6SpyFormatter.class.getName());
    }
}
