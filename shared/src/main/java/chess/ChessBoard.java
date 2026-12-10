package chess;

import java.util.*;

import static chess.ChessGame.TeamColor.WHITE;
import static chess.ChessPiece.PieceType.KING;


/**
 * A chessboard that can hold and rearrange chess pieces.
 * <p>
 * Note: You can add to this class, but you may not alter
 * signature of the existing methods.
 */
public class ChessBoard {

    Map<String, ChessPiece> activePieces = new HashMap<>();

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ChessBoard that = (ChessBoard) o;
        return Objects.equals(activePieces, that.activePieces);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(activePieces);
    }

    public ChessBoard() {
    }

    public String toString(ChessGame.TeamColor teamColor) {
        return this.toString(teamColor == WHITE);
    }

    public String toString(ChessGame.TeamColor teamColor, ChessPosition testPosition) {
        return this.toString(teamColor == WHITE, testPosition);
    }

    public String toString(boolean asWhitePlayer) {
        return toString(asWhitePlayer, null);
    }

    public String toString(boolean asWhitePlayer, ChessPosition testPosition) {
        StringBuilder boardString = new StringBuilder();

        Collection<ChessPosition> validPositions = new ArrayList<>();

        if (testPosition != null) {
            ChessPiece testPiece = this.activePieces.get(testPosition.toString());
            Collection<ChessMove> validMoves = testPiece.pieceMoves(this, testPosition);
            for (var move : validMoves) {
                validPositions.add(move.end);
            }
        }

        int[] rowBounds = asWhitePlayer ? new int[]{8, 0} : new int[]{1, 9};
        int[] columnBounds = asWhitePlayer ? new int[]{1, 9} : new int[]{8, 0};
        int increment = asWhitePlayer ? 1 : -1;

        boolean isDarkSquare = asWhitePlayer;
        boardString.append("   Ａ  Ｂ  Ｃ  Ｄ  Ｅ  Ｆ  Ｇ  Ｈ  \n");

        for (int row = rowBounds[0]; row != rowBounds[1]; row -= increment) {
            boardString.append(row + " ");

            for (int column = columnBounds[0]; column != columnBounds[1]; column += increment) {
                ChessPosition currentPosition = new ChessPosition(row, column);

                if (column != columnBounds[0]) {
                    isDarkSquare = !isDarkSquare;
                }

                String squareColor = isDarkSquare ? "22m" : "242m";

                if (testPosition != null) {
                    if (currentPosition.equals(testPosition)) {
                        squareColor = "160m";
                    } else if (validPositions.contains(currentPosition)) {
                        squareColor = isDarkSquare ? "46m" : "15m";
                    }
                }

                boardString.append("[48;5;" + squareColor);

                if (!this.activePieces.containsKey(currentPosition.toString())) {
                    boardString.append("   ");
                    continue;
                }

                ChessPiece piece = this.activePieces.get(currentPosition.toString());

                if (piece.getTeamColor() == ChessGame.TeamColor.BLACK) {
                    boardString.append("[38;5;0m");
                }

                boardString.append(" ");

                switch(piece.pieceType) {
                    case PAWN:
                        boardString.append("♟");
                        break;
                    case KNIGHT:
                        boardString.append("♞");
                        break;
                    case QUEEN:
                        boardString.append("♛");
                        break;
                    case KING:
                        boardString.append("♚");
                        break;
                    case ROOK:
                        boardString.append("♜");
                        break;
                    case BISHOP:
                        boardString.append("♝");
                        break;
                }

                boardString.append(" ");
            }

            boardString.append("[49m");
            boardString.append("[39m");
            boardString.append(" " + row + "\n");
        }
        boardString.append("   Ａ  Ｂ  Ｃ  Ｄ  Ｅ  Ｆ  Ｇ  Ｈ  \n");
        return boardString.toString();
    }



    /**
     * Adds a chess piece to the chessboard
     *
     * @param position where to add the piece to
     * @param piece    the piece to add
     */

    public void addPiece(ChessPosition position, ChessPiece piece) {
        this.activePieces.put(position.toString(), piece);
    }

    public void addPiece(String position, ChessPiece piece) {
        this.activePieces.put(position, piece);
    }

    /**
     * Gets a chess piece on the chessboard
     *
     * @param position The position to get the piece from
     * @return Either the piece at the position, or null if no piece is at that
     * position
     */
    public ChessPiece getPiece(ChessPosition position) {
//        throw new RuntimeException("Not implemented");
        return this.activePieces.get(position.toString());
    }

    /**
     * Sets the board to the default starting board
     * (How the game of chess normally starts)
     */
    public void resetBoard() {
//        throw new RuntimeException("Not implemented");
        activePieces.clear();

        placePieces(ChessGame.TeamColor.BLACK);
        placePieces(WHITE);
    }

    public void placePieces(ChessGame.TeamColor color) {
        int row = 8;

        if (color == WHITE) {
            row = 1;
        }

        ChessPiece currentPiece;
        ChessPosition currentPosition;

        currentPiece = new ChessPiece(color, ChessPiece.PieceType.ROOK);
        currentPosition = new ChessPosition(row, 1);
        activePieces.put(currentPosition.toString(), currentPiece);
        currentPiece = new ChessPiece(color, ChessPiece.PieceType.ROOK);
        currentPosition = new ChessPosition(row, 8);
        activePieces.put(currentPosition.toString(), currentPiece);

        currentPiece = new ChessPiece(color, ChessPiece.PieceType.KNIGHT);
        currentPosition = new ChessPosition(row, 2);
        activePieces.put(currentPosition.toString(), currentPiece);
        currentPiece = new ChessPiece(color, ChessPiece.PieceType.KNIGHT);
        currentPosition = new ChessPosition(row, 7);
        activePieces.put(currentPosition.toString(), currentPiece);

        currentPiece = new ChessPiece(color, ChessPiece.PieceType.BISHOP);
        currentPosition = new ChessPosition(row, 3);
        activePieces.put(currentPosition.toString(), currentPiece);
        currentPiece = new ChessPiece(color, ChessPiece.PieceType.BISHOP);
        currentPosition = new ChessPosition(row, 6);
        activePieces.put(currentPosition.toString(), currentPiece);

        currentPiece = new ChessPiece(color, ChessPiece.PieceType.QUEEN);
        currentPosition = new ChessPosition(row, 4);
        activePieces.put(currentPosition.toString(), currentPiece);

        currentPiece = new ChessPiece(color, KING);
        currentPosition = new ChessPosition(row, 5);
        activePieces.put(currentPosition.toString(), currentPiece);

        row = 7;

        if (color == WHITE) {
            row = 2;
        }

        for (int col = 1; col <= 8; col++) {
            currentPiece = new ChessPiece(color, ChessPiece.PieceType.PAWN);
            currentPosition = new ChessPosition(row, col);
            activePieces.put(currentPosition.toString(), currentPiece);
        }
    }

    public ChessPosition getKingPosition(ChessGame.TeamColor teamColor) {
        ChessPosition kingPosition = null;

        for (var entry : this.activePieces.entrySet()) {
            if (entry.getValue().getTeamColor() == teamColor) {
                if (entry.getValue().getPieceType() == KING) {
                    kingPosition = new ChessPosition(entry.getKey());
                    break;
                }
            }
        }

        return kingPosition;
    }

    public Collection<ChessMove> getTeamMoves(ChessGame.TeamColor teamColor) {
        Collection<ChessMove> teamMoves = new ArrayList<>();

        for (var entry : this.activePieces.entrySet()) {
            if (entry.getValue().getTeamColor() == teamColor) {
                Collection<ChessMove> pieceMoves = entry.getValue().pieceMoves(this, new ChessPosition(entry.getKey()));
                teamMoves.addAll(pieceMoves);
            }
        }

//        System.out.println("DEBUG: opposing moves " + teamMoves.toString());
        return teamMoves;
    }

    public ChessBoard copy() {
        ChessBoard newBoard = new ChessBoard();
        ChessPiece currentPiece;

        for (var entry : this.activePieces.keySet()) {
            currentPiece = this.activePieces.get(entry);
            newBoard.addPiece(entry, currentPiece);
        }

        return newBoard;
    }

    public ChessBoard moveCopy(ChessMove move) {
        ChessBoard newBoard = new ChessBoard();
        ChessPiece currentPiece;

        for (var entry : this.activePieces.keySet()) {
            currentPiece = this.activePieces.get(entry);
            if (Objects.equals(new ChessPosition(entry), move.getStartPosition())) {
                newBoard.addPiece(move.getEndPosition(), currentPiece);
            } else if (!Objects.equals(new ChessPosition(entry), move.getEndPosition())) {
                newBoard.addPiece(entry, currentPiece);
            }
        }

        return newBoard;
    }
}
