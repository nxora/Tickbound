package org.project.core;

public class PlayerInput {
    private final String playerId;
    private final double dx;
    private final double dy;

    private final String chatMessage;
    private final String nameChange;
    private final boolean ping;

    private final InputType type;

    public enum InputType { MOVE, CHAT, NAME, PING }

    public PlayerInput(String playerId, double dx, double dy) {
        this.playerId = playerId;
        this.dx = dx;
        this.dy = dy;
        this.chatMessage = null;
        this.nameChange = null;
        this.ping = false;
        this.type = InputType.MOVE;
    }

    public static PlayerInput chat(String playerId, String msg) {
        PlayerInput p = new PlayerInput(playerId, 0,0);
        p.chatMessage = msg;// cannot assign a value to final variable chatMessage
        throw new UnsupportedOperationException("Use builder below");
    }

    public static PlayerInput move(String playerId, double dx, double dy){
        return new PlayerInput(playerId, dx,dy, null, null, false, InputType.MOVE);
    }

    public static PlayerInput chatMsg(String playerId, String message) {
        return new PlayerInput(playerId, 0, 0, message, null, false, InputType.CHAT);
    }

    // factory name change
    public static PlayerInput nameChange(String playerId, String name) {
        return new PlayerInput(playerId, 0, 0, null, name, false, InputType.NAME);
    }

    public static PlayerInput ping(String playerId) {
        return new PlayerInput(playerId, 0, 0, null, null, true, InputType.PING);
    }

    private PlayerInput(String playerId, double dx, double dy, String chatMessage, String nameChange, boolean ping, InputType type) {
        this.playerId = playerId;
        this.dx = dx;
        this.dy = dy;
        this.chatMessage = chatMessage;
        this.nameChange = nameChange;
        this.ping = ping;
        this.type = type;
    }

    public String getPlayerId() { return playerId; }
    public double getDx() { return dx; }
    public double getDy() { return dy; }

    public boolean isMovement() { return type == InputType.MOVE; }
    public boolean isChat() { return type == InputType.CHAT; }
    public boolean isNameChange() { return type == InputType.NAME; }
    public boolean isPing() { return type == InputType.PING; }

    public String getChatMessage() { return chatMessage; }
    public String getName() { return nameChange; }
}


