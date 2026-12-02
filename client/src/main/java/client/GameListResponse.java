package client;

import java.util.Collection;
import java.util.Set;

public record GameListResponse(int responseCode, Collection<String> gameList) {
}
