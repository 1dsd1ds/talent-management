package cn.edu.zjut.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    // 账户信息
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;  // 明文密码

    // 企业信息
    @NotBlank(message = "企业名称不能为空")
    private String companyName;

    @NotBlank(message = "社会信用代码不能为空")
    private String unifiedSocialCredit;

    @NotBlank(message = "所属行业不能为空")
    private String industry;

    @NotBlank(message = "企业规模不能为空")
    private String scale;

    @NotBlank(message = "企业地址不能为空")
    private String companyAddress;

    // 个人资料
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    private String email;
    private String phone;
    private String department;
    private String position;
    private String role;
}