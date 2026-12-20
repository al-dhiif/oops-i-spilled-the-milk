package com.oops.world;

import java.util.List;

/** Graf rute: FARM → PLAINS → [Junction] → SEASIDE | FOREST. Bisa diperluas. */
public class RouteGraph {

    private final RouteNode plains;
    private final java.util.Map<Location.Id, RouteNode> byId = new java.util.EnumMap<>(Location.Id.class);

    public RouteGraph() {
        plains = new RouteNode(Location.plains(), null);
        RouteNode forest = new RouteNode(Location.forest(), plains);
        RouteNode seaside = new RouteNode(Location.seaside(), forest);
        plains.setJunction(new Junction(List.of(forest, seaside)));
        forest.setJunction(new Junction(List.of(seaside)));
        byId.put(Location.Id.PLAINS, plains);
        byId.put(Location.Id.FOREST, forest);
        byId.put(Location.Id.SEASIDE, seaside);
    }

    /** @return node rute untuk lokasi (null untuk FARM, karena farm adalah hub, bukan node rute). */
    public RouteNode byId(Location.Id id) {
        return byId.get(id);
    }

    /** Node pertama saat berangkat dari farm. */
    public RouteNode start() {
        return plains;
    }
}
