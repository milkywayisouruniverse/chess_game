import java.util.Scanner;

// ------------ ENUMS & BASIC TYPES ------------

enum Color {
    WHITE, BLACK
}

class Position {
    int row;
    int col;

    Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    static Position fromAlgebraic(String alg) {
        char file = alg.charAt(0);
        char rank = alg.charAt(1);
        int col = file - 'a';
        int row = 8 - (rank - '0');
        return new Position(row, col);
    }

    String toAlgebraic() {
        char file = (char) ('a' + col);
        char rank = (char) ('0' + (8 - row));
        return "" + file + rank;
    }
}

// ------------ PIECES ------------

abstract class Piece {
    Color color;
    char symbol;

    Piece(Color color, char symbol) {
        this.color = color;
        this.symbol = symbol;
    }

    abstract boolean isValidMove(Board board, Position from, Position to);

    @Override
    public String toString() {
        return color == Color.WHITE
                ? String.valueOf(Character.toUpperCase(symbol))
                : String.valueOf(Character.toLowerCase(symbol));
    }
}

class Rook extends Piece {
    Rook(Color color) { super(color, 'r'); }

    @Override
    boolean isValidMove(Board board, Position from, Position to) {
        if (from.row != to.row && from.col != to.col) return false;
        return board.isPathClear(from, to);
    }
}

class Bishop extends Piece {
    Bishop(Color color) { super(color, 'b'); }

    @Override
    boolean isValidMove(Board board, Position from, Position to) {
        int dr = Math.abs(from.row - to.row);
        int dc = Math.abs(from.col - to.col);
        if (dr != dc) return false;
        return board.isPathClear(from, to);
    }
}

class Queen extends Piece {
    Queen(Color color) { super(color, 'q'); }

    @Override
    boolean isValidMove(Board board, Position from, Position to) {
        int dr = Math.abs(from.row - to.row);
        int dc = Math.abs(from.col - to.col);
        boolean straight = (from.row == to.row || from.col == to.col);
        boolean diagonal = (dr == dc);
        if (!straight && !diagonal) return false;
        return board.isPathClear(from, to);
    }
}

class Knight extends Piece {
    Knight(Color color) { super(color, 'n'); }

    @Override
    boolean isValidMove(Board board, Position from, Position to) {
        int dr = Math.abs(from.row - to.row);
        int dc = Math.abs(from.col - to.col);
        return (dr == 2 && dc == 1) || (dr == 1 && dc == 2);
    }
}

class King extends Piece {
    King(Color color) { super(color, 'k'); }

    @Override
    boolean isValidMove(Board board, Position from, Position to) {
        int dr = Math.abs(from.row - to.row);
        int dc = Math.abs(from.col - to.col);
        return dr <= 1 && dc <= 1;
    }
}

class Pawn extends Piece {
    Pawn(Color color) { super(color, 'p'); }

    @Override
    boolean isValidMove(Board board, Position from, Position to) {
        int dir = (color == Color.WHITE) ? -1 : 1;
        int startRow = (color == Color.WHITE) ? 6 : 1;

        int dr = to.row - from.row;
        int dc = Math.abs(to.col - from.col);

        Piece target = board.getPiece(to);

        if (dc == 0) {
            if (dr == dir && target == null) return true;
            if (from.row == startRow && dr == 2 * dir && target == null) {
                Position mid = new Position(from.row + dir, from.col);
                return board.getPiece(mid) == null;
            }
            return false;
        }

        if (dc == 1 && dr == dir && target != null && target.color != color) {
            return true;
        }

        return false;
    }
}

// ------------ BOARD ------------

class Board {
    Piece[][] grid = new Piece[8][8];

    Board() { setupInitialPosition(); }

    void setupInitialPosition() {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                grid[r][c] = null;

        for (int c = 0; c < 8; c++) {
            grid[6][c] = new Pawn(Color.WHITE);
            grid[1][c] = new Pawn(Color.BLACK);
        }

        grid[7][0] = grid[7][7] = new Rook(Color.WHITE);
        grid[0][0] = grid[0][7] = new Rook(Color.BLACK);

        grid[7][1] = grid[7][6] = new Knight(Color.WHITE);
        grid[0][1] = grid[0][6] = new Knight(Color.BLACK);

        grid[7][2] = grid[7][5] = new Bishop(Color.WHITE);
        grid[0][2] = grid[0][5] = new Bishop(Color.BLACK);

        grid[7][3] = new Queen(Color.WHITE);
        grid[0][3] = new Queen(Color.BLACK);

        grid[7][4] = new King(Color.WHITE);
        grid[0][4] = new King(Color.BLACK);
    }

    Piece getPiece(Position p) { return grid[p.row][p.col]; }

    void setPiece(Position p, Piece piece) { grid[p.row][p.col] = piece; }

    boolean isPathClear(Position from, Position to) {
        int dr = Integer.compare(to.row, from.row);
        int dc = Integer.compare(to.col, from.col);

        int r = from.row + dr;
        int c = from.col + dc;
        while (r != to.row || c != to.col) {
            if (grid[r][c] != null) return false;
            r += dr;
            c += dc;
        }
        return true;
    }

    Position findKing(Color color) {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (grid[r][c] instanceof King && grid[r][c].color == color)
                    return new Position(r, c);
        return null;
    }

    void print() {
        System.out.println("  +------------------------+");
        for (int r = 0; r < 8; r++) {
            System.out.print((8 - r) + " | ");
            for (int c = 0; c < 8; c++)
                System.out.print((grid[r][c] == null ? ".  " : grid[r][c] + "  "));
            System.out.println("|");
        }
        System.out.println("  +------------------------+");
        System.out.println("    a  b  c  d  e  f  g  h");
    }
}

// ------------ GAME ENGINE ------------

class Game {
    Board board = new Board();
    Color turn = Color.WHITE;
    boolean gameOver = false;

    boolean move(String moveStr) {
        if (moveStr.length() != 4) {
            System.out.println("Use format like e2e4");
            return false;
        }

        Position from = Position.fromAlgebraic(moveStr.substring(0, 2));
        Position to = Position.fromAlgebraic(moveStr.substring(2, 4));

        Piece piece = board.getPiece(from);
        if (piece == null) {
            System.out.println("No piece on " + from.toAlgebraic());
            return false;
        }
        if (piece.color != turn) {
            System.out.println("It's " + turn + " to move!");
            return false;
        }

        Piece target = board.getPiece(to);
        if (target != null && target.color == turn) {
            System.out.println("You cannot capture your own piece.");
            return false;
        }

        if (!piece.isValidMove(board, from, to)) {
            System.out.println("Illegal move for that piece.");
            return false;
        }

        // simulate
        board.setPiece(from, null);
        board.setPiece(to, piece);

        if (isInCheck(turn)) {
            board.setPiece(from, piece);
            board.setPiece(to, target);
            System.out.println("Illegal move: King would be in check.");
            return false;
        }

        turn = (turn == Color.WHITE) ? Color.BLACK : Color.WHITE;

        if (isInCheck(turn)) {
            if (hasNoLegalMoves(turn)) {
                System.out.println("Checkmate! " + (turn == Color.WHITE ? "Black" : "White") + " loses.");
                gameOver = true;
            } else System.out.println("Check to " + turn + "!");
        } else if (hasNoLegalMoves(turn)) {
            System.out.println("Stalemate! Draw.");
            gameOver = true;
        }

        return true;
    }

    boolean isInCheck(Color color) {
        Position kingPos = board.findKing(color);
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                Piece p = board.grid[r][c];
                if (p != null && p.color != color)
                    if (p.isValidMove(board, new Position(r, c), kingPos))
                        return true;
            }
        return false;
    }

    boolean hasNoLegalMoves(Color color) {
        for (int r1 = 0; r1 < 8; r1++)
            for (int c1 = 0; c1 < 8; c1++) {
                Piece p = board.grid[r1][c1];
                if (p == null || p.color != color) continue;
                Position from = new Position(r1, c1);

                for (int r2 = 0; r2 < 8; r2++)
                    for (int c2 = 0; c2 < 8; c2++) {
                        Position to = new Position(r2, c2);
                        Piece target = board.getPiece(to);
                        if (target != null && target.color == color) continue;
                        if (!p.isValidMove(board, from, to)) continue;

                        board.setPiece(from, null);
                        board.setPiece(to, p);
                        boolean inCheck = isInCheck(color);
                        board.setPiece(from, p);
                        board.setPiece(to, target);

                        if (!inCheck) return false;
                    }
            }
        return true;
    }
}

// ------------ MAIN (RUN THE GAME) ------------

public class ChessGame {
    public static void main(String[] args) {
        Game game = new Game();
        Scanner sc = new Scanner(System.in);

        System.out.println("Welcome to Pro Chess!");
        System.out.println("Enter moves in format: e2e4");
        System.out.println("Type 'exit' to quit.\n");

        while (!game.gameOver) {
            game.board.print();
            System.out.println("Turn: " + game.turn);
            System.out.print("Your move: ");
            String input = sc.nextLine().trim().toLowerCase();

            if (input.equals("exit")) break;
            if (!input.isEmpty()) game.move(input);
        }

        System.out.println("Game Over.");
        sc.close();
    }
}
