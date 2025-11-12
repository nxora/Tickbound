package org.project.core;

import io.netty.channel.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.*;

public class GameLoop {
    private static final Logger log = LoggerFactory.getLogger(GameLoop.class);
    private final int ticksPerSecond;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final ConcurrentMap<String, Channel> playerChannels = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Queue<PlayerInput>> inputQueues = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Long> lastSeen = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, TokenBucket> tokenBuckets = new ConcurrentHashMap<>();

    private final WorldState worldState = new WorldState();

    private static final long IDLE_TIMEOUT_MS = 10_000L;
    private static final int TOKENS_PER_SECOND = 10;
    private static final int MAX_BURST = 20;

    public GameLoop(int ticksPerSecond) {
        this.ticksPerSecond = ticksPerSecond;
    }

    public void start() {
        long period = 1000L / ticksPerSecond;
        scheduler.scheduleAtFixedRate(this::tick, 0, period, TimeUnit.MILLISECONDS);
        scheduler.scheduleAtFixedRate(this::refillTokens, 0, 1, TimeUnit.SECONDS);
        log.info("GameLoop started @ {} tps", ticksPerSecond);
    }

    public void stop() {
        scheduler.shutdownNow();
        log.info("GameLoop stopped");
    }

    public void addPlayer(String playerId, Channel channel) {
        playerChannels.put(playerId, channel);
        inputQueues.put(playerId, new ConcurrentLinkedQueue<>());
        lastSeen.put(playerId, System.currentTimeMillis());
        tokenBuckets.put(playerId, new TokenBucket(TOKENS_PER_SECOND, MAX_BURST));
        worldState.addPlayer(playerId);
    }

    public void removePlayer(String playerId) {
        playerChannels.remove(playerId);
        inputQueues.remove(playerId);
        lastSeen.remove(playerId);
        tokenBuckets.remove(playerId);
        worldState.removePlayer(playerId);
    }

    public void offerInput(String playerId, PlayerInput input) {
        TokenBucket bucket = tokenBuckets.get(playerId);
        if (bucket == null) return;

        if (!bucket.tryConsume()) {
            return;
        }

        Queue<PlayerInput> q = inputQueues.get(playerId);
        if (q != null) q.offer(input);
        lastSeen.put(playerId, System.currentTimeMillis());
    }

    void tick() {
        long now = System.currentTimeMillis();

         for (String pid : new HashSet<>(worldState.getPlayerIds())) {
            Long seen = lastSeen.get(pid);
            if (seen == null) continue;
            if (now - seen > IDLE_TIMEOUT_MS) {
                log.info("Player {} timed out (idle). Removing.", pid);
                Channel ch = playerChannels.get(pid);
                if (ch != null && ch.isOpen()) {
                    ch.close();
                } else {
                    removePlayer(pid);
                }
            }
        }

         for (String pid : worldState.getPlayerIds()) {
            Queue<PlayerInput> q = inputQueues.get(pid);
            while (q != null) {
                PlayerInput in = q.poll();
                if (in == null) break;
                if (in.isMovement()) {
                    worldState.applyInput(pid, in);
                } else if (in.isChat()) {
                    broadcastChat(pid, in.getChatMessage());
                } else if (in.isNameChange()) {
                    worldState.setName(pid, in.getName());
                } else if (in.isPing()) {
                 }
            }
        }

        broadcastState();
    }

    private void refillTokens() {
        for (Map.Entry<String, TokenBucket> e : tokenBuckets.entrySet()) {
            e.getValue().refill();
        }
    }

    private void broadcastChat(String fromPlayerId, String message) {
        String senderName = worldState.getName(fromPlayerId);
        String out = String.format("CHAT %s: %s\n", senderName, sanitize(message));
        byte[] bytes = out.getBytes();
        for (Channel ch : playerChannels.values()) {
            if (ch.isActive()) {
                ch.writeAndFlush(ch.alloc().buffer(bytes.length).writeBytes(bytes));
            }
        }
    }

    private String sanitize(String s) {
        if (s == null) return "";
        String t = s.trim();
        if (t.length() > 200) return t.substring(0, 200);
        return t.replaceAll("[\\r\\n]+"," ");
    }

    private void broadcastState() {
        String snapshot = worldState.serialize();
        byte[] bytes = snapshot.getBytes();
        for (Channel ch : playerChannels.values()) {
            if (ch.isActive()) {
                ch.writeAndFlush(ch.alloc().buffer(bytes.length).writeBytes(bytes));
            }
        }
    }

    private static class TokenBucket {
        private final int refillAmount;
        private final int capacity;
        private int tokens;

        public TokenBucket(int refillAmount, int capacity) {
            this.refillAmount = refillAmount;
            this.capacity = capacity;
            this.tokens = capacity;
        }

        public synchronized boolean tryConsume() {
            if (tokens <= 0) return false;
            tokens--;
            return true;
        }

        public synchronized void refill() {
            tokens = Math.min(capacity, tokens + refillAmount);
        }
    }

    public void sendToPlayer(String playerId, String text) {
        Channel ch = playerChannels.get(playerId);
        if (ch != null && ch.isActive()) {
            byte[] bytes = text.getBytes();
            ch.writeAndFlush(ch.alloc().buffer(bytes.length).writeBytes(bytes));
        }
    }
}
