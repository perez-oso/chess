package chess;

import java.util.Objects;

/**
 * Represents moving a chess piece on a chessboard
 * <p>
 * Note: You can add to this class, but you may not alter
 * signature of the existing methods.
 */
public class ChessMove {
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ChessMove chessMove = (ChessMove) o;
        return Objects.equals(start, chessMove.start) && Objects.equals(end, chessMove.end) && promotion == chessMove.promotion;
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end, promotion);
    }

    ChessPosition start, end;
    ChessPiece.PieceType promotion;
    public ChessMove(ChessPosition startPosition, ChessPosition endPosition,
                     ChessPiece.PieceType promotionPiece) {
        this.start = startPosition;
        this.end = endPosition;
        this.promotion = promotionPiece;
    }

    public ChessMove(String string) {
        ChessMove move = stringToChessMove(string);
        this.start = move.getStartPosition();
        this.end = move.getEndPosition();
        this.promotion = null;
    }

    public ChessMove(String string, String promotion) {
        ChessMove move = stringToChessMove(string);
        this.start = move.getStartPosition();
        this.end = move.getEndPosition();
        this.promotion = switch(promotion) {
            case "q" -> ChessPiece.PieceType.QUEEN;
            case "k" -> ChessPiece.PieceType.KING;
            case "n" -> ChessPiece.PieceType.KNIGHT;
            case "b" -> ChessPiece.PieceType.BISHOP;
            default -> throw new IllegalStateException("Unexpected value: " + promotion);
        };
    }

    public static ChessMove stringToChessMove(String position) {
        if (position.length() != 4) {
            return null;
        }

        String start = position.substring(0, 2);
        String end = position.substring(2, 4);

        ChessPosition startPosition = ChessPosition.stringToPosition(start);
        ChessPosition endPosition = ChessPosition.stringToPosition(end);

        if (startPosition == null || endPosition == null) {
            return null;
        }

        return new ChessMove(startPosition, endPosition, null);
    }

    /**
     * @return ChessPosition of starting location
     */
    public ChessPosition getStartPosition() {

//      throw new RuntimeException("Not implemented");
        return this.start;
    }

    /**
     * @return ChessPosition of ending location
     */
    public ChessPosition getEndPosition() {
//        throw new RuntimeException("Not implemented");
        return this.end;
    }

    /**
     * Gets the type of piece to promote a pawn to if pawn promotion is part of this
     * chess move
     *
     * @return Type of piece to promote a pawn to, or null if no promotion
     */
    public ChessPiece.PieceType getPromotionPiece() {
//        throw new RuntimeException("Not implemented");
        return this.promotion;
    }

    @Override
    public String toString() {
        return this.start.toString() + "->" + this.end.toString();// + " (" + this.promotion + ")";
  }
}
