package promo.bot.beedle_deals.adapters.in.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import promo.bot.beedle_deals.adapters.in.web.dtos.ErrorDTO;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.ConflictException;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.InvalidSetupCodeException;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;

import java.time.OffsetDateTime;

@RestControllerAdvice
@Slf4j
public class WebExceptionHandler {
    @ExceptionHandler(AlreadyExistsException.class)
    public ResponseEntity<ErrorDTO> alreadyExistsException(AlreadyExistsException e) {
        return ResponseEntity.status(409).body(new ErrorDTO("ALREADY_EXISTS", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorDTO> conflict(ConflictException e) {
        return ResponseEntity.status(409).body(new ErrorDTO("CONFLICT", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorDTO> notFound(NotFoundException e) {
        return ResponseEntity.status(404).body(new ErrorDTO("NOT_FOUND", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(InvalidSetupCodeException.class)
    public ResponseEntity<ErrorDTO> invalidSetupCode(InvalidSetupCodeException e) {
        return ResponseEntity.status(401).body(new ErrorDTO("INVALID_SETUP_CODE", e.getMessage(), OffsetDateTime.now()));
    }

    // Safety net for concurrent requests that slip past the existence check and hit a unique constraint.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDTO> dataIntegrityViolation(DataIntegrityViolationException e) {
        log.warn("Data integrity violation -> {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.status(409).body(new ErrorDTO("CONFLICT",
                "The request conflicts with existing data (possibly a duplicated deal)", OffsetDateTime.now()));
    }

    @ExceptionHandler(NotificationDeliveryException.class)
    public ResponseEntity<ErrorDTO> notificationDeliveryException(NotificationDeliveryException e) {
        return ResponseEntity.status(400).body( new ErrorDTO("ERROR", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(UnprocessableEntityException.class)
    public ResponseEntity<ErrorDTO> unprocessableEntity(UnprocessableEntityException e) {
        return ResponseEntity.status(422).body(new ErrorDTO("UNPROCESSABLE_ENTITY", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(IntegrationUnavailableException.class)
    public ResponseEntity<ErrorDTO> integrationUnavailable(IntegrationUnavailableException e) {
        return ResponseEntity.status(503).body(new ErrorDTO("UNAVAILABLE", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorDTO> noResourceFound(NoResourceFoundException e) {
        return ResponseEntity.status(404).body(new ErrorDTO("ROUTE_NOT_FOUND", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> methodArgumentNotValidException(MethodArgumentNotValidException e) {
        return ResponseEntity.status(400).body(new ErrorDTO("VALIDATION_ERROR", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorDTO> handlerMethodValidation(HandlerMethodValidationException e) {
        return ResponseEntity.status(400).body(new ErrorDTO("VALIDATION_ERROR", e.getMessage(), OffsetDateTime.now()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDTO> methodArgumentTypeMismatch(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.status(400).body(new ErrorDTO("VALIDATION_ERROR", "Invalid value for " + e.getName(), OffsetDateTime.now()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDTO> httpMessageNotReadable(HttpMessageNotReadableException e) {
        return ResponseEntity.status(400).body(new ErrorDTO("VALIDATION_ERROR", "Invalid request body", OffsetDateTime.now()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> genericException(Exception e) {
        log.error("Failure -> ", e);
        return ResponseEntity.status(500).body(ErrorDTO.builder()
                .code("INTERNAL_SERVER_ERROR")
                .message("Internal server error, contact administrator")
                .timestamp(OffsetDateTime.now()).build()
        );
    }
}
