package dev.kaelos.mascotpets.chatter;

import dev.kaelos.mascotpets.model.MascotActor;
import dev.kaelos.mascotpets.model.MascotKind;
import dev.kaelos.mascotpets.model.SpeechBubble;
import dev.kaelos.mascotpets.settings.MascotPetsSettings;

import java.util.concurrent.ThreadLocalRandom;

public final class MascotChatterEngine {
    private record PendingReply(MascotActor speaker, String text, double delay) {}

    private final MascotPetsSettings settings;
    private SpeechBubble activeBubble;
    private PendingReply pendingReply;

    private double nextRandomChatterTimer = 18.0;
    private double errorTrollCooldown = 0.0;

    public MascotChatterEngine(MascotPetsSettings settings) {
        this.settings = settings;
    }

    public SpeechBubble getActiveBubble() {
        return activeBubble;
    }

    public void clear() {
        activeBubble = null;
        pendingReply = null;
    }

    public void say(MascotActor speaker, String text, double duration) {
        if (!settings.getState().speechBubbles) {
            return;
        }
        activeBubble = new SpeechBubble(speaker, text, duration);
    }

    public void startExchange(MascotActor first, String firstText, MascotActor second, String secondText) {
        if (!settings.getState().speechBubbles) {
            return;
        }
        activeBubble = new SpeechBubble(first, firstText, 2.5);
        pendingReply = new PendingReply(second, secondText, 2.6);
    }

    public boolean tryTrollError(MascotActor speaker) {
        MascotPetsSettings.State state = settings.getState();
        if (!state.speechBubbles || !state.randomChatter || errorTrollCooldown > 0.0) {
            return false;
        }
        errorTrollCooldown = 18.0;
        pendingReply = null;
        say(speaker, DialogueCatalog.pickErrorTroll(state.language), 3.0);
        return true;
    }

    public void celebrateErrorsFixed(MascotActor speaker) {
        if (!settings.getState().speechBubbles) {
            return;
        }
        pendingReply = null;
        say(speaker, DialogueCatalog.pickErrorFixed(settings.getState().language), 2.5);
    }

    public void update(double dt, MascotActor clawd, MascotActor purpleCat, boolean sleeping, boolean dragging) {
        if (errorTrollCooldown > 0.0) {
            errorTrollCooldown = Math.max(0.0, errorTrollCooldown - dt);
        }

        if (activeBubble != null) {
            activeBubble.life -= dt;
            if (activeBubble.life <= 0.0) {
                activeBubble = null;
            }
        }

        MascotPetsSettings.State state = settings.getState();
        if (pendingReply != null) {
            double remaining = pendingReply.delay - dt;
            if (remaining <= 0.0) {
                if (!sleeping && state.speechBubbles) {
                    activeBubble = new SpeechBubble(pendingReply.speaker, pendingReply.text, 2.6);
                }
                pendingReply = null;
            } else {
                pendingReply = new PendingReply(pendingReply.speaker, pendingReply.text, remaining);
            }
        }

        if (sleeping || dragging || !state.speechBubbles || !state.randomChatter) {
            return;
        }

        nextRandomChatterTimer -= dt;
        if (nextRandomChatterTimer <= 0.0 && activeBubble == null && pendingReply == null) {
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            nextRandomChatterTimer = 28.0 + rnd.nextDouble() * 26.0;

            boolean duo = state.showPurpleCat;
            if (duo && rnd.nextDouble() < 0.55) {
                DialogueCatalog.DialogueExchange ex = DialogueCatalog.pickDialogue(state.language);
                MascotActor first = ex.firstSpeaker() == MascotKind.CLAWD ? clawd : purpleCat;
                MascotActor second = ex.secondSpeaker() == MascotKind.CLAWD ? clawd : purpleCat;
                startExchange(first, ex.firstLine(), second, ex.secondLine());
            } else {
                MascotActor speaker = (duo && rnd.nextBoolean()) ? purpleCat : clawd;
                say(speaker, DialogueCatalog.pickRandomQuip(state.language), 2.8);
            }
        }
    }
}
