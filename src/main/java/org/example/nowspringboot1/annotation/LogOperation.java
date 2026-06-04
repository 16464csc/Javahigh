package org.example.nowspringboot1.annotation;

import java.lang.annotation.*;

//标记需要进行日志的记录操作
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {
    String value();
}
