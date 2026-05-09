package cn.edu.zjut.util;

import cn.edu.zjut.service.dto.AppealEvidenceItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.Converter;
import java.util.ArrayList;
import java.util.List;

@Converter
public class AppealEvidenceConverter
        implements jakarta.persistence.AttributeConverter<List<AppealEvidenceItem>, String> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<AppealEvidenceItem> attribute) {
        try {
            return attribute == null ? null : objectMapper.writeValueAsString(attribute);
        } catch (Exception e) {
            return "[]";
        }
    }

    @Override
    public List<AppealEvidenceItem> convertToEntityAttribute(String dbData) {
        try {
            return dbData == null ? new ArrayList<>() :
                    objectMapper.readValue(dbData, new TypeReference<List<AppealEvidenceItem>>(){});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}