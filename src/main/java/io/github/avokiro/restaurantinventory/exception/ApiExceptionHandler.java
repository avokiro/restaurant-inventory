package io.github.avokiro.restaurantinventory.exception;

import io.github.avokiro.restaurantinventory.delivery.exception.DeliveryAlreadyExistsException;
import io.github.avokiro.restaurantinventory.order.exception.InsufficientStockException;
import io.github.avokiro.restaurantinventory.product.exception.ProductAlreadyExistsException;
import io.github.avokiro.restaurantinventory.product.exception.ProductNotFoundException;
import io.github.avokiro.restaurantinventory.util.ConstraintViolationUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(InsufficientStockException.class)
    ProblemDetail insufficientStock(InsufficientStockException exception) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setProperty("missing", exception.getMissing());
        return problem;
    }

    @ExceptionHandler({DeliveryAlreadyExistsException.class, ProductAlreadyExistsException.class})
    ProblemDetail duplicate(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflict(DataIntegrityViolationException exception) {
        if (ConstraintViolationUtils.isConstraintViolation(exception, "idx_dish_name")) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Блюдо с таким названием уже есть");
        }

        throw exception;
    }

    @ExceptionHandler({ProductNotFoundException.class, NoSuchElementException.class})
    ProblemDetail notFound(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail badRequest(IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ProblemDetail invalidRequest() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Проверьте заполнение полей и количество");
    }
}
