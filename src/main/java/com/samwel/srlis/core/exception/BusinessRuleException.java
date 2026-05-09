package com.samwel.srlis.core.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)  // 400 - client sent valid syntax but violates business logic
public class BusinessRuleException extends RuntimeException {

    private final String code;           // optional: machine-readable error code
    private final Object[] arguments;    // optional: for parameterized messages

    // ───────────────────────────────────────────────
    //  Constructors
    // ───────────────────────────────────────────────

    public BusinessRuleException(String message) {
        super(message);
        this.code = null;
        this.arguments = null;
    }

    public BusinessRuleException(String message, Throwable cause) {
        super(message, cause);
        this.code = null;
        this.arguments = null;
    }

    public BusinessRuleException(String code, String message) {
        super(message);
        this.code = code;
        this.arguments = null;
    }

    public BusinessRuleException(String code, String message, Object... arguments) {
        super(message);
        this.code = code;
        this.arguments = arguments;
    }

    // ───────────────────────────────────────────────
    //  Getters
    // ───────────────────────────────────────────────

    public String getCode() {
        return code;
    }

    public Object[] getArguments() {
        return arguments;
    }

    // Convenience factory methods (fluent style)

    public static BusinessRuleException of(String message) {
        return new BusinessRuleException(message);
    }

    public static BusinessRuleException of(String code, String message) {
        return new BusinessRuleException(code, message);
    }

    public static BusinessRuleException of(String code, String message, Object... args) {
        return new BusinessRuleException(code, message, args);
    }
}
