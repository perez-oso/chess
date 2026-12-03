package service;

import model.GameData;
import java.util.Collection;
import java.util.Map;

public record ListGamesResult(Map<Integer, String> games) {
}
