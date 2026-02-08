
package com.example.sodoku.exception;

public class InvalidCharacterException extends RuntimeException {
    public InvalidCharacterException(char ch) {
        super("Invalid character in puzzle file: " + ch);
    }
}
