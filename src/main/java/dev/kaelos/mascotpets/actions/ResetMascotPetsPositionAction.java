package dev.kaelos.mascotpets.actions;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import dev.kaelos.mascotpets.ui.MascotPetsOverlayService;
import org.jetbrains.annotations.NotNull;

public final class ResetMascotPetsPositionAction extends AnAction implements DumbAware {
    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.EDT;
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project != null) {
            MascotPetsOverlayService.getInstance(project).resetPosition();
        }
    }
}
