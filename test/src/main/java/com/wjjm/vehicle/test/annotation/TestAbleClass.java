package com.wjjm.vehicle.test.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface TestAbleClass {

    String sdk();

    String comment() default "";

    boolean allMethodTestAble() default false;
}
