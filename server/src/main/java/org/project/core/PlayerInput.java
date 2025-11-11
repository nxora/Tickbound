package org.project.core;

public class PlayerInput {
        private final String playerId;
        private final double dx;
        private final double dy;

        public PlayerInput(String playerId, double dx, double dy) {
            this.playerId = playerId;
            this.dx = dx;
            this.dy = dy;
        }

        public String getPlayerId() { return playerId; }
        public double getDx() { return dx; }
        public double getDy() { return dy; }
    }


