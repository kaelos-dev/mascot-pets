package dev.kaelos.mascotpets.model;

public final class SpeechBubble {
    public final MascotActor owner;
    public final String text;
    public double life;
    public final double maxLife;

    public SpeechBubble(MascotActor owner, String text, double duration) {
        this.owner = owner;
        this.text = text;
        this.life = duration;
        this.maxLife = duration;
    }
}
