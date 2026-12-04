package chess;

import java.util.Objects;

/**
 * Represents a single square position on a chess board
 * <p>
 * Note: You can add to this class, but you may not alter
 * signature of the existing methods.
 */
public class ChessPosition {
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ChessPosition that = (ChessPosition) o;
        return row == that.row && column == that.column;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }

    int row, column;

    public ChessPosition(int r, int c) {
        this.row = r;
        this.column = c;
    }

    public ChessPosition(String coordinates) {
        String[] parts = coordinates.replace("{", "").replace("}", "").split(",");
        this.row = Integer.parseInt(parts[0].trim());
        this.column = Integer.parseInt(parts[1].trim());
    }

    /**
     * @return which row this position is in
     * 1 codes for the bottom row
     */
    public int getRow() {
//        throw new RuntimeException("Not implemented");
        return this.row;
    }

    /**
     * @return which column this position is in
     * 1 codes for the left column
     */
    public int getColumn() {
//        throw new RuntimeException("Not implemented");
        return this.column;
    }

    @Override
    public String toString() {
        return "{" + this.getRow() + ", " +  this.getColumn() + "}";
    }
}
