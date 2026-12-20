package com.oops.world;

import java.util.List;

/** Persimpangan di ujung sebuah node: pemain memilih salah satu cabang. */
public record Junction(List<RouteNode> options) {
}
