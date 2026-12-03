package client;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public record GameListResponse(int responseCode, Map<Integer, String> games) {
}
