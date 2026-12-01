package dev.kaelos.mascotpets.ui;

import com.intellij.openapi.Disposable;
import dev.kaelos.mascotpets.chatter.DialogueCatalog;
import dev.kaelos.mascotpets.chatter.MascotChatterEngine;
import dev.kaelos.mascotpets.model.MascotActor;
import dev.kaelos.mascotpets.model.MascotKind;
import dev.kaelos.mascotpets.model.MascotMood;
import dev.kaelos.mascotpets.model.Particle;
import dev.kaelos.mascotpets.model.ParticleKind;
import dev.kaelos.mascotpets.model.SpeechBubble;
import dev.kaelos.mascotpets.render.PixelRenderer;
import dev.kaelos.mascotpets.settings.MascotLanguage;
import dev.kaelos.mascotpets.settings.MascotPetsSettings;
import dev.kaelos.mascotpets.settings.StackMode;
import dev.kaelos.mascotpets.util.Callbacks;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class MascotOverlayPanel extends JPanel implements Disposable {
    private static final int ACTIVE_FRAME_MS = 33;
    private static final int SLEEP_FRAME_MS = 100;
    private static final double GRAVITY = 780.0;

    private static final Color HEART_COLOR = new Color(0xFF, 0x6E, 0x8A);
    private static final Color ZZZ_COLOR = new Color(0xA9, 0x9C, 0xD6);
    private static final Color CODE_COLOR = new Color(0xDA, 0x7E, 0x5B);
    private static final Color STEAM_COLOR = new Color(0xD8, 0xDC, 0xE8);
    private static final Color[] SPARKLE_COLORS = {
            new Color(0xFF, 0xD1, 0x66),
            new Color(0xA9, 0x8E, 0xE8),
            new Color(0xE8, 0x8A, 0x68)
    };
    private static final String[] CODE_GLYPHS = {"{}", "</>", "()", "=>", "fn", "++"};

    private final MascotPetsSettings settings;
    private final Runnable onHideRequested;
    private final MascotChatterEngine chatter;

    private final MascotActor clawd = new MascotActor(MascotKind.CLAWD);
    private final MascotActor purpleCat = new MascotActor(MascotKind.PURPLE_CAT);
    private final List<Particle> particles = new ArrayList<>();

    private double catHomeX;
    private double catFloorY;
    private double clawdHomeX;
    private double clawdFloorY;
    private boolean initializedPositions = false;

    private MascotActor pressedActor;
    private boolean pressedCoffee = false;
    private MascotActor draggedActor;
    private Point pressPoint;
    private double dragOffsetX;
    private double dragOffsetY;
    private Point hoverPoint;

    private long lastActivityNanos = System.nanoTime();
    private long lastFrameNanos = System.nanoTime();
    private double zzzCooldown = 0.0;
    private double steamCooldown = 0.0;
    private double codeSparkCooldown = 0.0;
    private double greetingCooldown = 6.0;

    private Rectangle lastDirtyBounds;
    private final Timer timer;

    public MascotOverlayPanel(MascotPetsSettings settings, Runnable onHideRequested) {
        this.settings = settings;
        this.onHideRequested = onHideRequested;
        this.chatter = new MascotChatterEngine(settings);

        setOpaque(false);
        setBackground(new Color(0, 0, 0, 0));
        setLayout(null);

        setupMouseInteractions();

        timer = new Timer(ACTIVE_FRAME_MS, e -> {
            stepSimulation();
            repaintDirtyRegion();
        });
        timer.start();
    }

    private MascotPetsSettings.State state() {
        return settings.getState();
    }

    private MascotLanguage lang() {
        return state().language != null ? state().language : MascotLanguage.RU;
    }

    private int scale() {
        return Math.max(3, Math.min(6, state().pixelScale));
    }

    private int actorPixelW(MascotActor actor) {
        return actor.getGridWidth() * scale();
    }

    private int actorPixelH(MascotActor actor) {
        return actor.getGridHeight() * scale();
    }

    private StackMode effectiveStackMode() {
        if (!state().showPurpleCat) {
            return StackMode.NONE;
        }
        return state().stackMode != null ? state().stackMode : StackMode.CLAWD_ON_CAT;
    }

    private MascotActor topMascot() {
        return switch (effectiveStackMode()) {
            case CLAWD_ON_CAT -> clawd;
            case CAT_ON_CLAWD -> purpleCat;
            case NONE -> null;
        };
    }

    private MascotActor bottomMascot() {
        return switch (effectiveStackMode()) {
            case CLAWD_ON_CAT -> purpleCat;
            case CAT_ON_CLAWD -> clawd;
            case NONE -> state().showPurpleCat ? purpleCat : clawd;
        };
    }

    private double riderYOn(MascotActor base, MascotActor rider) {
        return base.y - (rider.getGridHeight() - 1) * scale();
    }

    public void syncToParentBounds() {
        Component p = getParent();
        if (p == null || p.getWidth() <= 0 || p.getHeight() <= 0) {
            return;
        }
        setBounds(0, 0, p.getWidth(), p.getHeight());
        applySavedPositions();
        initializedPositions = true;
        repaint();
    }

    private void applySavedPositions() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        int catW = actorPixelW(purpleCat);
        int catH = actorPixelH(purpleCat);
        int clawdW = actorPixelW(clawd);
        int clawdH = actorPixelH(clawd);

        catHomeX = clamp(getWidth() - catW - state().catOffsetRight, 16.0, Math.max(16.0, getWidth() - catW - 24));
        catFloorY = clamp(getHeight() - catH - state().catOffsetBottom, 40.0, Math.max(40.0, getHeight() - catH - 16));

        clawdHomeX = clamp(getWidth() - clawdW - state().clawdOffsetRight, 16.0, Math.max(16.0, getWidth() - clawdW - 24));
        clawdFloorY = clamp(getHeight() - clawdH - state().clawdOffsetBottom, 40.0, Math.max(40.0, getHeight() - clawdH - 16));

        switch (effectiveStackMode()) {
            case CLAWD_ON_CAT -> {
                purpleCat.x = catHomeX;
                purpleCat.y = catFloorY;
                clawd.x = purpleCat.x;
                clawd.y = riderYOn(purpleCat, clawd);
                clawdHomeX = clawd.x;
                clawdFloorY = catFloorY;
            }
            case CAT_ON_CLAWD -> {
                clawd.x = clawdHomeX;
                clawd.y = clawdFloorY;
                purpleCat.x = clawd.x;
                purpleCat.y = riderYOn(clawd, purpleCat);
                catHomeX = purpleCat.x;
                catFloorY = clawdFloorY;
            }
            case NONE -> {
                purpleCat.x = catHomeX;
                purpleCat.y = catFloorY;
                clawd.x = clawdHomeX;
                clawd.y = clawdFloorY;
            }
        }

        clawd.targetX = null;
        purpleCat.targetX = null;
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        clawd.walkCooldown = 3.0 + rnd.nextDouble() * 3.0;
        purpleCat.walkCooldown = 4.0 + rnd.nextDouble() * 4.0;
    }

    private void savePositions() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        state().catOffsetRight = Math.max(12, getWidth() - actorPixelW(purpleCat) - (int) Math.round(catHomeX));
        state().catOffsetBottom = Math.max(12, getHeight() - actorPixelH(purpleCat) - (int) Math.round(catFloorY));
        state().clawdOffsetRight = Math.max(12, getWidth() - actorPixelW(clawd) - (int) Math.round(clawdHomeX));
        state().clawdOffsetBottom = Math.max(12, getHeight() - actorPixelH(clawd) - (int) Math.round(clawdFloorY));
    }

    public void resetPosition() {
        state().stackMode = StackMode.CLAWD_ON_CAT;
        state().catOffsetRight = 64;
        state().catOffsetBottom = 36;
        state().clawdOffsetRight = 128;
        state().clawdOffsetBottom = 36;
        applySavedPositions();
        clawd.hop(-190.0);
        spawnSparkles(clawd, 4);
        chatter.say(clawd, DialogueCatalog.homeMessage(lang()), 2.4);
        repaint();
    }

    private double[] coffeeCupOrigin() {
        int s = scale();
        MascotActor anchor = bottomMascot();
        double cx = Math.min(getWidth() - 4 * s - 8.0, anchor.x + actorPixelW(anchor) + s * 0.4);
        double cy = anchor.y + actorPixelH(anchor) - 7.0 * s;
        return new double[]{cx, cy};
    }

    private Rectangle coffeeHitRect() {
        int s = scale();
        double[] origin = coffeeCupOrigin();
        return new Rectangle((int) Math.round(origin[0]) - 5, (int) Math.round(origin[1]) - 5, 4 * s + 10, 7 * s + 10);
    }

    private Rectangle actorHitRect(MascotActor actor) {
        int pad = 6;
        return new Rectangle(
                (int) Math.round(actor.x) - pad,
                (int) Math.round(actor.y) - pad,
                actorPixelW(actor) + pad * 2,
                actorPixelH(actor) + pad * 2
        );
    }

    private MascotActor hitTest(Point p) {
        if (effectiveStackMode() == StackMode.CAT_ON_CLAWD) {
            if (actorHitRect(purpleCat).contains(p)) return purpleCat;
            if (actorHitRect(clawd).contains(p)) return clawd;
            return null;
        }
        if (actorHitRect(clawd).contains(p)) return clawd;
        if (state().showPurpleCat && actorHitRect(purpleCat).contains(p)) return purpleCat;
        return null;
    }

    @Override
    public boolean contains(int x, int y) {
        if (!isVisible()) return false;
        if (draggedActor != null) return true;
        Point p = new Point(x, y);
        if (hitTest(p) != null) return true;
        return state().showCoffeeCup && coffeeHitRect().contains(p);
    }

    public void onEditorTyping() {
        boolean wasSleeping = clawd.mood == MascotMood.SLEEPING;
        wakeUp();
        if (wasSleeping) {
            chatter.say(clawd, DialogueCatalog.pickWakeUp(lang()), 2.2);
        }
        clawd.triggerMood(MascotMood.CODING, 2.0);
        if (state().showPurpleCat) {
            purpleCat.triggerMood(MascotMood.CODING, 1.8);
        }
        if (codeSparkCooldown <= 0.0) {
            spawnCodeSpark(clawd);
            codeSparkCooldown = 0.55;
        }
    }

    public void onProjectSaved() {
        wakeUp();
        clawd.triggerMood(MascotMood.HAPPY, 2.0);
        if (effectiveStackMode() != StackMode.CAT_ON_CLAWD) {
            clawd.hop(-170.0);
        }
        if (state().showPurpleCat) {
            purpleCat.triggerMood(MascotMood.HAPPY, 2.0);
            if (effectiveStackMode() != StackMode.CLAWD_ON_CAT) {
                purpleCat.hop(-150.0);
            }
        }
        MascotActor speaker = topMascot() != null ? topMascot() : clawd;
        spawnSparkles(speaker, 3);
        chatter.say(speaker, DialogueCatalog.pickSave(lang()), 2.3);
    }

    public void onEditorErrorDetected(int errorCount) {
        wakeUp();
        MascotActor speaker = (state().showPurpleCat && ThreadLocalRandom.current().nextBoolean())
                ? purpleCat
                : clawd;
        if (chatter.tryTrollError(speaker) && (speaker == topMascot() || topMascot() == null)) {
            speaker.hop(-135.0);
        }
    }

    public void onEditorErrorsCleared() {
        wakeUp();
        MascotActor speaker = topMascot() != null ? topMascot() : clawd;
        clawd.triggerMood(MascotMood.HAPPY, 2.2);
        if (state().showPurpleCat) {
            purpleCat.triggerMood(MascotMood.HAPPY, 2.2);
        }
        speaker.hop(-190.0);
        spawnSparkles(speaker, 4);
        chatter.celebrateErrorsFixed(speaker);
    }

    private void petActor(MascotActor actor) {
        wakeUp();
        actor.triggerMood(MascotMood.HAPPY, 2.8);
        MascotActor top = topMascot();
        if (top != null && actor != top) {
            top.triggerMood(MascotMood.HAPPY, 2.5);
            top.hop(-190.0);
        } else {
            actor.hop(-210.0);
        }
        spawnHearts(actor, 3);
        chatter.say(actor, DialogueCatalog.pickPet(actor.kind, lang()), 2.0);
    }

    private void petBoth() {
        wakeUp();
        clawd.triggerMood(MascotMood.HAPPY, 2.8);
        if (effectiveStackMode() != StackMode.CAT_ON_CLAWD) {
            clawd.hop(-210.0);
        }
        spawnHearts(clawd, 3);
        if (state().showPurpleCat) {
            purpleCat.triggerMood(MascotMood.HAPPY, 2.8);
            if (effectiveStackMode() != StackMode.CLAWD_ON_CAT) {
                purpleCat.hop(-190.0);
            }
            spawnHearts(purpleCat, 2);
        }
        chatter.say(topMascot() != null ? topMascot() : clawd, DialogueCatalog.pickPetBoth(lang()), 2.2);
    }

    private void giveCoffee() {
        wakeUp();
        state().showCoffeeCup = true;
        clawd.triggerMood(MascotMood.COFFEE, 6.0);
        if (state().showPurpleCat) {
            purpleCat.triggerMood(MascotMood.COFFEE, 6.0);
        }
        spawnSteam(4);
        chatter.say(bottomMascot(), DialogueCatalog.pickCoffee(lang()), 2.3);
    }

    private void wakeUp() {
        lastActivityNanos = System.nanoTime();
        if (timer.getDelay() != ACTIVE_FRAME_MS) {
            timer.setDelay(ACTIVE_FRAME_MS);
        }
        if (clawd.mood == MascotMood.SLEEPING) clawd.mood = MascotMood.IDLE;
        if (purpleCat.mood == MascotMood.SLEEPING) purpleCat.mood = MascotMood.IDLE;
    }

    private void setupMouseInteractions() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                wakeUp();
                if (e.isPopupTrigger() || SwingUtilities.isRightMouseButton(e)) {
                    showContextMenu(e);
                    return;
                }
                if (SwingUtilities.isLeftMouseButton(e)) {
                    MascotActor hit = hitTest(e.getPoint());
                    if (hit != null) {
                        pressedActor = hit;
                        pressedCoffee = false;
                        pressPoint = e.getPoint();
                        dragOffsetX = e.getX() - hit.x;
                        dragOffsetY = e.getY() - hit.y;
                    } else if (state().showCoffeeCup && coffeeHitRect().contains(e.getPoint())) {
                        pressedCoffee = true;
                        pressedActor = null;
                        pressPoint = e.getPoint();
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showContextMenu(e);
                    return;
                }
                MascotActor dragged = draggedActor;
                MascotActor pressed = pressedActor;
                boolean wasCoffee = pressedCoffee;
                draggedActor = null;
                pressedActor = null;
                pressedCoffee = false;
                pressPoint = null;

                boolean over = hitTest(e.getPoint()) != null
                        || (state().showCoffeeCup && coffeeHitRect().contains(e.getPoint()));
                setCursor(over ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());

                if (dragged != null) {
                    handleDrop(dragged);
                } else if (wasCoffee && SwingUtilities.isLeftMouseButton(e)) {
                    giveCoffee();
                } else if (pressed != null && SwingUtilities.isLeftMouseButton(e)) {
                    if (e.getClickCount() >= 2) {
                        toggleAccessory(pressed);
                    } else {
                        petActor(pressed);
                    }
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverPoint = null;
                if (draggedActor == null) {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoverPoint = e.getPoint();
                if (clawd.mood == MascotMood.SLEEPING) wakeUp();
                boolean over = hitTest(e.getPoint()) != null
                        || (state().showCoffeeCup && coffeeHitRect().contains(e.getPoint()));
                setCursor(over ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                hoverPoint = e.getPoint();
                MascotActor actor = draggedActor;
                if (actor == null) {
                    if (pressedActor == null || pressPoint == null) return;
                    if (Math.hypot(e.getX() - pressPoint.x, e.getY() - pressPoint.y) < 5.0) return;

                    actor = pressedActor;
                    draggedActor = actor;
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));

                    StackMode mode = effectiveStackMode();
                    if ((mode == StackMode.CLAWD_ON_CAT && actor == clawd)
                            || (mode == StackMode.CAT_ON_CLAWD && actor == purpleCat)) {
                        state().stackMode = StackMode.NONE;
                    }

                    actor.mood = MascotMood.DRAGGED;
                    actor.targetX = null;
                    actor.vx = 0.0;
                    actor.vy = 0.0;

                    MascotActor rider = topMascot();
                    if (rider != null && rider != actor) {
                        rider.mood = MascotMood.DRAGGED;
                        rider.targetX = null;
                    }
                }

                int aw = actorPixelW(actor);
                int ah = actorPixelH(actor);
                MascotActor rider = topMascot();
                boolean carryingRider = rider != null && rider != actor;

                double minY = carryingRider ? (rider.getGridHeight() * scale() + 12.0) : 12.0;
                double maxX = Math.max(12.0, getWidth() - aw - 12.0);
                double maxY = Math.max(minY, getHeight() - ah - 12.0);

                actor.x = clamp(e.getX() - dragOffsetX, 12.0, maxX);
                actor.y = clamp(e.getY() - dragOffsetY, minY, maxY);

                if (carryingRider) {
                    rider.x = actor.x;
                    rider.y = riderYOn(actor, rider);
                }
            }
        });
    }

    private void toggleAccessory(MascotActor actor) {
        if (actor.kind == MascotKind.PURPLE_CAT) {
            state().auroraCape = !state().auroraCape;
            spawnSparkles(purpleCat, 5);
            if (effectiveStackMode() != StackMode.CLAWD_ON_CAT) {
                purpleCat.hop(-170.0);
            } else {
                clawd.hop(-170.0);
            }
            chatter.say(purpleCat, DialogueCatalog.capeMessage(state().auroraCape, lang()), 2.2);
        } else {
            state().clawdGlasses = !state().clawdGlasses;
            spawnSparkles(clawd, 5);
            if (effectiveStackMode() != StackMode.CAT_ON_CLAWD) {
                clawd.hop(-170.0);
            } else {
                purpleCat.hop(-170.0);
            }
            chatter.say(clawd, DialogueCatalog.shadesMessage(state().clawdGlasses, lang()), 2.2);
        }
    }

    private void handleDrop(MascotActor actor) {
        if (state().showPurpleCat && effectiveStackMode() == StackMode.NONE) {
            MascotActor other = (actor == clawd) ? purpleCat : clawd;
            double otherFloor = (other == purpleCat) ? catFloorY : clawdFloorY;

            double dx = Math.abs(actor.x - other.x);
            double dy = Math.abs((actor.y + actorPixelH(actor)) - other.y);
            if (dx < 46.0 && dy < 52.0) {
                state().stackMode = (actor == clawd) ? StackMode.CLAWD_ON_CAT : StackMode.CAT_ON_CLAWD;
                actor.x = other.x;
                actor.y = riderYOn(other, actor);
                actor.mood = MascotMood.HAPPY;
                actor.moodTimer = 2.0;
                actor.vy = -120.0;
                other.triggerMood(MascotMood.HAPPY, 1.8);
                spawnSparkles(actor, 5);
                chatter.say(actor, DialogueCatalog.stackMessage(actor.kind, lang()), 2.2);
                savePositions();
                return;
            }

            if (Math.abs(actor.y - otherFloor) < 22.0) {
                actor.y = otherFloor;
            }
        }

        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        if (actor == purpleCat) {
            catHomeX = purpleCat.x;
            catFloorY = purpleCat.y;
            purpleCat.mood = MascotMood.IDLE;
            purpleCat.vy = -110.0;
            purpleCat.walkCooldown = 3.0 + rnd.nextDouble() * 3.5;

            if (effectiveStackMode() == StackMode.CLAWD_ON_CAT) {
                clawd.x = purpleCat.x;
                clawd.y = riderYOn(purpleCat, clawd);
                clawd.mood = MascotMood.IDLE;
                clawdHomeX = clawd.x;
                clawdFloorY = catFloorY;
            }
        } else {
            clawdHomeX = clawd.x;
            clawdFloorY = clawd.y;
            clawd.mood = MascotMood.IDLE;
            clawd.vy = -120.0;
            clawd.walkCooldown = 2.5 + rnd.nextDouble() * 3.0;

            if (effectiveStackMode() == StackMode.CAT_ON_CLAWD) {
                purpleCat.x = clawd.x;
                purpleCat.y = riderYOn(clawd, purpleCat);
                purpleCat.mood = MascotMood.IDLE;
                catHomeX = purpleCat.x;
                catFloorY = clawdFloorY;
            }
        }
        savePositions();
    }

    private void showContextMenu(MouseEvent e) {
        MascotContextMenu.show(this, e.getX(), e.getY(), settings, new Callbacks() {
            @Override
            public void onPetBoth() {
                petBoth();
            }

            @Override
            public void onGiveCoffee() {
                giveCoffee();
            }

            @Override
            public void onStackModeChanged(StackMode mode) {
                state().stackMode = mode;
                if (mode == StackMode.NONE && state().showPurpleCat) {
                    int s = scale();
                    clawd.x = clamp(purpleCat.x - 14 * s, 16.0, Math.max(16.0, getWidth() - actorPixelW(clawd) - 16.0));
                    clawd.y = catFloorY;
                    clawdHomeX = clawd.x;
                    clawdFloorY = catFloorY;
                    clawd.hop(-160.0);
                } else {
                    applySavedPositions();
                    MascotActor top = topMascot() != null ? topMascot() : clawd;
                    top.hop(-150.0);
                    spawnSparkles(top, 4);
                }
                savePositions();
            }

            @Override
            public void onFreeRoamChanged(boolean enabled) {
                state().freeRoam = enabled;
                if (!enabled) {
                    clawd.targetX = null;
                    purpleCat.targetX = null;
                    if (clawd.mood == MascotMood.WALKING) clawd.mood = MascotMood.IDLE;
                    if (purpleCat.mood == MascotMood.WALKING) purpleCat.mood = MascotMood.IDLE;
                }
            }

            @Override
            public void onSpeechBubblesChanged(boolean enabled) {
                state().speechBubbles = enabled;
                if (!enabled) chatter.clear();
            }

            @Override
            public void onRandomChatterChanged(boolean enabled) {
                state().randomChatter = enabled;
            }

            @Override
            public void onShowPurpleCatChanged(boolean enabled) {
                state().showPurpleCat = enabled;
                if (enabled) {
                    applySavedPositions();
                    spawnSparkles(purpleCat, 4);
                } else {
                    clawdFloorY = catFloorY;
                    clawd.y = clawdFloorY;
                }
                repaint();
            }

            @Override
            public void onShowCoffeeCupChanged(boolean enabled) {
                state().showCoffeeCup = enabled;
                repaint();
            }

            @Override
            public void onClawdGlassesChanged(boolean enabled) {
                state().clawdGlasses = enabled;
                spawnSparkles(clawd, 4);
                chatter.say(clawd, DialogueCatalog.shadesMessage(enabled, lang()), 2.0);
            }

            @Override
            public void onAuroraCapeChanged(boolean enabled) {
                state().auroraCape = enabled;
                spawnSparkles(purpleCat, 5);
                chatter.say(purpleCat, DialogueCatalog.capeMessage(enabled, lang()), 2.0);
            }

            @Override
            public void onLanguageChanged(MascotLanguage language) {
                state().language = language;
                chatter.say(topMascot() != null ? topMascot() : clawd,
                        language == MascotLanguage.RU ? "привет! ♥" : "hello! ♥", 2.0);
            }

            @Override
            public void onPixelScaleChanged(int scale) {
                state().pixelScale = scale;
                applySavedPositions();
                repaint();
            }

            @Override
            public void onResetPosition() {
                resetPosition();
            }

            @Override
            public void onHideRequested() {
                onHideRequested.run();
            }
        });
    }

    private void stepSimulation() {
        if (!initializedPositions && getWidth() > 0 && getHeight() > 0) {
            applySavedPositions();
            initializedPositions = true;
        }
        long now = System.nanoTime();
        double dt = clamp((now - lastFrameNanos) / 1_000_000_000.0, 0.005, 0.12);
        lastFrameNanos = now;

        double idleSeconds = (now - lastActivityNanos) / 1_000_000_000.0;
        double sleepTimeout = Math.max(10, state().sleepTimeoutSeconds);
        boolean shouldSleep = idleSeconds >= sleepTimeout && draggedActor == null;

        if (shouldSleep) {
            if (clawd.mood != MascotMood.SLEEPING) {
                clawd.mood = MascotMood.SLEEPING;
                clawd.targetX = null;
                purpleCat.mood = MascotMood.SLEEPING;
                purpleCat.targetX = null;
            }
            if (timer.getDelay() != SLEEP_FRAME_MS) timer.setDelay(SLEEP_FRAME_MS);
        } else if (timer.getDelay() != ACTIVE_FRAME_MS) {
            timer.setDelay(ACTIVE_FRAME_MS);
        }

        codeSparkCooldown = Math.max(0.0, codeSparkCooldown - dt);
        zzzCooldown = Math.max(0.0, zzzCooldown - dt);
        steamCooldown = Math.max(0.0, steamCooldown - dt);
        greetingCooldown = Math.max(0.0, greetingCooldown - dt);

        switch (effectiveStackMode()) {
            case CLAWD_ON_CAT -> {
                updateActor(purpleCat, dt, catHomeX, catFloorY, 65.0, state().freeRoam && draggedActor != purpleCat);
                updateRider(clawd, purpleCat, dt);
            }
            case CAT_ON_CLAWD -> {
                updateActor(clawd, dt, clawdHomeX, clawdFloorY, 65.0, state().freeRoam && draggedActor != clawd);
                updateRider(purpleCat, clawd, dt);
            }
            case NONE -> {
                if (state().showPurpleCat) {
                    updateActor(purpleCat, dt, catHomeX, catFloorY, 115.0, state().freeRoam && draggedActor != purpleCat);
                }
                updateActor(clawd, dt, clawdHomeX, clawdFloorY, 115.0, state().freeRoam && draggedActor != clawd);
                checkFriendlyGreeting();
            }
        }

        chatter.update(dt, clawd, purpleCat, clawd.mood == MascotMood.SLEEPING, draggedActor != null);

        if (clawd.mood == MascotMood.SLEEPING && zzzCooldown <= 0.0) {
            spawnZzz(topMascot() != null ? topMascot() : clawd);
            zzzCooldown = 1.7;
        }

        if (state().showCoffeeCup && steamCooldown <= 0.0) {
            if (clawd.mood == MascotMood.COFFEE || ThreadLocalRandom.current().nextDouble() < 0.28) {
                spawnSteam(1);
            }
            steamCooldown = (clawd.mood == MascotMood.COFFEE) ? 0.45 : 1.5;
        }

        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.life -= dt;
            if (p.life <= 0.0) {
                it.remove();
            }
        }
    }

    private void checkFriendlyGreeting() {
        if (!state().showPurpleCat || greetingCooldown > 0.0 || draggedActor != null) return;
        if (clawd.mood == MascotMood.SLEEPING || purpleCat.mood == MascotMood.SLEEPING) return;
        double dist = Math.hypot(clawd.x - purpleCat.x, clawd.y - purpleCat.y);
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        if (dist >= 36.0 && dist <= 84.0 && rnd.nextDouble() < 0.025) {
            greetingCooldown = 14.0;
            clawd.triggerMood(MascotMood.HAPPY, 1.4);
            purpleCat.triggerMood(MascotMood.HAPPY, 1.4);
            spawnHearts(rnd.nextBoolean() ? clawd : purpleCat, 1);
        }
    }

    private void updateRider(MascotActor rider, MascotActor base, double dt) {
        rider.animTime += dt;
        updateBlinkingAndEyes(rider, dt);

        if (rider.moodTimer > 0.0) {
            rider.moodTimer -= dt;
            if (rider.moodTimer <= 0.0 && rider.mood != MascotMood.SLEEPING && draggedActor == null) {
                rider.mood = MascotMood.IDLE;
            }
        }

        if (draggedActor == base) {
            rider.x = base.x;
            rider.y = riderYOn(base, rider);
            return;
        }

        double targetY = riderYOn(base, rider);
        if (rider.y < targetY || rider.vy < 0.0) {
            rider.vy += GRAVITY * dt;
            rider.y += rider.vy * dt;
            if (rider.y >= targetY) {
                rider.y = targetY;
                rider.vy = 0.0;
            }
        } else {
            rider.y = targetY;
        }
        rider.x = base.x;
        rider.facingRight = base.facingRight;
    }

    private void updateActor(MascotActor actor, double dt, double homeX, double floorY, double roamRadius, boolean canWalk) {
        actor.animTime += dt;
        updateBlinkingAndEyes(actor, dt);

        if (actor.mood == MascotMood.DRAGGED) return;

        if (actor.moodTimer > 0.0) {
            actor.moodTimer -= dt;
            if (actor.moodTimer <= 0.0 && actor.mood != MascotMood.SLEEPING) {
                actor.mood = MascotMood.IDLE;
            }
        }

        if (actor.y < floorY || actor.vy != 0.0) {
            actor.vy += GRAVITY * dt;
            actor.y += actor.vy * dt;
            if (actor.y >= floorY) {
                actor.y = floorY;
                actor.vy = Math.abs(actor.vy) > 100.0 ? -actor.vy * 0.2 : 0.0;
            }
        } else {
            actor.y = floorY;
        }

        int aw = actorPixelW(actor);
        double minBoundX = Math.max(14.0, homeX - roamRadius);
        double maxBoundX = Math.min(Math.max(14.0, getWidth() - aw - 26.0), homeX + roamRadius);

        if (canWalk && (actor.mood == MascotMood.IDLE || actor.mood == MascotMood.WALKING)) {
            if (actor.targetX != null) {
                double diff = actor.targetX - actor.x;
                if (Math.abs(diff) < 3.0) {
                    actor.targetX = null;
                    actor.mood = MascotMood.IDLE;
                    actor.walkCooldown = 3.5 + ThreadLocalRandom.current().nextDouble() * 6.5;
                } else {
                    actor.mood = MascotMood.WALKING;
                    double speed = (actor.kind == MascotKind.CLAWD) ? 38.0 : 30.0;
                    double dir = diff > 0 ? 1.0 : -1.0;
                    actor.facingRight = dir > 0;
                    actor.x += dir * speed * dt;
                }
            } else {
                actor.walkCooldown -= dt;
                if (actor.walkCooldown <= 0.0 && maxBoundX > minBoundX + 14.0) {
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    if (rnd.nextDouble() < 0.25 && topMascot() == null) {
                        actor.hop(-130.0);
                    }
                    actor.targetX = minBoundX + rnd.nextDouble() * (maxBoundX - minBoundX);
                }
            }
        }

        actor.x = clamp(actor.x, 12.0, Math.max(12.0, getWidth() - aw - 12.0));
    }

    private void updateBlinkingAndEyes(MascotActor actor, double dt) {
        if (actor.blinkDuration > 0.0) {
            actor.blinkDuration -= dt;
        } else {
            actor.blinkTimer -= dt;
            if (actor.blinkTimer <= 0.0) {
                actor.blinkDuration = 0.14;
                actor.blinkTimer = 2.5 + ThreadLocalRandom.current().nextDouble() * 3.8;
            }
        }

        if (hoverPoint != null && actor.mood != MascotMood.SLEEPING) {
            double cx = actor.x + actorPixelW(actor) / 2.0;
            double cy = actor.y + actorPixelH(actor) / 2.0;
            actor.eyeOffsetX = (hoverPoint.x - cx > 20) ? 1 : (hoverPoint.x - cx < -20 ? -1 : 0);
            actor.eyeOffsetY = (hoverPoint.y - cy > 22) ? 1 : 0;
        } else {
            actor.eyeOffsetX = 0;
            actor.eyeOffsetY = 0;
        }
    }

    private Rectangle computeCurrentDirtyBounds() {
        int s = scale();
        Rectangle rect = new Rectangle(
                (int) Math.round(clawd.x) - 24,
                (int) Math.round(clawd.y) - 48,
                actorPixelW(clawd) + 48,
                actorPixelH(clawd) + 66
        );
        if (state().showPurpleCat) {
            rect.add(new Rectangle(
                    (int) Math.round(purpleCat.x) - 28,
                    (int) Math.round(purpleCat.y) - 48,
                    actorPixelW(purpleCat) + 64,
                    actorPixelH(purpleCat) + 66
            ));
        }
        if (state().showCoffeeCup) {
            double[] c = coffeeCupOrigin();
            rect.add(new Rectangle((int) Math.round(c[0]) - 12, (int) Math.round(c[1]) - 16, 4 * s + 24, 7 * s + 28));
        }
        SpeechBubble bubble = chatter.getActiveBubble();
        if (bubble != null) {
            int cx = (int) Math.round(bubble.owner.x + actorPixelW(bubble.owner) / 2.0);
            int by = (int) Math.round(bubble.owner.y);
            rect.add(new Rectangle(cx - 140, by - 56, 280, 64));
        }
        for (Particle p : particles) {
            rect.add(new Rectangle((int) Math.round(p.x) - 24, (int) Math.round(p.y) - 24, 48, 48));
        }
        return rect;
    }

    private void repaintDirtyRegion() {
        Rectangle current = computeCurrentDirtyBounds();
        Rectangle union = (lastDirtyBounds != null) ? lastDirtyBounds.union(current) : current;
        lastDirtyBounds = current;
        repaint(union.x, union.y, union.width, union.height);
    }

    private void spawnHearts(MascotActor actor, int count) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(
                    ParticleKind.HEART,
                    actor.x + rnd.nextDouble(0.15, 0.85) * actorPixelW(actor),
                    actor.y - rnd.nextDouble(2.0, 10.0),
                    rnd.nextDouble(-12.0, 12.0),
                    rnd.nextDouble(-36.0, -20.0),
                    1.1,
                    HEART_COLOR,
                    ""
            ));
        }
    }

    private void spawnSparkles(MascotActor actor, int count) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(
                    ParticleKind.SPARKLE,
                    actor.x + rnd.nextDouble(-0.1, 1.1) * actorPixelW(actor),
                    actor.y + rnd.nextDouble(-0.2, 0.5) * actorPixelH(actor),
                    rnd.nextDouble(-18.0, 18.0),
                    rnd.nextDouble(-30.0, -12.0),
                    0.85,
                    SPARKLE_COLORS[rnd.nextInt(SPARKLE_COLORS.length)],
                    ""
            ));
        }
    }

    private void spawnZzz(MascotActor actor) {
        particles.add(new Particle(
                ParticleKind.ZZZ,
                actor.x + actorPixelW(actor) * 0.78,
                actor.y - 2.0,
                8.0,
                -20.0,
                1.9,
                ZZZ_COLOR,
                ThreadLocalRandom.current().nextBoolean() ? "z" : "Z"
        ));
    }

    private void spawnCodeSpark(MascotActor actor) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        particles.add(new Particle(
                ParticleKind.CODE,
                actor.x + rnd.nextDouble(0.1, 0.9) * actorPixelW(actor),
                actor.y - 4.0,
                rnd.nextDouble(-14.0, 14.0),
                -26.0,
                0.95,
                CODE_COLOR,
                CODE_GLYPHS[rnd.nextInt(CODE_GLYPHS.length)]
        ));
    }

    private void spawnSteam(int count) {
        double[] c = coffeeCupOrigin();
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(
                    ParticleKind.STEAM,
                    c[0] + rnd.nextDouble(0.0, 6.0),
                    c[1] - 4.0,
                    rnd.nextDouble(-5.0, 5.0),
                    rnd.nextDouble(-22.0, -14.0),
                    1.15,
                    STEAM_COLOR,
                    ""
            ));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            int s = scale();
            StackMode mode = effectiveStackMode();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (state().showPurpleCat && mode != StackMode.CAT_ON_CLAWD) {
                double shadowY = (draggedActor == purpleCat)
                        ? purpleCat.y + actorPixelH(purpleCat) + 4
                        : catFloorY + actorPixelH(purpleCat) - 2;
                g2.setColor(new Color(0, 0, 0, draggedActor == purpleCat ? 24 : 55));
                g2.fillOval((int) Math.round(purpleCat.x + s), (int) Math.round(shadowY),
                        (purpleCat.getGridWidth() - 2) * s, Math.max(4, s + 1));
            }
            if (mode != StackMode.CLAWD_ON_CAT) {
                double shadowY = (draggedActor == clawd)
                        ? clawd.y + actorPixelH(clawd) + 4
                        : clawdFloorY + actorPixelH(clawd) - 2;
                g2.setColor(new Color(0, 0, 0, draggedActor == clawd ? 24 : 55));
                g2.fillOval((int) Math.round(clawd.x + s), (int) Math.round(shadowY),
                        (clawd.getGridWidth() - 2) * s, Math.max(4, s + 1));
            }

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            if (state().showCoffeeCup) {
                double[] c = coffeeCupOrigin();
                PixelRenderer.drawCoffeeCup(g2, (int) Math.round(c[0]), (int) Math.round(c[1]), s);
            }

            if (mode == StackMode.CAT_ON_CLAWD) {
                PixelRenderer.drawMascot(g2, clawd, s, false, state().clawdGlasses);
                if (state().showPurpleCat) {
                    PixelRenderer.drawMascot(g2, purpleCat, s, state().auroraCape, false);
                }
            } else {
                if (state().showPurpleCat) {
                    PixelRenderer.drawMascot(g2, purpleCat, s, state().auroraCape, false);
                }
                PixelRenderer.drawMascot(g2, clawd, s, false, state().clawdGlasses);
            }

            for (Particle p : particles) {
                PixelRenderer.drawParticle(g2, p, s);
            }

            SpeechBubble bubble = chatter.getActiveBubble();
            if (bubble != null) {
                float fade = bubble.life < 0.4 ? (float) (bubble.life / 0.4) : 1f;
                int cx = (int) Math.round(bubble.owner.x + actorPixelW(bubble.owner) / 2.0);
                int by = (int) Math.round(bubble.owner.y) - 4;
                PixelRenderer.drawSpeechBubble(g2, cx, by, getWidth(), bubble.text, fade);
            }
        } finally {
            g2.dispose();
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public void dispose() {
        timer.stop();
    }
}
