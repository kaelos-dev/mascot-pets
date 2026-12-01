package dev.kaelos.mascotpets.ide;

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer;
import com.intellij.codeInsight.daemon.impl.HighlightInfo;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.editor.impl.DocumentMarkupModel;
import com.intellij.openapi.editor.markup.MarkupModel;
import com.intellij.openapi.editor.markup.RangeHighlighter;
import com.intellij.openapi.fileEditor.FileDocumentManagerListener;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.NotNull;

public final class IdeActivityMonitor {
    public interface Listener {
        void onTyping();

        void onSaved();

        void onErrorsIncreased(int errorCount);

        void onErrorsCleared();
    }

    private final Project project;
    private final Listener listener;
    private int lastErrorCount = 0;

    public IdeActivityMonitor(Project project, Listener listener) {
        this.project = project;
        this.listener = listener;
    }

    public void install(Disposable parentDisposable) {
        DocumentListener documentListener = new DocumentListener() {
            @Override
            public void documentChanged(@NotNull DocumentEvent event) {
                if (event.getNewLength() > 0 || event.getOldLength() > 0) {
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (!project.isDisposed()) {
                            listener.onTyping();
                        }
                    });
                }
            }
        };
        EditorFactory.getInstance().getEventMulticaster().addDocumentListener(documentListener, parentDisposable);

        MessageBusConnection connection = project.getMessageBus().connect(parentDisposable);

        connection.subscribe(FileDocumentManagerListener.TOPIC, new FileDocumentManagerListener() {
            @Override
            public void beforeAllDocumentsSaving() {
                ApplicationManager.getApplication().invokeLater(() -> {
                    if (!project.isDisposed()) {
                        listener.onSaved();
                    }
                });
            }
        });

        connection.subscribe(DaemonCodeAnalyzer.DAEMON_EVENT_TOPIC, new DaemonCodeAnalyzer.DaemonListener() {
            @Override
            public void daemonFinished() {
                ApplicationManager.getApplication().invokeLater(() -> {
                    if (!project.isDisposed()) {
                        inspectActiveEditorErrors();
                    }
                });
            }
        });
    }

    private void inspectActiveEditorErrors() {
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        if (editor == null) {
            return;
        }
        Document doc = editor.getDocument();
        MarkupModel markupModel = DocumentMarkupModel.forDocument(doc, project, false);
        if (markupModel == null) {
            return;
        }

        int errors = 0;
        for (RangeHighlighter highlighter : markupModel.getAllHighlighters()) {
            if (highlighter.getErrorStripeTooltip() instanceof HighlightInfo info
                    && info.getSeverity().compareTo(HighlightSeverity.ERROR) >= 0) {
                errors++;
            }
        }

        if (errors > lastErrorCount) {
            listener.onErrorsIncreased(errors);
        } else if (errors == 0 && lastErrorCount > 0) {
            listener.onErrorsCleared();
        }
        lastErrorCount = errors;
    }
}
