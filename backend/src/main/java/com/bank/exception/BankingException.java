package com.bank.exception;
import org.springframework.http.HttpStatus;
import lombok.*;

@Getter
public class BankingException extends RuntimeException {
    private final HttpStatus status;
    private final String code;
    public BankingException(String message, HttpStatus status, String code) {
        super(message); this.status = status; this.code = code;
    }
    public static BankingException notFound(String msg) { return new BankingException(msg, HttpStatus.NOT_FOUND, "NOT_FOUND"); }
    public static BankingException badRequest(String msg) { return new BankingException(msg, HttpStatus.BAD_REQUEST, "BAD_REQUEST"); }
    public static BankingException forbidden(String msg) { return new BankingException(msg, HttpStatus.FORBIDDEN, "FORBIDDEN"); }
    public static BankingException conflict(String msg) { return new BankingException(msg, HttpStatus.CONFLICT, "CONFLICT"); }
}
