package com.hello.asset.infrastructure.persistence.user.converter;

import com.hello.asset.domain.user.model.vo.Eno;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EnoConverter implements AttributeConverter<Eno, String> {

    /**
     * Eno 값 객체를 데이터베이스 컬럼 값으로 변환
     * Eno의 내부 값을 추출하여 문자열로 반환
     *
     * @param attribute 변환할 Eno 값 객체
     * @return Eno의 문자열 값, attribute가 null이면 null
     */
    @Override
    public String convertToDatabaseColumn(Eno attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.getValue();
    }

    /**
     * 데이터베이스 컬럼 값을 Eno 값 객체로 변환
     * 문자열로부터 Eno 값 객체를 생성하여 반환
     *
     * @param dbData 데이터베이스에 저장된 문자열
     * @return 생성된 Eno 값 객체, dbData가 null이거나 비어있으면 null
     */
    @Override
    public Eno convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        return Eno.of(dbData);
    }
}