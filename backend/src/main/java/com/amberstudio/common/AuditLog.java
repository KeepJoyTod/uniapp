package com.amberstudio.common;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {
    /** 操作类型，如 ORDER_CREATE / PAY_SUCCESS / PHOTO_UPLOAD */
    String action();
    /** 目标实体类型，如 ORDER / ALBUM / PHOTO */
    String targetType() default "";
    /** 操作描述 */
    String detail() default "";
}