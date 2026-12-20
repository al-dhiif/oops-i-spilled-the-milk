package com.oops.world;

/** Node pada graf rute: satu lokasi + junction opsional di ujungnya + node induk (untuk kembali). */
public class RouteNode {

    private final Location location;
    private final RouteNode parent;
    private Junction junction;

    public RouteNode(Location location, RouteNode parent) {
        this.location = location;
        this.parent = parent;
    }

    public Location location() {
        return location;
    }

    public RouteNode parent() {
        return parent;
    }

    public Junction junction() {
        return junction;
    }

    public void setJunction(Junction junction) {
        this.junction = junction;
    }
}
