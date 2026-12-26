package com.marco97pa.puntiburraco;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GameModeRepositoryTest {
    @Test
    public void acceptsEachSupportedGameMode() {
        assertEquals(GameModeViewModel.TWO_PLAYERS,
                GameModeRepository.sanitize(GameModeViewModel.TWO_PLAYERS));
        assertEquals(GameModeViewModel.THREE_PLAYERS,
                GameModeRepository.sanitize(GameModeViewModel.THREE_PLAYERS));
        assertEquals(GameModeViewModel.FOUR_PLAYERS,
                GameModeRepository.sanitize(GameModeViewModel.FOUR_PLAYERS));
    }

    @Test
    public void defaultsInvalidGameModesToTwoPlayers() {
        assertEquals(GameModeViewModel.TWO_PLAYERS, GameModeRepository.sanitize(0));
        assertEquals(GameModeViewModel.TWO_PLAYERS, GameModeRepository.sanitize(5));
    }
}
