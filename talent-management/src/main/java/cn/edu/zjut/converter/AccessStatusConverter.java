package cn.edu.zjut.converter;

import cn.edu.zjut.bean.AccessStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AccessStatusConverter implements AttributeConverter<AccessStatus, String> {

    @Override
    public String convertToDatabaseColumn(AccessStatus attribute) {
        if (attribute == null) return null;
        return attribute.name().toLowerCase(); // 存小写到数据库
    }

    @Override
    public AccessStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        try {
            return AccessStatus.valueOf(dbData.toUpperCase()); // 读取时转大写匹配枚举
        } catch (IllegalArgumentException e) {
            return AccessStatus.PENDING; // 默认值
        }
    }
}