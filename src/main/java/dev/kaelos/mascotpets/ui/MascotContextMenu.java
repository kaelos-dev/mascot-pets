package dev.kaelos.mascotpets.ui;

import com.intellij.openapi.ui.JBMenuItem;
import com.intellij.openapi.ui.JBPopupMenu;
import dev.kaelos.mascotpets.settings.MascotLanguage;
import dev.kaelos.mascotpets.settings.MascotPetsSettings;
import dev.kaelos.mascotpets.settings.StackMode;
import dev.kaelos.mascotpets.util.Callbacks;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public final class MascotContextMenu {
    private MascotContextMenu() {}

    public static void show(Component invoker, int x, int y, MascotPetsSettings settings, Callbacks cb) {
        MascotPetsSettings.State state = settings.getState();
        boolean ru = state.language == MascotLanguage.RU;
        JBPopupMenu menu = new JBPopupMenu();

        menu.add(item(ru ? "♥ Погладить обоих" : "♥ Pet Both", cb::onPetBoth));
        menu.add(item(ru ? "☕ Кофе-брейк" : "☕ Coffee Break", cb::onGiveCoffee));

        menu.addSeparator();

        JMenu stackMenu = new JMenu(ru ? "Поза (стак)" : "Stack Pose");
        stackMenu.add(check(ru ? "Clawd на Gemini" : "Clawd on Gemini", state.stackMode == StackMode.CLAWD_ON_CAT,
                sel -> cb.onStackModeChanged(StackMode.CLAWD_ON_CAT)));
        stackMenu.add(check(ru ? "Gemini на Clawd" : "Gemini on Clawd", state.stackMode == StackMode.CAT_ON_CLAWD,
                sel -> cb.onStackModeChanged(StackMode.CAT_ON_CLAWD)));
        stackMenu.add(check(ru ? "Рядом" : "Side by Side", state.stackMode == StackMode.NONE,
                sel -> cb.onStackModeChanged(StackMode.NONE)));
        menu.add(stackMenu);

        menu.add(check(ru ? "Самостоятельные прогулки" : "Autonomous Walking", state.freeRoam, cb::onFreeRoamChanged));
        menu.add(check(ru ? "Облачка с фразами" : "Speech Bubbles", state.speechBubbles, cb::onSpeechBubblesChanged));
        menu.add(check(ru ? "Болтовня и троллинг ошибок" : "Chatter & Error Trolling", state.randomChatter, cb::onRandomChatterChanged));

        menu.addSeparator();

        menu.add(check(ru ? "Котик Gemini" : "Gemini Cat", state.showPurpleCat, cb::onShowPurpleCatChanged));
        menu.add(check(ru ? "Кружка кофе" : "Coffee Cup", state.showCoffeeCup, cb::onShowCoffeeCupChanged));
        menu.add(check(ru ? "Очки для Clawd" : "Clawd Pixel Shades", state.clawdGlasses, cb::onClawdGlassesChanged));
        menu.add(check(ru ? "Радужный плащ Gemini" : "Gemini Aurora Cape", state.auroraCape, cb::onAuroraCapeChanged));

        JMenu sizeMenu = new JMenu(ru ? "Размер" : "Size");
        int[] scales = {3, 4, 5, 6};
        String[] labels = ru
                ? new String[]{"3x Компактный", "4x Обычный", "5x Крупный", "6x Огромный"}
                : new String[]{"3x Compact", "4x Default", "5x Large", "6x Jumbo"};
        for (int i = 0; i < scales.length; i++) {
            int sc = scales[i];
            sizeMenu.add(check(labels[i], state.pixelScale == sc, sel -> cb.onPixelScaleChanged(sc)));
        }
        menu.add(sizeMenu);

        JMenu langMenu = new JMenu(ru ? "Язык / Language" : "Language / Язык");
        langMenu.add(check("Русский", state.language == MascotLanguage.RU, sel -> cb.onLanguageChanged(MascotLanguage.RU)));
        langMenu.add(check("English", state.language == MascotLanguage.EN, sel -> cb.onLanguageChanged(MascotLanguage.EN)));
        menu.add(langMenu);

        menu.addSeparator();

        menu.add(item(ru ? "Вернуть в правый нижний угол" : "Reset to Bottom-Right", cb::onResetPosition));
        menu.add(item(ru ? "Скрыть маскотов" : "Hide Mascots", cb::onHideRequested));

        menu.show(invoker, x, y);
    }

    private static JBMenuItem item(String label, Runnable action) {
        JBMenuItem mi = new JBMenuItem(label);
        mi.addActionListener(e -> action.run());
        return mi;
    }

    private static JCheckBoxMenuItem check(String label, boolean selected, Consumer<Boolean> onToggle) {
        JCheckBoxMenuItem item = new JCheckBoxMenuItem(label, selected);
        item.addActionListener(e -> onToggle.accept(item.isSelected()));
        return item;
    }
}
