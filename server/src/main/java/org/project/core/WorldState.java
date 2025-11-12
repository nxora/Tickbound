package org.project.core;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class WorldState {
        private final Map<String, Position> players = new ConcurrentHashMap<>();
        private final Map<String, String> names = new ConcurrentHashMap<>();

        private static final double MAX_SPEED_PER_TICK = 1.0;
        private static final double MIN_X = 0.0, MAX_X = 100.0;
        private static final double MIN_Y = 0.0, MAX_Y = 100.0;


        public void addPlayer(String id) {
            players.put(id, new Position(50,50));
            names.put(id, "Dave");
        }

        public void removePlayer(String id) {
            players.remove(id);
        }

        public Set<String> getPlayerIds() {
            return Collections.unmodifiableSet(players.keySet());
        }

        public void setName(String playerId, String name) {
            if (name == null || name.isBlank()) return;
            String clean = name.trim();
            if (clean.length() > 30) clean = clean.substring(0, 30);
            names.put(playerId, clean);
        }

        public String getName(String playerId){
            return  names.getOrDefault(playerId, "Dave");
        }

        public void applyInput(String playerId, PlayerInput input) {
            Position p = players.get(playerId);
            if (p != null) {
              double reqDx = input.getDx();
              double reqDy = input.getDy();

              double mag = Math.hypot(reqDx, reqDy);
              double scale = 1.0;
              if (mag > MAX_SPEED_PER_TICK && mag > 0.0 ){
                  scale = MAX_SPEED_PER_TICK / mag;
              }

                double actualDx = reqDx * scale;
                double actualDy = reqDy * scale;

                p.x += actualDx;
                p.y += actualDy;

                p.x = Math.max(MIN_X, Math.min(MAX_X, p.x));
                p.y = Math.max(MIN_Y, Math.min(MAX_Y, p.y));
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


