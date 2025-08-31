package com.core.coursecollect.constant;

import org.springframework.util.DigestUtils;

/**
 * 用户常量
 *
 */
public interface UserConstant {

    /**
     * 用户登录态键
     */
    String STU_LOGIN_STATE = "stu_login";

    /**
     * 盐值 混淆密码
     */
    String SALT = "core";

    /**
     * 默认密码
     */
    String DEFAULT_PASSWORD = DigestUtils.md5DigestAsHex((SALT + "123456").getBytes());;

    //  region 权限

    /**
     * 默认角色
     */
    String DEFAULT_ROLE = "stu";

    /**
     * 管理员角色
     */
    String ADMIN_ROLE = "admin";

    // endregion
}
