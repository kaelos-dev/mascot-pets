package dev.kaelos.mascotpets.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

@State(
        name = "MascotPetsSettings",
        storages = @Storage("mascotPetsSettings.xml")
)
public final class MascotPetsSettings implements PersistentStateComponent<MascotPetsSettings.State> {
    public static final class State {
        public boolean overlayVisible = true;
        public StackMode stackMode = StackMode.CLAWD_ON_CAT;
        public MascotLanguage language = MascotLanguage.RU;
        public boolean freeRoam = true;
        public boolean showPurpleCat = true;
        public boolean showCoffeeCup = true;
        public boolean auroraCape = false;
        public boolean clawdGlasses = false;
        public boolean speechBubbles = true;
        public boolean randomChatter = true;
        public int pixelScale = 4;
        public int sleepTimeoutSeconds = 45;
        public int catOffsetRight = 64;
        public int catOffsetBottom = 36;
        public int clawdOffsetRight = 128;
        public int clawdOffsetBottom = 36;
    }

    private State state = new State();

    @Override
    public @NotNull State getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull State state) {
        this.state = state;
    }

    public static MascotPetsSettings getInstance() {
        return ApplicationManager.getApplication().getService(MascotPetsSettings.class);
    }
}
