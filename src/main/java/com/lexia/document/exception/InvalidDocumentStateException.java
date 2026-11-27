package com.lexia.document.exception;

/**
 * Thrown when an invalid status transition or operation is attempted on a document.
 */
public class InvalidDocumentStateException extends RuntimeException {
    public InvalidDocumentStateException(String message) {
        super(message);
    }
}
