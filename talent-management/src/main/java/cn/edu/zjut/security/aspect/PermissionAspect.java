package cn.edu.zjut.security.aspect;

import cn.edu.zjut.security.annotation.RequiresPermission;
import cn.edu.zjut.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {

    private final PermissionService permissionService;

    @Around("@annotation(requiresPermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequiresPermission requiresPermission) throws Throwable {
        String permission = requiresPermission.value();

        // 获取当前用户（需要从SecurityContext或自定义UserContext获取）
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        // 这里需要根据实际情况获取User对象

        // 权限检查逻辑
        // if (!permissionService.hasPermission(user, permission)) {
        //     throw new AccessDeniedException("权限不足");
        // }

        return joinPoint.proceed();
    }
}