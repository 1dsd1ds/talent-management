package cn.edu.zjut.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;  // 明文密码

    private String realName;
    private String email;
    private String phone;
    private String companyName;
    private String department;
    private String position;
    private String role;
}