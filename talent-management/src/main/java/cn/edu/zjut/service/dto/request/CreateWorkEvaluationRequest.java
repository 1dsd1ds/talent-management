package cn.edu.zjut.service.dto.request;

import cn.edu.zjut.bean.WorkEvaluation;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateWorkEvaluationRequest {

    @NotNull(message = "员工档案ID不能为空")
    private Integer employeeProfileId;

    @NotNull(message = "评价类型不能为空")
    private WorkEvaluation.EvaluationType evaluationType;

    @NotNull(message = "评价周期不能为空")
    private LocalDate evaluationPeriod;

    private BigDecimal score;

    @NotBlank(message = "评价内容不能为空")
    private String content;

    private Boolean hasMajorViolation = false;

    private String violationDetails;

    @NotNull(message = "评价日期不能为空")
    private LocalDate evaluationDate;
}