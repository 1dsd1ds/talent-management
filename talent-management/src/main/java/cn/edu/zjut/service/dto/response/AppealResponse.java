package cn.edu.zjut.service.dto.response;

import cn.edu.zjut.bean.AppealStatus;
import cn.edu.zjut.service.dto.AppealEvidenceItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppealResponse {
    private Integer id;
    private Integer workEvaluationId;
    private String employeeName;
    private String evaluationType;
    private LocalDate evaluationPeriod;
    private String appealReason;
    private AppealStatus appealStatus;
    private List<AppealEvidenceItem> appealEvidence;
    private String processorName;
    private String processResult;
    private String processNotes;
    private LocalDateTime appealedAt;
    private LocalDateTime processedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}