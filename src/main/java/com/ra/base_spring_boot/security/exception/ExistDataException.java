package com.ra.base_spring_boot.security.exception;

import java.util.Map;

public class ExistDataException extends RuntimeException{
    private final Map<String, String> errors;
    public ExistDataException(Map<String, String> errors){
        super("Du lieu khong hop le!");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
