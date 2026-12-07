package com.itbaizhan.farm_system.log;

import com.itbaizhan.farm_system.log.BusinessType;

import java.lang.annotation.*;

/**
 * 操作日志记录注解
 */
@Target({ElementType.METHOD}) // 该注解可以标注在方法上
@Retention(RetentionPolicy.RUNTIME) // 注解在运行时仍然可用
@Documented //该注解会被javadoc工具记录
public @interface Log {
    /**
     * 模块标题
     */
    String title() default "";

    /**
     * 业务类型（0其它 1新增 2修改 3删除）
     */
    BusinessType businessType() default BusinessType.OTHER;
}
