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

    Map<ChessPosition, ChessPiece> activePieces;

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
        activePieces = new HashMap<ChessPosition, ChessPiece>() {};
        return;
    }

    public String toString(ChessGame.TeamColor teamColor) {
        StringBuilder boardString = new StringBuilder();
        int[] bounds = teamColor == WHITE ? new int[]{8, 0, 1, 9} : new int[]{1, 9, 8, 0};
        int increment = teamColor == WHITE ? 1 : -1;

        for (int row = bounds[0]; row != bounds[1]; row -= increment) {
            for (int column = bounds[2]; column != bounds[3]; column += increment) {
                ChessPosition currentPosition = new ChessPosition(row, column);
                boardString.append("|");

                if (!this.activePieces.containsKey(currentPosition)) {
                    boardString.append(" ");
                    continue;
                }

                ChessPiece piece = this.activePieces.get(currentPosition);

                if (piece.getTeamColor() == ChessGame.TeamColor.BLACK) {
                    switch(piece.pieceType) {
                        case PAWN:
                            boardString.append("p");
                            break;
                        case KNIGHT:
                            boardString.append("n");
                            break;
                        case QUEEN:
                            boardString.append("q");
                            break;
                        case KING:
                            boardString.append("k");
                            break;
                        case ROOK:
                            boardString.append("r");
                            break;
                        case BISHOP:
                            boardString.append("b");
                            break;
                    }
                } else {
                    switch(piece.pieceType) {
                        case PAWN:
                            boardString.append("P");
                            break;
                        case KNIGHT:
                            boardString.append("N");
                            break;
                        case QUEEN:
                            boardString.append("Q");
                            break;
                        case KING:
                            boardString.append("K");
                            break;
                        case ROOK:
                            boardString.append("R");
                            break;
                        case BISHOP:
                            boardString.append("B");
                            break;
                    }
                }
            }
                boardString.append("|");
                boardString.append("\n");
        }

        return boardString.toString();
    }



    /**
     * Adds a chess piece to the chessboard
     *
     * @param position where to add the piece to
     * @param piece    the piece to add
     */

    public void addPiece(ChessPosition position, ChessPiece piece) {
//        throw new RuntimeException("Not implemented");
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
        return this.activePieces.get(position);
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
        activePieces.put(currentPosition, currentPiece);
        currentPiece = new ChessPiece(color, ChessPiece.PieceType.ROOK);
        currentPosition = new ChessPosition(row, 8);
        activePieces.put(currentPosition, currentPiece);

        currentPiece = new ChessPiece(color, ChessPiece.PieceType.KNIGHT);
        currentPosition = new ChessPosition(row, 2);
        activePieces.put(currentPosition, currentPiece);
        currentPiece = new ChessPiece(color, ChessPiece.PieceType.KNIGHT);
        currentPosition = new ChessPosition(row, 7);
        activePieces.put(currentPosition, currentPiece);

        currentPiece = new ChessPiece(color, ChessPiece.PieceType.BISHOP);
        currentPosition = new ChessPosition(row, 3);
        activePieces.put(currentPosition, currentPiece);
        currentPiece = new ChessPiece(color, ChessPiece.PieceType.BISHOP);
        currentPosition = new ChessPosition(row, 6);
        activePieces.put(currentPosition, currentPiece);

        currentPiece = new ChessPiece(color, ChessPiece.PieceType.QUEEN);
        currentPosition = new ChessPosition(row, 4);
        activePieces.put(currentPosition, currentPiece);

        currentPiece = new ChessPiece(color, KING);
        currentPosition = new ChessPosition(row, 5);
        activePieces.put(currentPosition, currentPiece);

        row = 7;

        if (color == WHITE) {
            row = 2;
        }

        for (int col = 1; col <= 8; col++) {
            currentPiece = new ChessPiece(color, ChessPiece.PieceType.PAWN);
            currentPosition = new ChessPosition(row, col);
            activePieces.put(currentPosition, currentPiece);
        }
    }

    public ChessPosition getKingPosition(ChessGame.TeamColor teamColor) {
        ChessPosition kingPosition = null;

        for (var entry : this.activePieces.entrySet()) {
            if (entry.getValue().getTeamColor() == teamColor) {
                if (entry.getValue().getPieceType() == KING) {
                    kingPosition = entry.getKey();
                    break;
                }
            }
        }

//        System.out.println("DEBUG: KING @ " + kingPosition);
        return kingPosition;
    }

    public Collection<ChessMove> getTeamMoves(ChessGame.TeamColor teamColor) {
        Collection<ChessMove> teamMoves = new ArrayList<ChessMove>();

        for (var entry : this.activePieces.entrySet()) {
            if (entry.getValue().getTeamColor() == teamColor) {
                Collection<ChessMove> pieceMoves = entry.getValue().pieceMoves(this, entry.getKey());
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
            if (Objects.equals(entry, move.getStartPosition())) {
                newBoard.addPiece(move.getEndPosition(), currentPiece);
            } else if (!Objects.equals(entry, move.getEndPosition())) {
                newBoard.addPiece(entry, currentPiece);
            }
        }

        return newBoard;
    }
}
