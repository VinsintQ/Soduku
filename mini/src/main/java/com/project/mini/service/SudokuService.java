
package com.project.mini.service;

import com.example.sudoku.exception.InvalidCharacterException;
import com.example.sudoku.exception.SudokuFileNotFoundException;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

@Service
public class SudokuService {

    private final int[][] sodukuBoard = new int[9][9];

    public int[][] loadsodukuBoard(String file) {
        try (Scanner sc = new Scanner(new File(file))) {
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (!sc.hasNextInt()) {
                        String token = sc.next();
                        throw new InvalidCharacterException(token.charAt(0));
                    }
                    int value = sc.nextInt();
                    if (value < 0 || value > 9) {
                        throw new InvalidCharacterException((char) ('0' + value));
                    }
                    sodukuBoard[i][j] = value;
                }
            }
        } catch (FileNotFoundException e) {
            throw new SudokuFileNotFoundException(file);
        }
        return sodukuBoard;
    }

    public int[][] getBoard() {
        return sodukuBoard;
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

    public void saveSolution(String original, int[][] solved) {
        String solution = original.replace(".txt", ".solution.txt");
        try (PrintWriter writer = new PrintWriter(new File(solution))) {
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    writer.print(solved[i][j]);
                    if (j < 8) {
                        writer.print(" ");
                    }
                }
                writer.println();
            }
            System.out.println("Solution saved to: " + solution);
        } catch (FileNotFoundException e) {
            System.err.println("Error : " + e.getMessage());
        }
    }
}
