package com.lagangaactiva.testGenerate;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

public class TestFileWriter {

    public static String writeTestFile(Project project,
                                       String className,
                                       String testCode) {
        AtomicReference<String> result = new AtomicReference<>();

        // Extract package name from the generated test code
        String packageName = extractPackage(testCode);

        ApplicationManager.getApplication().invokeAndWait(() ->
                ApplicationManager.getApplication().runWriteAction(() -> {
                    try {
                        VirtualFile baseDir = project.getBaseDir();
                        VirtualFile testDir = findOrCreateTestDir(baseDir, packageName);

                        if (testDir == null) {
                            result.set("ERROR: Could not find or create test directory");
                            return;
                        }

                        String fileName = className + "IntegrationTest.java";

                        VirtualFile existing = testDir.findChild(fileName);
                        if (existing != null) {
                            existing.delete(null);
                        }

                        VirtualFile newFile = testDir.createChildData(null, fileName);
                        newFile.setBinaryContent(
                                testCode.getBytes(StandardCharsets.UTF_8));
                        result.set(newFile.getPath());

                    } catch (IOException e) {
                        result.set("ERROR: " + e.getMessage());
                    }
                })
        );

        return result.get();
    }

    private static String extractPackage(String testCode) {
        // Read the package line from the generated code
        // e.g. "package com.example.demo;" → "com.example.demo"
        if (testCode == null) return "";
        for (String line : testCode.split("\n")) {
            line = line.trim();
            if (line.startsWith("package ")) {
                return line.replace("package ", "")
                        .replace(";", "")
                        .trim();
            }
        }
        return "";
    }

    private static VirtualFile findOrCreateTestDir(VirtualFile baseDir,
                                                   String packageName) {
        try {
            VirtualFile src = baseDir.findChild("src");
            if (src == null) return null;

            // Create src/test if missing
            VirtualFile test = src.findChild("test");
            if (test == null) {
                test = src.createChildDirectory(null, "test");
            }

            // Create src/test/java if missing
            VirtualFile java = test.findChild("java");
            if (java == null) {
                java = test.createChildDirectory(null, "java");
            }

            // Create package folders e.g. com/example/demo
            if (packageName != null && !packageName.isEmpty()) {
                String[] parts = packageName.split("\\.");
                VirtualFile current = java;
                for (String part : parts) {
                    VirtualFile next = current.findChild(part);
                    if (next == null) {
                        next = current.createChildDirectory(null, part);
                    }
                    current = next;
                }
                return current;
            }

            return java;

        } catch (Exception e) {
            return null;
        }
    }
}