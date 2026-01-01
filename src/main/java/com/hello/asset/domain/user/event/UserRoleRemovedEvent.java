package com.hello.asset.domain.user.event;

import com.hello.asset.domain.user.model.RoleType;

/**
 * 사용자로부터 역할이 제거되었을 때 발생하는 도메인 이벤트
 * 이 이벤트는 사용자 역할 변경에 따른 부수 효과를 처리하는 데 사용
 *
 * @param eno  사용자 고유번호
 * @param role 제거된 역할
 */
public record UserRoleRemovedEvent(String eno, RoleType role) {
}