package com.recruitment.agent;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String,String> handle(Exception ex){ return Map.of("error", ex.getMessage()==null?"Request failed":ex.getMessage()); }
}
