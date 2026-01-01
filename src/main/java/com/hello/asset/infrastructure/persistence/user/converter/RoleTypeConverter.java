package com.hello.asset.infrastructure.persistence.user.converter;

import com.hello.asset.domain.user.model.RoleType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Converter(autoApply = true)
public class RoleTypeConverter implements AttributeConverter<List<RoleType>, String> {

    /**
     * RoleType 리스트를 데이터베이스 컬럼 값으로 변환
     * 각 역할의 name을 쉼표(,)로 연결한 문자열을 반환
     * 예: [ROLE_ADMIN, ROLE_USER] -> "ROLE_ADMIN,ROLE_USER"
     *
     * @param roles 변환할 RoleType 리스트
     * @return 쉼표로 구분된 역할 문자열, 리스트가 null이거나 비어있으면 빈 문자열
     */
    @Override
    public String convertToDatabaseColumn(List<RoleType> roles) {
        if (roles == null || roles.isEmpty()) return "";

        return roles.stream()
                .map(RoleType::name)
                .collect(Collectors.joining(","));
    }

    /**
     * 데이터베이스 컬럼 값을 RoleType 리스트로 변환
     * 쉼표(,)로 구분된 문자열을 파싱하여 RoleType 리스트로 변환
     * 예: "ROLE_ADMIN,ROLE_USER" -> [ROLE_ADMIN, ROLE_USER]
     *
     * @param data 쉼표로 구분된 역할 문자열
     * @return RoleType 리스트, 문자열이 null이거나 비어있으면 빈 리스트
     */
    @Override
    public List<RoleType> convertToEntityAttribute(String data) {
        if (data == null || data.isBlank()) return new ArrayList<>();

        return Arrays.stream(data.split(","))
                .map(RoleType::of)
                .collect(Collectors.toList());
    }
}
