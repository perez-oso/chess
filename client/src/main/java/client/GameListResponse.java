package client;

import model.GameData;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public record GameListResponse(int responseCode, Collection<GameData> games) {
}
