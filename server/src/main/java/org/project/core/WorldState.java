package org.project.core;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class WorldState {
        private final Map<String, Position> players = new ConcurrentHashMap<>();


        public void addPlayer(String id) {
            players.put(id, new Position(0,0));
        }

        public void removePlayer(String id) {
            players.remove(id);
        }

        public Set<String> getPlayerIds() {
            return Collections.unmodifiableSet(players.keySet());
        }

        public void applyInput(String playerId, PlayerInput input) {
            Position p = players.get(playerId);
            if (p != null) {
                // naive movement
                p.x += input.getDx();
                p.y += input.getDy();
            }
        }

        public String serialize() {
            StringBuilder sb = new StringBuilder();
            sb.append("SNAPSHOT\n");
            players.forEach((id, pos) -> sb.append(id).append(" ").append(pos.x).append(" ").append(pos.y).append("\n"));
            return sb.toString();
        }

        private static class Position {
            double x, y;
            Position(double x, double y) { this.x = x; this.y = y; }
        }
    }


