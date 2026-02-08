
package com.example.sodoku.controller;

import com.example.sodoku.service.SudokuService;
import com.example.sodoku.service.SudokuSolver;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/sudoku")
public class SudokuController {

    private final SudokuService service;
    private final SudokuSolver solver;

    public SudokuController(SudokuService service, SudokuSolver solver) {
        this.service = service;
        this.solver = solver;
    }

    @PostMapping("/solve")
    public ResponseEntity<Map<String, Object>> solve(@RequestBody int[][] puzzle) {
        Map<String, Object> result = new HashMap<>();
        
        // check if puzzle is valid
        if (puzzle == null || puzzle.length != 9) {
            result.put("error", "Invalid puzzle: must be 9x9 grid");
            return ResponseEntity.badRequest().body(result);
        }
        
        for (int[] r : puzzle) {
            if (r.length != 9) {
                result.put("error", "Invalid puzzle: each row must have 9 cells");
                return ResponseEntity.badRequest().body(result);
            }
        }
        
        // make a copy so we don't modify the original
        int[][] boardCopy = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(puzzle[i], 0, boardCopy[i], 0, 9);
        }
        
        result.put("original", puzzle);
        
        boolean solved = solver.solve(boardCopy);
        if (solved) {
            result.put("solved", boardCopy);
            result.put("success", true);
        } else {
            result.put("error", "No solution exists for this puzzle");
            result.put("success", false);
        }
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/solve-file")
    public ResponseEntity<Map<String, Object>> solveFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        
        if (file.isEmpty()) {
            result.put("error", "Please upload a file");
            result.put("success", false);
            return ResponseEntity.badRequest().body(result);
        }
        
        try {
            int[][] puzzleBoard = service.loadPuzzleFromFile(file);
            int[][] originalBoard = new int[9][9];
            
            // copy original puzzle
            for (int i = 0; i < 9; i++) {
                System.arraycopy(puzzleBoard[i], 0, originalBoard[i], 0, 9);
            }
            
            result.put("original", originalBoard);
            
            if (solver.solve(puzzleBoard)) {
                result.put("solved", puzzleBoard);
                result.put("success", true);
                
                // save solution to file
                String filename = file.getOriginalFilename();
                service.saveSolution(filename, puzzleBoard);
            } else {
                result.put("error", "No solution exists for this puzzle");
                result.put("success", false);
            }
        } catch (Exception ex) {
            result.put("error", ex.getMessage());
            result.put("success", false);
            return ResponseEntity.badRequest().body(result);
        }
        
        return ResponseEntity.ok(result);
    }
}
