package com.smartjob.validations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PasswordValidator.class)
@Target({
        ElementType.TYPE
})
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordValidationsAnnotation {
    String message() default "The password cannot contain numeric sequences of more than 4 digits or contain the first or last name.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
