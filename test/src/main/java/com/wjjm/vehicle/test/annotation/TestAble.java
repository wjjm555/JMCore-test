package com.wjjm.vehicle.test.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.CONSTRUCTOR, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface TestAble {
    String comment() default "";

    boolean initialization() default false;

    boolean unableDeliver() default false;

    boolean mainThread() default false;

}
