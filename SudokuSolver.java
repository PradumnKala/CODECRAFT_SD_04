package Tasks.sudokuSolver;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class SudokuSolver {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SudokuFrame sudokuFrame = new SudokuFrame();
            sudokuFrame.setVisible(true);
        });
    }
}

class SudokuFrame extends JFrame {

    private final JTextField[][] cells = new JTextField[9][9];
    private JButton solveButton;
    private JButton generateButton;
    private JButton clearButton;
    private final Random random = new Random();

    private final int REMOVE_COUNT = 45; // Difficulty

    public SudokuFrame() {
        setTitle("Sudoku Generator & Solver");
        setSize(600, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createBoardPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createBoardPanel() {
        JPanel gridPanel = new JPanel(new GridLayout(9, 9));

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                JTextField tf = new JTextField();
                tf.setHorizontalAlignment(JTextField.CENTER);
                tf.setFont(new Font("Arial", Font.BOLD, 20));

                // Only allow digits 1-9
                tf.addKeyListener(new KeyAdapter() {
                    public void keyTyped(KeyEvent e) {
                        char c = e.getKeyChar();
                        if (!(c >= '1' && c <= '9')) {
                            e.consume();
                        }
                    }
                });

                cells[row][col] = tf;
                gridPanel.add(tf);
            }
        }
        return gridPanel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();

        solveButton = new JButton("Solve");
        generateButton = new JButton("Generate");
        clearButton = new JButton("Clear");

        solveButton.addActionListener(e -> solveCurrentBoard());
        generateButton.addActionListener(e -> generateNewPuzzle());
        clearButton.addActionListener(e -> clearBoard());

        panel.add(generateButton);
        panel.add(solveButton);
        panel.add(clearButton);

        return panel;
    }

    private void clearBoard() {
        for (JTextField[] row : cells) {
            for (JTextField c : row) {
                c.setEditable(true);
                c.setText("");
                c.setForeground(Color.BLACK);
            }
        }
    }

    private void solveCurrentBoard() {
        int[][] board = readBoard();

        if (solveSudoku(board)) {
            displayBoard(board, false);
        } else {
            JOptionPane.showMessageDialog(this, "No valid solution exists.");
        }
    }

    private void generateNewPuzzle() {
        int[][] board = generateSudokuPuzzle();
        displayBoard(board, true);
    }

    private int[][] readBoard() {
        int[][] board = new int[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                String txt = cells[r][c].getText().trim();
                board[r][c] = txt.isEmpty() ? 0 : Integer.parseInt(txt);
            }
        }
        return board;
    }

    private void displayBoard(int[][] board, boolean lockGivenCells) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0) {
                    cells[r][c].setText("");
                    cells[r][c].setEditable(true);
                    cells[r][c].setForeground(Color.BLACK);
                } else {
                    cells[r][c].setText(String.valueOf(board[r][c]));
                    cells[r][c].setEditable(!lockGivenCells);
                    cells[r][c].setForeground(lockGivenCells ? Color.BLUE : Color.BLACK);
                }
            }
        }
    }

    private boolean isSafe(int[][] board, int row, int col, int num) {
        // Check row & column
        for (int i = 0; i < 9; i++) {
            if (board[row][i] == num || board[i][col] == num)
                return false;
        }

        // Check 3×3 box
        int startRow = row - row % 3;
        int startCol = col - col % 3;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[startRow + r][startCol + c] == num)
                    return false;
            }
        }
        return true;
    }

    private boolean solveSudoku(int[][] board) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {

                if (board[row][col] == 0) {
                    for (int num = 1; num <= 9; num++) {

                        if (isSafe(board, row, col, num)) {
                            board[row][col] = num;

                            if (solveSudoku(board))
                                return true;

                            board[row][col] = 0; // Backtrack
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private int[][] generateSudokuPuzzle() {
        int[][] board = new int[9][9];

        fillDiagonalBoxes(board);
        solveSudoku(board);
        removeCells(board);

        return board;
    }

    private void fillDiagonalBoxes(int[][] board) {
        for (int box = 0; box < 3; box++) {
            int[] nums = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
            shuffle(nums);
            int idx = 0;

            for (int r = box * 3; r < box * 3 + 3; r++) {
                for (int c = box * 3; c < box * 3 + 3; c++) {
                    board[r][c] = nums[idx++];
                }
            }
        }
    }

    private void removeCells(int[][] board) {
        int count = REMOVE_COUNT;

        while (count > 0) {
            int r = random.nextInt(9);
            int c = random.nextInt(9);

            if (board[r][c] != 0) {
                board[r][c] = 0;
                count--;
            }
        }
    }

    private void shuffle(int[] arr) {
        for (int i = arr.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = arr[i];
            arr[i] = arr[j];
            arr[j] = t;
        }
    }
}
