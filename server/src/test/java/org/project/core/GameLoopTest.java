package org.project.core;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

public class GameLoopTest {
        @Test
        public void testApplyInputUpdatesPosition() throws Exception {
            GameLoop loop = new GameLoop(10);
            // don't start scheduled executor for unit test; call tick() reflectively or via package-private method
            String pid = "player1";
            loop.addPlayer(pid, new EmbeddedChannel());
            loop.offerInput(pid, new PlayerInput(pid, 1.0, 0.5));
            // invoke tick via reflection (tick is package-private)
            loop.tick(); // if tick is package-private; else adjust visibility for testing
            // We expect worldState to have updated position (can't access directly unless we add getter).
            // For the starter, add a test helper to WorldState or change visibility to assert.
            // This skeleton test assumes you add `getPosition` helper — implement assertions accordingly.
        }
    }


