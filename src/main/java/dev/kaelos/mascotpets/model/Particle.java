package dev.kaelos.mascotpets.model;

import java.awt.Color;

public final class Particle {
    public final ParticleKind kind;
    public double x;
    public double y;
    public double vx;
    public double vy;
    public double life;
    public final double maxLife;
    public final Color color;
    public final String label;

    public Particle(
        ParticleKind kind,
        double x,
        double y,
        double vx,
        double vy,
        double life,
        Color color,
        String label
    ) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.color = color;
        this.label = label;
    }
}
