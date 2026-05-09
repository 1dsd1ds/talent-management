package cn.edu.zjut.service.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    // 注册时使用的可选字段
    private String email;
    private String phone;
    private String realName;

    /**
     * 检查是否是注册请求
     */
    public boolean isRegisterRequest() {
        return email != null || phone != null || realName != null;
    }
}