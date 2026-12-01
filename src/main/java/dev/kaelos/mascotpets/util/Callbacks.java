package dev.kaelos.mascotpets.util;

import dev.kaelos.mascotpets.settings.MascotLanguage;
import dev.kaelos.mascotpets.settings.StackMode;

public interface Callbacks {
    void onPetBoth();

    void onGiveCoffee();

    void onStackModeChanged(StackMode mode);

    void onFreeRoamChanged(boolean enabled);

    void onSpeechBubblesChanged(boolean enabled);

    void onRandomChatterChanged(boolean enabled);

    void onShowPurpleCatChanged(boolean enabled);

    void onShowCoffeeCupChanged(boolean enabled);

    void onClawdGlassesChanged(boolean enabled);

    void onAuroraCapeChanged(boolean enabled);

    void onLanguageChanged(MascotLanguage language);

    void onPixelScaleChanged(int scale);

    void onResetPosition();

    void onHideRequested();
}
