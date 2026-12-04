package client;

import chess.ChessBoard;
import model.GameData;

import java.util.Map;
public record JoinGameResponse(int responseCode, GameData game) {
}
