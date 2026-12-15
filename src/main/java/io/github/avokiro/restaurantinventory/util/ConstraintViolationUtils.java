package io.github.avokiro.restaurantinventory.util;

import lombok.NonNull;
import lombok.experimental.UtilityClass;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

@UtilityClass
public class ConstraintViolationUtils {
    public static boolean isConstraintViolation(
            @NonNull DataIntegrityViolationException exception,
            @NonNull String constraintName
    ) {
        for (var cause = exception.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation
                    && constraintName.equals(violation.getConstraintName())) {
                return true;
            }
        }

        return false;
    }
}
