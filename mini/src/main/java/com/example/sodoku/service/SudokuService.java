
package com.example.sodoku.service;

import com.example.sudoku.exception.InvalidCharacterException;
import com.example.sudoku.exception.SudokuFileNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.Scanner;

@Service
public class SudokuService {

    private final int[][] grid = new int[9][9];

    public int[][] loadPuzzle(String filename) {
        try (Scanner scanner = new Scanner(new File(filename))) {
            return readPuzzleFromScanner(scanner);


        } catch (FileNotFoundException e) {


            throw new SudokuFileNotFoundException(filename);
        }
    }

    public int[][] loadPuzzleFromFile(MultipartFile file) {
        try (Scanner scanner = new Scanner(file.getInputStream())) {
            return readPuzzleFromScanner(scanner);

        } catch (IOException e) {

            throw new SudokuFileNotFoundException(file.getOriginalFilename());
        }
    }

    private int[][] readPuzzleFromScanner(Scanner scanner) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (!scanner.hasNextInt()) {
                    String token = scanner.next();

                    throw new InvalidCharacterException(token.charAt(0));
                }

                int val = scanner.nextInt();
                if (val < 0 || val > 9) {

                    throw new InvalidCharacterException((char) ('0' + val));
                }

                grid[row][col] = val;
            }
        }
        return grid;
    }

    public int[][] getBoard() {
        return grid;
    }

    public void printBoard(int[][] board) {
        for (int i = 0; i < 9; i++) {
            if (i % 3 == 0 && i != 0) {

                System.out.println("----------------------------------");
            }

            for (int j = 0; j < 9; j++) {
                if (j % 3 == 0 && j != 0) {
                    System.out.print(" | ");
                }
                System.out.print(board[i][j] == 0 ? "0" : board[i][j]);
                if (j < 8) {
                    System.out.print("  ");
                }
            }
            System.out.println();
        }
    }

    public void saveSolution(String inputFile, int[][] solvedBoard) {
        String outputFile = inputFile.replace(".txt", ".solution.txt");
        try (PrintWriter pw = new PrintWriter(new File(outputFile))) {
            for (int i = 0; i < 9; i++) {

                for (int j = 0; j < 9; j++) {

                    pw.print(solvedBoard[i][j]);

                    if (j < 8) {

                        pw.print(" ");
                    }

                }
                pw.println();
            }
            System.out.println("Solution saved to: " + outputFile);

        } catch (FileNotFoundException e) {

            System.err.println("Error saving solution: " + e.getMessage());
        }
    }
}
