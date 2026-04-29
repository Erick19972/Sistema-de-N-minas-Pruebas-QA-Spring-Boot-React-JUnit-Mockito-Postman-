package rh.core.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "error", "message", "validation", "path", "timestamp" })
public class ErrorResponse {
    private String id;
    private String error;
    private String message;
    private String path;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp = LocalDateTime.now();
    private String stackTrace;
    private List<ValidationError> validation;   
    
    public ErrorResponse() {
    }

    public ErrorResponse(String error, String message, String path) {
        super();
        this.error = error;
        this.message = message;       
        this.path  = path;
    }

    public ErrorResponse(String error, String message, String path, String stackTrace) {
        super();
        this.error = error;
        this.message = message;       
        this.path  = path;
        this.stackTrace = stackTrace;
    }

    public ErrorResponse(String error, String message, String path, List<ValidationError> validation) {
        super();
        this.error = error;
        this.message = message;
        this.path  = path;
        this.validation = validation;
    }

    @Getter
    @Setter
    @RequiredArgsConstructor
    private static class ValidationError {
        private final String field;
        private final String message;
    }

    public void addValidationError(String field, String message){
        if(Objects.isNull(validation)){
            validation = new ArrayList<>();
        }
        validation.add(new ValidationError(field, message));
    }
}
