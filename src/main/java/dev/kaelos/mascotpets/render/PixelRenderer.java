package dev.kaelos.mascotpets.render;

import dev.kaelos.mascotpets.model.MascotActor;
import dev.kaelos.mascotpets.model.MascotKind;
import dev.kaelos.mascotpets.model.MascotMood;
import dev.kaelos.mascotpets.model.Particle;

import java.awt.*;

public final class PixelRenderer {
    private static final Color CLAWD_BODY = new Color(0xC9, 0x6D, 0x4B);
    private static final Color CLAWD_HIGHLIGHT = new Color(0xDA, 0x7E, 0x5B);
    private static final Color CLAWD_SHADOW = new Color(0xA6, 0x52, 0x36);
    private static final Color EYE_DARK = new Color(0x18, 0x14, 0x16);
    private static final Color BLUSH_PINK = new Color(0xE8, 0x8A, 0x8A, 170);

    private static final Color CAT_BODY = new Color(0x92, 0x75, 0xD8);
    private static final Color CAT_HIGHLIGHT = new Color(0xAA, 0x8F, 0xED);
    private static final Color CAT_SHADOW = new Color(0x73, 0x58, 0xB8);

    private static final Color CUP_GLASS = new Color(0x7D, 0x7E, 0x8A);
    private static final Color CUP_LIQUID = new Color(0x7A, 0x52, 0x38);
    private static final Color CUP_FOAM = new Color(0xF0, 0xE6, 0xD6);

    private static final Color SHADES_FRAME = new Color(0x16, 0x16, 0x1C);
    private static final Color SHADES_GLARE = new Color(0xE8, 0xF1, 0xFF);

    private static final Color BUBBLE_BG = new Color(0x1E, 0x1F, 0x29, 238);
    private static final Color BUBBLE_BORDER = new Color(0x56, 0x5B, 0x75, 238);
    private static final Color BUBBLE_TEXT = new Color(0xF2, 0xF0, 0xFA);

    private static final Color[] AURORA_COLORS = {
            new Color(0xFF, 0x6B, 0x8B),
            new Color(0xFF, 0xB8, 0x6C),
            new Color(0x72, 0xF1, 0xB8),
            new Color(0x64, 0xD2, 0xFF),
            new Color(0xBD, 0x93, 0xF9)
    };

    private PixelRenderer() {}

    public static void drawMascot(Graphics2D g, MascotActor actor, int scale, boolean auroraCape, boolean coolGlasses) {
        int px = (int) Math.round(actor.x);
        int py = (int) Math.round(actor.y);

        int breath;
        if (actor.mood == MascotMood.SLEEPING) {
            breath = Math.sin(actor.animTime * 1.6) > 0.2 ? 1 : 0;
        } else if (actor.mood == MascotMood.CODING) {
            breath = Math.sin(actor.animTime * 14.0) > 0.0 ? -1 : 0;
        } else if (actor.mood == MascotMood.HAPPY) {
            breath = Math.sin(actor.animTime * 12.0) > 0.0 ? -1 : 0;
        } else {
            breath = Math.sin(actor.animTime * 3.0) > 0.65 ? 1 : 0;
        }

        int walkFrame = -1;
        if (actor.mood == MascotMood.WALKING) {
            walkFrame = ((int) (actor.animTime * 8.0)) % 2;
        } else if (actor.mood == MascotMood.DRAGGED) {
            walkFrame = ((int) (actor.animTime * 10.0)) % 2;
        }

        int yOffset = breath * Math.max(1, scale / 3);
        if (actor.kind == MascotKind.CLAWD) {
            drawClawd(g, px, py + yOffset, scale, actor, walkFrame, coolGlasses);
        } else {
            drawPurpleCat(g, px, py + yOffset, scale, actor, walkFrame, auroraCape);
        }
    }

    private static void drawClawd(Graphics2D g, int ox, int oy, int s, MascotActor actor, int walkFrame, boolean coolGlasses) {
        fillRect(g, ox, oy, s, 1, 0, 10, 7, CLAWD_BODY);
        fillRect(g, ox, oy, s, 1, 0, 10, 1, CLAWD_HIGHLIGHT);
        fillRect(g, ox, oy, s, 1, 6, 10, 1, CLAWD_SHADOW);

        int armLift = (actor.mood == MascotMood.HAPPY || actor.mood == MascotMood.CODING) ? -1 : 0;
        fillRect(g, ox, oy, s, 0, 4 + armLift, 1, 2, CLAWD_BODY);
        fillRect(g, ox, oy, s, 11, 4 + armLift, 1, 2, CLAWD_BODY);

        int[] legPositions = {2, 4, 7, 9};
        for (int i = 0; i < legPositions.length; i++) {
            int legOffset = 0;
            if (walkFrame == 0 && i % 2 == 0) {
                legOffset = -1;
            } else if (walkFrame == 1 && i % 2 == 1) {
                legOffset = -1;
            } else if (actor.mood == MascotMood.DRAGGED && i % 2 == walkFrame) {
                legOffset = 1;
            }
            int legH = legOffset < 0 ? 1 : 2;
            fillRect(g, ox, oy, s, legPositions[i], 7 + Math.max(0, legOffset), 1, legH, CLAWD_BODY);
        }

        if (coolGlasses && actor.mood != MascotMood.SLEEPING) {
            drawCoolGlasses(g, ox, oy, s);
        } else {
            drawEyes(g, ox, oy, s, 3, 8, 2, actor);
        }

        if (actor.mood == MascotMood.HAPPY) {
            fillRect(g, ox, oy, s, 2, 4, 1, 1, BLUSH_PINK);
            fillRect(g, ox, oy, s, 9, 4, 1, 1, BLUSH_PINK);
        }
    }

    private static void drawCoolGlasses(Graphics2D g, int ox, int oy, int s) {
        fillRect(g, ox, oy, s, 1, 2, 10, 1, SHADES_FRAME);
        fillRect(g, ox, oy, s, 2, 2, 3, 2, SHADES_FRAME);
        fillRect(g, ox, oy, s, 7, 2, 3, 2, SHADES_FRAME);
        fillRect(g, ox, oy, s, 2, 2, 1, 1, SHADES_GLARE);
        fillRect(g, ox, oy, s, 7, 2, 1, 1, SHADES_GLARE);
    }

    private static void drawPurpleCat(Graphics2D g, int ox, int oy, int s, MascotActor actor, int walkFrame, boolean auroraCape) {
        if (auroraCape) {
            int flutter = Math.sin(actor.animTime * 6.0) > 0 ? 1 : 0;
            int capeSide = actor.facingRight ? -2 : 11;
            for (int i = 0; i < AURORA_COLORS.length; i++) {
                int shift = actor.facingRight ? -flutter : flutter;
                fillRect(g, ox, oy, s, capeSide + shift, 2 + i, 3, 1, AURORA_COLORS[i]);
            }
        }

        fillRect(g, ox, oy, s, 1, 0, 2, 2, CAT_BODY);
        fillRect(g, ox, oy, s, 9, 0, 2, 2, CAT_BODY);
        fillRect(g, ox, oy, s, 1, 0, 1, 1, CAT_HIGHLIGHT);
        fillRect(g, ox, oy, s, 10, 0, 1, 1, CAT_HIGHLIGHT);

        fillRect(g, ox, oy, s, 1, 1, 10, 1, CAT_HIGHLIGHT);
        fillRect(g, ox, oy, s, 0, 2, 12, 5, CAT_BODY);
        fillRect(g, ox, oy, s, 0, 6, 12, 1, CAT_SHADOW);

        int tailWag = Math.sin(actor.animTime * 4.5) > 0 ? -1 : 0;
        if (actor.facingRight) {
            fillRect(g, ox, oy, s, -1, 4 + tailWag, 1, 2, CAT_SHADOW);
        } else {
            fillRect(g, ox, oy, s, 12, 4 + tailWag, 1, 2, CAT_SHADOW);
        }

        int[] legPositions = {2, 4, 7, 9};
        for (int i = 0; i < legPositions.length; i++) {
            int legOffset = 0;
            if (walkFrame == 0 && i % 2 == 0) {
                legOffset = -1;
            } else if (walkFrame == 1 && i % 2 == 1) {
                legOffset = -1;
            }
            int legH = legOffset < 0 ? 1 : 2;
            fillRect(g, ox, oy, s, legPositions[i], 7 + Math.max(0, legOffset), 1, legH, CAT_BODY);
        }

        drawEyes(g, ox, oy, s, 3, 8, 3, actor);

        if (actor.mood == MascotMood.HAPPY) {
            fillRect(g, ox, oy, s, 2, 5, 1, 1, BLUSH_PINK);
            fillRect(g, ox, oy, s, 9, 5, 1, 1, BLUSH_PINK);
        }
    }

    private static void drawEyes(Graphics2D g, int ox, int oy, int s, int leftX, int rightX, int baseY, MascotActor actor) {
        int ex = Math.max(-1, Math.min(1, actor.eyeOffsetX));
        int ey = Math.max(0, Math.min(1, actor.eyeOffsetY));

        if (actor.mood == MascotMood.SLEEPING || actor.blinkDuration > 0.0) {
            fillRect(g, ox, oy, s, leftX, baseY + 1, 2, 1, EYE_DARK);
            fillRect(g, ox, oy, s, rightX - 1, baseY + 1, 2, 1, EYE_DARK);
        } else if (actor.mood == MascotMood.HAPPY) {
            fillRect(g, ox, oy, s, leftX, baseY, 1, 1, EYE_DARK);
            fillRect(g, ox, oy, s, leftX - 1, baseY + 1, 1, 1, EYE_DARK);
            fillRect(g, ox, oy, s, leftX + 1, baseY + 1, 1, 1, EYE_DARK);

            fillRect(g, ox, oy, s, rightX, baseY, 1, 1, EYE_DARK);
            fillRect(g, ox, oy, s, rightX - 1, baseY + 1, 1, 1, EYE_DARK);
            fillRect(g, ox, oy, s, rightX + 1, baseY + 1, 1, 1, EYE_DARK);
        } else {
            fillRect(g, ox, oy, s, leftX + ex, baseY + ey, 1, 2, EYE_DARK);
            fillRect(g, ox, oy, s, rightX + ex, baseY + ey, 1, 2, EYE_DARK);
        }
    }

    public static void drawCoffeeCup(Graphics2D g, int ox, int oy, int s) {
        fillRect(g, ox, oy, s, 0, 0, 3, 1, CUP_FOAM);
        fillRect(g, ox, oy, s, 0, 1, 3, 2, CUP_LIQUID);
        fillRect(g, ox, oy, s, 3, 1, 1, 1, CUP_GLASS);
        fillRect(g, ox, oy, s, 1, 3, 1, 3, CUP_GLASS);
        fillRect(g, ox, oy, s, 0, 6, 3, 1, CUP_GLASS);
    }

    public static void drawParticle(Graphics2D g, Particle p, int scale) {
        float alpha = (float) Math.max(0.0, Math.min(1.0, p.life / p.maxLife));
        Composite oldComposite = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        int px = (int) Math.round(p.x);
        int py = (int) Math.round(p.y);
        int ps = Math.max(2, (int) Math.round(scale * 0.65));

        switch (p.kind) {
            case HEART -> {
                g.setColor(p.color);
                g.fillRect(px + ps, py, ps, ps);
                g.fillRect(px + 3 * ps, py, ps, ps);
                g.fillRect(px, py + ps, 5 * ps, ps);
                g.fillRect(px + ps, py + 2 * ps, 3 * ps, ps);
                g.fillRect(px + 2 * ps, py + 3 * ps, ps, ps);
            }
            case STEAM -> {
                g.setColor(p.color);
                g.fillRect(px, py, ps, ps);
                g.fillRect(px + ps / 2, py - ps, ps, ps);
            }
            case SPARKLE -> {
                g.setColor(p.color);
                g.fillRect(px + ps, py, ps, ps * 3);
                g.fillRect(px, py + ps, ps * 3, ps);
            }
            case ZZZ, CODE -> {
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
                g.setColor(p.color);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(10, (int) Math.round(scale * 2.4))));
                g.drawString(p.label, px, py);
            }
        }

        g.setComposite(oldComposite);
    }

    public static void drawSpeechBubble(Graphics2D g, int centerX, int bottomY, int maxPanelWidth, String text, float alpha) {
        Composite oldComposite = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setFont(new Font(Font.DIALOG, Font.BOLD, 11));
        FontMetrics fm = g.getFontMetrics();
        int padX = 8;
        int padY = 4;
        int boxW = fm.stringWidth(text) + padX * 2;
        int boxH = fm.getHeight() + padY * 2 - 2;

        int bx = Math.max(8, Math.min(maxPanelWidth - boxW - 8, centerX - boxW / 2));
        int by = Math.max(8, bottomY - boxH - 6);
        int tipX = Math.max(bx + 8, Math.min(bx + boxW - 8, centerX));

        g.setColor(BUBBLE_BG);
        g.fillRoundRect(bx, by, boxW, boxH, 8, 8);
        g.setColor(BUBBLE_BORDER);
        g.drawRoundRect(bx, by, boxW, boxH, 8, 8);

        int[] tx = {tipX - 4, tipX + 4, tipX};
        int[] ty = {by + boxH, by + boxH, by + boxH + 5};
        g.setColor(BUBBLE_BG);
        g.fillPolygon(tx, ty, 3);

        g.setColor(BUBBLE_TEXT);
        g.drawString(text, bx + padX, by + padY + fm.getAscent() - 1);

        g.setComposite(oldComposite);
    }

    private static void fillRect(Graphics2D g, int ox, int oy, int s, int gx, int gy, int gw, int gh, Color color) {
        g.setColor(color);
        g.fillRect(ox + gx * s, oy + gy * s, gw * s, gh * s);
    }
}
