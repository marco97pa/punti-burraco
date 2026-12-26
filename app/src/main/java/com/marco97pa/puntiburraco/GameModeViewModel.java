package com.marco97pa.puntiburraco;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.annotation.NonNull;

/**
 * Owns navigation state for the scoring screen.  It deliberately contains no
 * view references or scoring logic, so an Activity recreation cannot make the
 * selected game mode depend on a stale Activity/Fragment instance.
 */
public class GameModeViewModel extends ViewModel {
    public static final int TWO_PLAYERS = 2;
    public static final int THREE_PLAYERS = 3;
    public static final int FOUR_PLAYERS = 4;

    private final GameModeRepository repository;
    private int mode;

    GameModeViewModel(GameModeRepository repository) {
        this.repository = repository;
        this.mode = repository.loadMode();
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        if (mode == TWO_PLAYERS || mode == THREE_PLAYERS || mode == FOUR_PLAYERS) {
            this.mode = mode;
            repository.saveMode(mode);
        }
    }

    public static final class Factory implements ViewModelProvider.Factory {
        private final GameModeRepository repository;

        public Factory(GameModeRepository repository) {
            this.repository = repository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(GameModeViewModel.class)) {
                return (T) new GameModeViewModel(repository);
            }
            throw new IllegalArgumentException("Unknown ViewModel class " + modelClass);
        }
    }
}
