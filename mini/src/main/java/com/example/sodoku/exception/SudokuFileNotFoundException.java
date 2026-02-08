
package com.example.sodoku.exception;

public class SudokuFileNotFoundException extends RuntimeException {
    public SudokuFileNotFoundException(String filename) {
        super("Sudoku file not found: " + filename);
    }
}
