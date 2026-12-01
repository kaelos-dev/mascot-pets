package dev.kaelos.mascotpets.ui;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.IdeFrame;
import com.intellij.openapi.wm.WindowManager;
import dev.kaelos.mascotpets.ide.IdeActivityMonitor;
import dev.kaelos.mascotpets.settings.MascotPetsSettings;

import javax.swing.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

@Service(Service.Level.PROJECT)
public final class MascotPetsOverlayService implements Disposable {
    private final Project project;
    private MascotOverlayPanel overlayPanel;
    private JLayeredPane attachedLayeredPane;
    private ComponentAdapter resizeListener;
    private boolean monitorInstalled = false;

    public MascotPetsOverlayService(Project project) {
        this.project = project;
    }

    public static MascotPetsOverlayService getInstance(Project project) {
        return project.getService(MascotPetsOverlayService.class);
    }

    public void attachIfNeeded() {
        ApplicationManager.getApplication().invokeLater(() -> {
            if (!project.isDisposed()) {
                tryAttach(10);
            }
        });
    }

    private void tryAttach(int retriesLeft) {
        if (project.isDisposed() || overlayPanel != null) {
            return;
        }

        IdeFrame ideFrame = WindowManager.getInstance().getIdeFrame(project);
        JRootPane rootPane = (ideFrame != null && ideFrame.getComponent() != null)
                ? SwingUtilities.getRootPane(ideFrame.getComponent())
                : null;
        JLayeredPane layeredPane = rootPane != null ? rootPane.getLayeredPane() : null;

        if (layeredPane == null || layeredPane.getWidth() <= 0 || layeredPane.getHeight() <= 0) {
            if (retriesLeft > 0) {
                Timer retry = new Timer(350, e -> tryAttach(retriesLeft - 1));
                retry.setRepeats(false);
                retry.start();
            }
            return;
        }

        MascotPetsSettings settings = MascotPetsSettings.getInstance();
        MascotOverlayPanel panel = new MascotOverlayPanel(settings, () -> setOverlayVisible(false));
        Disposer.register(this, panel);

        layeredPane.add(panel, JLayeredPane.PALETTE_LAYER);
        panel.syncToParentBounds();
        panel.setVisible(settings.getState().overlayVisible);

        ComponentAdapter listener = new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                panel.syncToParentBounds();
            }
        };
        layeredPane.addComponentListener(listener);

        overlayPanel = panel;
        attachedLayeredPane = layeredPane;
        resizeListener = listener;

        if (!monitorInstalled) {
            installActivityMonitor();
            monitorInstalled = true;
        }

        layeredPane.revalidate();
        layeredPane.repaint();
    }

    private void installActivityMonitor() {
        IdeActivityMonitor monitor = new IdeActivityMonitor(project, new IdeActivityMonitor.Listener() {
            @Override
            public void onTyping() {
                if (isOverlayVisible() && overlayPanel != null) {
                    overlayPanel.onEditorTyping();
                }
            }

            @Override
            public void onSaved() {
                if (isOverlayVisible() && overlayPanel != null) {
                    overlayPanel.onProjectSaved();
                }
            }

            @Override
            public void onErrorsIncreased(int errorCount) {
                if (isOverlayVisible() && overlayPanel != null) {
                    overlayPanel.onEditorErrorDetected(errorCount);
                }
            }

            @Override
            public void onErrorsCleared() {
                if (isOverlayVisible() && overlayPanel != null) {
                    overlayPanel.onEditorErrorsCleared();
                }
            }
        });
        monitor.install(this);
    }

    public boolean isOverlayVisible() {
        return MascotPetsSettings.getInstance().getState().overlayVisible;
    }

    public void setOverlayVisible(boolean visible) {
        MascotPetsSettings.getInstance().getState().overlayVisible = visible;
        ApplicationManager.getApplication().invokeLater(() -> {
            if (project.isDisposed()) {
                return;
            }
            if (overlayPanel == null && visible) {
                attachIfNeeded();
                return;
            }
            if (overlayPanel != null) {
                overlayPanel.setVisible(visible);
                if (visible) {
                    overlayPanel.syncToParentBounds();
                }
                if (overlayPanel.getParent() != null) {
                    overlayPanel.getParent().repaint();
                }
            }
        });
    }

    public void resetPosition() {
        ApplicationManager.getApplication().invokeLater(() -> {
            if (project.isDisposed()) {
                return;
            }
            setOverlayVisible(true);
            if (overlayPanel != null) {
                overlayPanel.resetPosition();
            }
        });
    }

    @Override
    public void dispose() {
        if (attachedLayeredPane != null) {
            if (resizeListener != null) {
                attachedLayeredPane.removeComponentListener(resizeListener);
            }
            if (overlayPanel != null) {
                attachedLayeredPane.remove(overlayPanel);
                attachedLayeredPane.repaint();
            }
        }

        overlayPanel = null;
        attachedLayeredPane = null;
        resizeListener = null;
    }
}
