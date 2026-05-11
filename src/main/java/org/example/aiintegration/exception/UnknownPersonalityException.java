package org.example.aiintegration.exception;

public class UnknownPersonalityException extends RuntimeException {

    public UnknownPersonalityException(String personality) {
        super("Unknown personality: '" + personality + "'");
    }
}
