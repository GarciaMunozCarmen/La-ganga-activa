package com.lagangaactiva.testGenerate;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.util.PsiTreeUtil;

public class RestControllerReader {

    public static String extractControllerCode(Editor editor, Project project) {
        PsiFile psiFile = PsiDocumentManager
                .getInstance(project)
                .getPsiFile(editor.getDocument());

        if (psiFile == null) return null;
        PsiClass psiClass = PsiTreeUtil
                .findChildOfType(psiFile, PsiClass.class);
        if (psiClass == null) return null;

        PsiModifierList modifiers = psiClass.getModifierList();
        if (modifiers == null) return null;

        boolean isRestController = false;
        for (PsiAnnotation annotation : modifiers.getAnnotations()) {
            String name = annotation.getQualifiedName();
            if (name != null && (
                    name.contains("RestController") ||
                            name.contains("Controller"))) {
                isRestController = true;
                break;
            }
        }
        if (!isRestController) return null;

        return psiFile.getText();
    }

    public static String getClassName(Editor editor, Project project) {
        PsiFile psiFile = PsiDocumentManager
                .getInstance(project)
                .getPsiFile(editor.getDocument());

        if (psiFile == null) return "UnknownController";

        PsiClass psiClass = PsiTreeUtil
                .findChildOfType(psiFile, PsiClass.class);

        if (psiClass == null) return "UnknownController";

        return psiClass.getName();
    }
}