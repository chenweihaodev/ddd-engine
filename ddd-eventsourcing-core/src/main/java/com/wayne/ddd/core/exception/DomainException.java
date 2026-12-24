package com.wayne.ddd.core.exception;

public class DomainException extends RuntimeException {

    private String messageKey;
    private Object[] args;

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }

    public DomainException(String messageKey, Object[] args, String defaultMessage) {
        super(defaultMessage);
        this.messageKey = messageKey;
        this.args = args;
    }

    public Object[] getArgs() {
        return args;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
