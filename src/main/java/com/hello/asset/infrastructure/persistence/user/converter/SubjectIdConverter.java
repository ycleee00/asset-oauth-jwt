package com.hello.asset.infrastructure.persistence.user.converter;

import com.hello.asset.domain.user.model.vo.SubjectId;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SubjectIdConverter implements AttributeConverter<SubjectId, String> {

    /**
     * SubjectId 값 객체를 데이터베이스 컬럼 값으로 변환
     * "{provider}::{providerId}" 형식의 문자열로 변환
     *
     * @param attribute 변환할 SubjectId 값 객체
     * @return "{provider}::{providerId}" 형식의 문자열, attribute가 null이면 null
     */
    @Override
    public String convertToDatabaseColumn(SubjectId attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.getValue();
    }

    /**
     * 데이터베이스 컬럼 값을 SubjectId 값 객체로 변환
     * "{provider}::{providerId}" 형식의 문자열로부터 SubjectId 값 객체를 생성
     *
     * @param dbData 데이터베이스에 저장된 문자열 ("{provider}::{providerId}" 형식)
     * @return 생성된 SubjectId 값 객체, dbData가 null이거나 비어있으면 null
     */
    @Override
    public SubjectId convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        return SubjectId.from(dbData);
    }
}