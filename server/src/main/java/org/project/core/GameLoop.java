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
        private final WorldState worldState = new WorldState();

        public GameLoop(int ticksPerSecond) {
            this.ticksPerSecond = ticksPerSecond;
        }

        public void start() {
            long period = 1000L / ticksPerSecond;
            scheduler.scheduleAtFixedRate(this::tick, 0, period, TimeUnit.MILLISECONDS);
            log.info("GameLoop started @ {} tps", ticksPerSecond);
        }

        public void stop() {
            scheduler.shutdownNow();
            log.info("GameLoop stopped");
        }

        public void addPlayer(String playerId, Channel channel) {
            playerChannels.put(playerId, channel);
            inputQueues.put(playerId, new ConcurrentLinkedQueue<>());
            worldState.addPlayer(playerId);
        }

        public void removePlayer(String playerId) {
            playerChannels.remove(playerId);
            inputQueues.remove(playerId);
            worldState.removePlayer(playerId);
        }

        public void offerInput(String playerId, PlayerInput input) {
            Queue<PlayerInput> q = inputQueues.get(playerId);
            if (q != null) q.offer(input);
        }

        void tick() {
            // Consume inputs and update world
            for (String pid : worldState.getPlayerIds()) {
                Queue<PlayerInput> q = inputQueues.get(pid);
                while (q != null && !q.isEmpty()) {
                    PlayerInput in = q.poll();//wat does this do
                    if (in != null) {
                        worldState.applyInput(pid, in);
                    }
                }
            }
            // For MVP: broadcast full state (serialize simple text)
            broadcastState();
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
    }
