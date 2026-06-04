package org.example.nowspringboot1.annotation;

import java.lang.annotation.*;


//自定义注解  target注解限制注解可以标注在什么位置
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NumberRange {
    int min() default Integer.MIN_VALUE;
    int max() default Integer.MAX_VALUE;
    String message() default "数值范围不符合要求";
}
