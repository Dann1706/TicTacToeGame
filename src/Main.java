import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Tic-Tac-Toe! Be ready to have fun!");
        System.out.println("Please select a game mode: ");
        System.out.println("1. Single player VS AI");
        System.out.println("2. Player VS Player");

        // ############### Menu ###############
        int mode = 0;
        boolean validInput = false;
        while (!validInput) {
            System.out.print("\nPlease enter 1 or 2: ");
            try {
                mode = scanner.nextInt();
                if (mode == 1 || mode == 2) {
                    validInput = true;
                } else {
                    System.out.println("Invalid choice! Please select 1 or 2.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
        System.out.println("\n---------------------------------------");
        System.out.println("You have selected: " + (mode == 1 ? "Single player VS AI" : "Player VS Player"));
        System.out.println("---------------------------------------\n");
        scanner.nextLine();

        // ############### Players set up ###############
        String player1 = "";
        String player2 = "";
        char player1Symbol = ' ';
        char player2Symbol = ' ';
        if(mode ==1){
            System.out.print("Please enter your name: ");
            player1 = scanner.nextLine();
            while (true) {
                System.out.print(player1 + ", choose your symbol (X or O): ");
                String input = scanner.nextLine().toUpperCase();
                if (input.length() == 1 && (input.charAt(0) == 'X' || input.charAt(0) == 'O')){
                    player1Symbol = input.charAt(0);
                    break;
                } else {
                    System.out.println("\nInvalid symbol! Please choose X or O.");
                }
            }
            player2 = "CPU";
            player2Symbol = (player1Symbol == 'X') ? 'O' : 'X';
            System.out.println(player1 + "'s symbol is " + player1Symbol + ". Computer's symbol is: " + player2Symbol);

            char[][] board = new char[3][3];
            for (int i = 0; i < 3; i++)
                for (int j = 0; j < 3; j++)
                    board[i][j] = ' ';
            if(mode == 1) {
                play1Player(board, scanner, player1, player1Symbol, player2Symbol);
            }
        }
        else if (mode == 2) {
            System.out.print("Enter Player 1 name: ");
            player1 = scanner.nextLine();
            while (true) {
                System.out.print(player1 + ", choose your symbol (X or O): ");
                String input = scanner.nextLine().toUpperCase();
                if (input.length() == 1 && (input.charAt(0) == 'X' || input.charAt(0) == 'O')) {
                    player1Symbol = input.charAt(0);
                    break;
                } else {
                    System.out.println("\nInvalid symbol! Please choose X or O.");
                }
            }

            System.out.print("Enter Player 2 name: ");
            player2 = scanner.nextLine();
            player2Symbol = (player1Symbol == 'X') ? 'O' : 'X';
            System.out.println(player1 + "'s symbol: " + player1Symbol + ", " +
                    player2 + "'s symbol: " + player2Symbol);

            char[][] board = new char[3][3];
            for (int i = 0; i < 3; i++)
                for (int j = 0; j < 3; j++)
                    board[i][j] = ' ';

            play2Player(board, scanner, player1, player1Symbol, player2, player2Symbol);
        }

    }


    // ############### Grid ###############
    public static void grid(char[][] grid){
        System.out.println(" 0 1 2");
        for(int i = 0; i < 3; i++){
            System.out.print(i + " ");
            for (int j = 0; j < 3; j++) {
                System.out.print(grid[i][j]);
                if (j < 2) System.out.print("|");
            }
            System.out.println();
            if (i < 2) System.out.println("  -+-+-");
        }
    }


    // ############### Win or Draw ###############
    public static boolean checkWin(char[][] board, char symbol) {
        for (int i = 0; i < 3; i++) {
            if ((board[i][0] == symbol && board[i][1] == symbol && board[i][2] == symbol) ||
                    (board[0][i] == symbol && board[1][i] == symbol && board[2][i] == symbol))
                return true;
        }
        if ((board[0][0] == symbol && board[1][1] == symbol && board[2][2] == symbol) ||
                (board[0][2] == symbol && board[1][1] == symbol && board[2][0] == symbol))
            return true;
        return false;
    }


    // ############### Check if grid is full ###############
    public static boolean isGridFull(char[][] board) {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (board[i][j] == ' ')
                    return false;
        return true;
    }


    // ############### player move ###############
    public static void playerMove(char[][] board, Scanner scanner, String playerName, char symbol) {
        int row = -1, col = -1;
        while (true) {
            try {
                System.out.print(playerName + ", enter row (0-2): ");
                row = scanner.nextInt();
                System.out.print(playerName + ", enter column (0-2): ");
                col = scanner.nextInt();
                if (row >= 0 && row < 3 && col >= 0 && col < 3 && board[row][col] == ' ') {
                    board[row][col] = symbol;
                    break;
                } else {
                    System.out.println("Invalid move! Cell is occupied or out of range.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter numbers between 0 and 2.");
                scanner.nextLine();
            }
        }
    }


    // ############### AI Move ###############
    public static int[] aiMove(char[][] board, char aiSymbol, char humanSymbol) {
        int bestScore = Integer.MIN_VALUE;
        int[] move = new int[2]; // row, col

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == ' ') {
                    board[i][j] = aiSymbol;
                    int score = minimax(board, 0, false, aiSymbol, humanSymbol);
                    board[i][j] = ' ';
                    if (score > bestScore) {
                        bestScore = score;
                        move[0] = i;
                        move[1] = j;
                    }
                }
            }
        }
        return move;
    }


    // ############### Minimax Algorithm ###############
    public static int minimax(char[][] grid, int depth, boolean isMaximizing, char aiSymbol, char humanSymbol) {
        if (checkWin(grid, aiSymbol)) return 10 - depth;
        if (checkWin(grid, humanSymbol)) return depth - 10;
        if (isGridFull(grid)) return 0;
        if (isMaximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (grid[i][j] == ' ') {
                        grid[i][j] = aiSymbol;
                        int score = minimax(grid, depth + 1, false, aiSymbol, humanSymbol);
                        grid[i][j] = ' ';
                        bestScore = Math.max(score, bestScore);
                    }
                }
            }
            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (grid[i][j] == ' ') {
                        grid[i][j] = humanSymbol;
                        int score = minimax(grid, depth + 1, true, aiSymbol, humanSymbol);
                        grid[i][j] = ' ';
                        bestScore = Math.min(score, bestScore);
                    }
                }
            }
            return bestScore;
        }
    }


    // ############### 1-Player Game Loop ###############
    public static void play1Player(char[][] grid, Scanner scanner, String humanName, char humanSymbol, char aiSymbol) {
        boolean humanTurn = (humanSymbol == 'X');
        while (true) {
            grid(grid);
            if (humanTurn) {
                playerMove(grid, scanner, humanName, humanSymbol);
                if (checkWin(grid, humanSymbol)) {
                    grid(grid);
                    System.out.println(humanName + " wins!");
                    break;
                }
            } else {
                System.out.println("Computer's turn:");
                int[] move = aiMove(grid, aiSymbol, humanSymbol);
                grid[move[0]][move[1]] = aiSymbol;
                if (checkWin(grid, aiSymbol)) {
                    grid(grid);
                    System.out.println("Computer wins!");
                    break;
                }
            }
            if (isGridFull(grid)) {
                grid(grid);
                System.out.println("It's a draw!");
                break;
            }
            humanTurn = !humanTurn;
        }
    }

    // ############### 2-Player Game Loop ###############
    public static void play2Player(char[][] grid, Scanner scanner,
                                   String player1Name, char player1Symbol,
                                   String player2Name, char player2Symbol) {
        boolean player1Turn = (player1Symbol == 'X'); // X always goes first

        while (true) {
            grid(grid);

            if (player1Turn) {
                playerMove(grid, scanner, player1Name, player1Symbol);
                if (checkWin(grid, player1Symbol)) {
                    grid(grid);
                    System.out.println(player1Name + " wins!");
                    break;
                }
            } else {
                playerMove(grid, scanner, player2Name, player2Symbol);
                if (checkWin(grid, player2Symbol)) {
                    grid(grid);
                    System.out.println(player2Name + " wins!");
                    break;
                }
            }

            if (isGridFull(grid)) {
                grid(grid);
                System.out.println("It's a draw!");
                break;
            }

            player1Turn = !player1Turn; // switch turns
        }
    }
}