package cn.edu.zjut.service.dto.request;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

@Data
public class UpdateUserRequest {
    private String realName;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String department;
    private String position;

    // 个人简介
    private String bio;

    // 修改密码相关字段
    private String oldPassword;
    private String newPassword;
}