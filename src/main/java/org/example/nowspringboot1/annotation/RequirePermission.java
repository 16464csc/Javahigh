package org.example.nowspringboot1.annotation;

import java.lang.annotation.*;


//权限类注解  该注解实现权限控制
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {
    String value();
}
