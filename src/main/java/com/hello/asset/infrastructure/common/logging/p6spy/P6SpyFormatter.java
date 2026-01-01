package com.hello.asset.infrastructure.common.logging.p6spy;

import com.p6spy.engine.logging.Category;
import com.p6spy.engine.spy.appender.MessageFormattingStrategy;
import org.hibernate.engine.jdbc.internal.FormatStyle;

import java.util.Locale;

public class P6SpyFormatter implements MessageFormattingStrategy {

    private static final String NEW_LINE = "\n";
    private static final String TAP = "\t";
    private static final String CREATE = "create";
    private static final String ALTER = "alter";
    private static final String DROP = "drop";
    private static final String COMMENT = "comment";

    /**
     * P6Spy가 감지한 SQL 쿼리를 포맷팅
     * DDL과 DML을 구분하여 다른 형식으로 출력하고 실행 시간을 추가
     *
     * @param connectionId 커넥션 ID
     * @param now          현재 시각
     * @param elapsed      실행 시간 (밀리초)
     * @param category     쿼리 카테고리
     * @param prepared     준비된 SQL 문
     * @param sql          실제 실행된 SQL 문
     * @param url          데이터베이스 URL
     * @return 포맷팅된 SQL 로그 메시지
     */
    @Override
    public String formatMessage(int connectionId, String now, long elapsed, String category, String prepared, String sql, String url) {
        if (sql.trim().isEmpty()) {
            return formatByCommand(category);
        }
        return formatBySql(sql, category) + getAdditionalMessages(elapsed);
    }

    /**
     * SQL이 비어있는 경우 커맨드 형식으로 포맷팅
     *
     * @param category 쿼리 카테고리
     * @return 포맷팅된 커맨드 메시지
     */
    private static String formatByCommand(String category) {
        return NEW_LINE
                + "Execute Command : "
                + NEW_LINE
                + NEW_LINE
                + TAP
                + category
                + NEW_LINE
                + NEW_LINE
                + "----------------------------------------------------------------------------------------------------";
    }

    /**
     * SQL을 DDL 또는 DML 형식으로 포맷팅
     *
     * @param sql      포맷팅할 SQL 문
     * @param category 쿼리 카테고리
     * @return 포맷팅된 SQL 문자열
     */
    private String formatBySql(String sql, String category) {
        if (isStatementDDL(sql, category)) {
            return NEW_LINE
                    + "Execute DDL : "
                    + NEW_LINE
                    + FormatStyle.DDL
                    .getFormatter()
                    .format(sql);
        }
        return NEW_LINE
                + "Execute DML : "
                + NEW_LINE
                + FormatStyle.BASIC
                .getFormatter()
                .format(sql);
    }

    /**
     * 실행 시간을 포함한 추가 메시지를 생성
     *
     * @param elapsed 실행 시간 (밀리초)
     * @return 포맷팅된 실행 시간 메시지
     */
    private String getAdditionalMessages(long elapsed) {
        return NEW_LINE
                + NEW_LINE
                + String.format("Execution Time: %s ms", elapsed)
                + NEW_LINE
                + "----------------------------------------------------------------------------------------------------";
    }

    /**
     * SQL이 DDL 구문인지 확인
     *
     * @param sql      확인할 SQL 문
     * @param category 쿼리 카테고리
     * @return DDL이면 true, 아니면 false
     */
    private boolean isStatementDDL(String sql, String category) {
        return isStatement(category) && isDDL(sql.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * 카테고리가 STATEMENT인지 확인
     *
     * @param category 쿼리 카테고리
     * @return STATEMENT이면 true, 아니면 false
     */
    private boolean isStatement(String category) {
        return Category.STATEMENT.getName().equals(category);
    }

    /**
     * SQL이 DDL 키워드로 시작하는지 확인
     *
     * @param lowerSql 소문자로 변환된 SQL 문
     * @return DDL이면 true, 아니면 false
     */
    private boolean isDDL(String lowerSql) {
        return lowerSql.startsWith(CREATE)
                || lowerSql.startsWith(ALTER)
                || lowerSql.startsWith(DROP)
                || lowerSql.startsWith(COMMENT);
    }

    /**
     * SQL을 하이라이트 형식으로 포맷팅
     *
     * @param sql 하이라이트할 SQL 문
     * @return 하이라이트된 SQL 문자열
     */
    private String highlight(String sql) {
        return FormatStyle.HIGHLIGHT.getFormatter().format(sql);
    }
}
