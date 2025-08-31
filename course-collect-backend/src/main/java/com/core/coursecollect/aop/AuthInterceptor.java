package com.core.coursecollect.aop;

import com.core.coursecollect.annotation.AuthCheck;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.model.entity.Student;
import com.core.coursecollect.model.enums.StuRoleEnum;
import com.core.coursecollect.service.StudentService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 权限校验 AOP
 *
 */
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private StudentService studentService;

    /**
     * 执行拦截
     *
     * @param joinPoint
     * @param authCheck
     * @return
     */
    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        String mustRole = authCheck.mustRole();
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        // 当前登录学生
        Student loginStudent = studentService.getLoginStudent(request);
        StuRoleEnum mustRoleEnum = StuRoleEnum.getEnumByValue(mustRole);
        // 不需要权限，放行
        if (mustRoleEnum == null) {
            return joinPoint.proceed();
        }
        // 必须有该权限才通过
        StuRoleEnum stuRoleEnum = StuRoleEnum.getEnumByValue(loginStudent.getStuRole());
        if (stuRoleEnum == null) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 必须有管理员权限
        if (StuRoleEnum.ADMIN.equals(mustRoleEnum)) {
            // 学生没有管理员权限，拒绝
            if (!StuRoleEnum.ADMIN.equals(stuRoleEnum)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
            }
        }
        // 通过权限校验，放行
        return joinPoint.proceed();
    }
}

