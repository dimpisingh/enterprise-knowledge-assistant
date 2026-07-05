// infrastructure/exception/BusinessException.java
package com.enterprise.knowledge.infrastructure.exception;

import lombok.Getter;

/**
 * Thrown for expected business-rule violations (bad credentials, locked
 * account, duplicate username, etc.) — as opposed to unexpected system
 * failures. Carries an `errorCode` so API consumers (frontend) can branch
 * on stable codes rather than parsing human-readable messages.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final String errorCode;

    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}