package com.resterant.travel.anno;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

//全是主注解的包
@Target(ElementType.METHOD)//表示该注解作用于方法
@Retention(RetentionPolicy.RUNTIME)//表示该注解运行时生效
public @interface LogOperation {
}
