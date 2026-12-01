package dev.kaelos.mascotpets.ide;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import dev.kaelos.mascotpets.ui.MascotPetsOverlayService;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MascotPetsStartupActivity implements ProjectActivity {
    @Override
    public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super Unit> continuation) {
        MascotPetsOverlayService.getInstance(project).attachIfNeeded();
        return Unit.INSTANCE;
    }
}
