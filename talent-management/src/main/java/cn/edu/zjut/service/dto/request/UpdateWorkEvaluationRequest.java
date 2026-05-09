package cn.edu.zjut.service.dto.request;

import cn.edu.zjut.bean.WorkEvaluation;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 工作评价更新请求（均为可选字段，按需更新）
 */
@Data
public class UpdateWorkEvaluationRequest {
    private WorkEvaluation.EvaluationType evaluationType;
    private LocalDate evaluationPeriod;
    private BigDecimal score;
    private String content;
    private Boolean hasMajorViolation;
    private String violationDetails;
    private LocalDate evaluationDate;
}

