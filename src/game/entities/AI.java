package game.entities;

import game.level.*;
/**
 * Interface for entities that have artificial intelligence behavior.
 * AI entities can update their state based on the current level
 * @author Allen Joshy
 */
public interface AI {
    /**
     * Updates the AI entity's behavior based on the current level state.
     * @param level The current level containing game state information
     */
    void updateAI(Level level);
}
