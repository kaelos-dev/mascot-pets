package dev.kaelos.mascotpets.actions;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.ToggleAction;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import dev.kaelos.mascotpets.ui.MascotPetsOverlayService;
import org.jetbrains.annotations.NotNull;

public final class ToggleMascotPetsAction extends ToggleAction implements DumbAware {
    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.EDT;
    }

    @Override
    public boolean isSelected(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        return project != null && MascotPetsOverlayService.getInstance(project).isOverlayVisible();
    }

    @Override
    public void setSelected(@NotNull AnActionEvent e, boolean state) {
        Project project = e.getProject();
        if (project != null) {
            MascotPetsOverlayService.getInstance(project).setOverlayVisible(state);
        }
    }
}
