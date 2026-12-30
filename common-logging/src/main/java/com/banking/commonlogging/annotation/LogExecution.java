package com.banking.commonlogging.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LogExecution {
    String value() default "";

    boolean logArguments() default false;

    boolean logResult() default false;
}
