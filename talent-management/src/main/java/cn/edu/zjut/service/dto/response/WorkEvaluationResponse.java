package cn.edu.zjut.service.dto.response;

import cn.edu.zjut.bean.WorkEvaluation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkEvaluationResponse {
    private Integer id;
    private Integer employeeProfileId;
    private String employeeName;
    private String evaluatorName;
    private String evaluatorRole;
    private WorkEvaluation.EvaluationType evaluationType;
    private LocalDate evaluationPeriod;
    private BigDecimal score;
    private String content;
    private Boolean hasMajorViolation;
    private String violationDetails;
    private LocalDate evaluationDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}