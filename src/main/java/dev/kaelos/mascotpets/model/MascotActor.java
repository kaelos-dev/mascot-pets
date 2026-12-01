package dev.kaelos.mascotpets.model;

public final class MascotActor {
    public final MascotKind kind;
    public double x;
    public double y;
    public double vx;
    public double vy;

    public MascotMood mood = MascotMood.IDLE;
    public boolean facingRight = true;

    public Double targetX;
    public double walkCooldown = 2.0;
    public double moodTimer = 0.0;

    public double blinkTimer = 2.5 + Math.random() * 3.0;
    public double blinkDuration = 0.0;

    public double animTime = Math.random() * 10.0;

    public int eyeOffsetX = 0;
    public int eyeOffsetY = 0;

    public MascotActor(MascotKind kind) {
        this.kind = kind;
    }

    public int getGridWidth() {
        return 12;
    }

    public int getGridHeight() {
        return 9;
    }

    public void triggerMood(MascotMood newMood, double durationSeconds) {
        if (mood == MascotMood.DRAGGED) {
            return;
        }
        mood = newMood;
        moodTimer = durationSeconds;
    }

    public void hop(double strength) {
        if (mood != MascotMood.DRAGGED) {
            vy = strength;
        }
    }
}
