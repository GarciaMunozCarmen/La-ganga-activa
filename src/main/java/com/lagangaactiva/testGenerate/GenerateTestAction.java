package com.lagangaactiva.testGenerate;

import com.intellij.notification.*;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

public class GenerateTestAction extends AnAction {

    private static final int MAX_ATTEMPTS = 3;

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        Editor editor = e.getData(CommonDataKeys.EDITOR);

        if (project == null || editor == null) {
            notify(project,
                    "Error",
                    "Please open a file first",
                    NotificationType.WARNING);
            return;
        }

        String controllerCode =
                RestControllerReader.extractControllerCode(editor, project);
        String className =
                RestControllerReader.getClassName(editor, project);

        if (controllerCode == null) {
            notify(project,
                    "Not a REST controller",
                    "Please open a @RestController file first",
                    NotificationType.WARNING);
            return;
        }

        notify(project,
                "Generating test for " + className,
                "Sending to AI...",
                NotificationType.INFORMATION);

        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            DatabaseService.createTableIfNotExists();

            TestGenerator generator = new TestGenerator();
            String previousError = null;
            String testCode = null;
            String filePath = null;

            for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
                final int currentAttempt = attempt;

                ApplicationManager.getApplication().invokeLater(() ->
                        notify(project,
                                "Attempt " + currentAttempt + " of " + MAX_ATTEMPTS,
                                "Generating test...",
                                NotificationType.INFORMATION)
                );

                testCode = generator.generateTest(
                        controllerCode, className, previousError);

                testCode = cleanCode(testCode);

                filePath = TestFileWriter.writeTestFile(
                        project, className, testCode);

                if (filePath != null && !filePath.startsWith("ERROR")) {
                    final String finalTestCode = testCode;
                    final int finalAttempt = attempt;
                    final String finalPath = filePath;

                    ApplicationManager.getApplication().invokeLater(() -> {
                        DatabaseService.saveTest(
                                className,
                                controllerCode,
                                finalTestCode,
                                finalAttempt);

                        notify(project,
                                "Test generated successfully!",
                                className + "IntegrationTest.java created at " +
                                        finalPath + " after " + finalAttempt + " attempt(s)",
                                NotificationType.INFORMATION);
                    });
                    return;
                }

                previousError = filePath;
            }

            final String lastError = previousError;
            ApplicationManager.getApplication().invokeLater(() ->
                    notify(project,
                            "Failed after " + MAX_ATTEMPTS + " attempts",
                            lastError != null ? lastError : "Unknown error",
                            NotificationType.ERROR)
            );
        });
    }

    private String cleanCode(String code) {
        if (code == null) return "";
        code = code.replaceAll("```java", "")
                .replaceAll("```", "")
                .trim();
        return code;
    }

    private void notify(Project project,
                        String title,
                        String message,
                        NotificationType type) {
        NotificationGroupManager.getInstance()
                .getNotificationGroup("Integration Test Generator")
                .createNotification(title, message, type)
                .notify(project);
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        e.getPresentation().setEnabledAndVisible(editor != null);
    }
}