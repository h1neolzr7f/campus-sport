package com.example.project.common;

import java.nio.file.Path;

/**
 * Zero-dependency standalone security regression test for FileUploadSecurity.
 * Compiles & runs directly under JDK without requiring Maven download access.
 */
public class FileUploadSecurityTest {
    private static int passed = 0;

    private static void check(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("FAIL: " + msg);
        }
        passed++;
    }

    private static void expectThrows(Class<? extends Throwable> expected, Runnable fn, String msg) {
        try {
            fn.run();
        } catch (Throwable t) {
            if (expected.isInstance(t)) {
                passed++;
                return;
            }
            throw new AssertionError("FAIL (" + msg + "): expected " + expected.getSimpleName() + ", got " + t);
        }
        throw new AssertionError("FAIL (" + msg + "): expected exception " + expected.getSimpleName());
    }

    public static void main(String[] args) {
        check("png".equals(FileUploadSecurity.validateUpload("avatar.PNG", 1024, true)), "valid PNG image accepted");
        check("pdf".equals(FileUploadSecurity.validateUpload("report.pdf", 2048, false)), "valid PDF accepted for general upload");

        expectThrows(IllegalArgumentException.class,
                () -> FileUploadSecurity.validateUpload("shell.jsp", 100, false),
                "executable .jsp upload blocked");
        expectThrows(IllegalArgumentException.class,
                () -> FileUploadSecurity.validateUpload("payload.pdf", 100, true),
                "non-image blocked on image-only endpoint");
        expectThrows(IllegalArgumentException.class,
                () -> FileUploadSecurity.validateUpload("huge.png", FileUploadSecurity.MAX_IMAGE_BYTES + 1, true),
                "oversized image rejected");
        expectThrows(IllegalArgumentException.class,
                () -> FileUploadSecurity.validateUpload("empty.jpg", 0, true),
                "empty file rejected");

        Path base = Path.of("/tmp/campus-sport-files");
        Path ok = FileUploadSecurity.resolveSafeDownloadPath(base, "abc123.png");
        check(ok.startsWith(base.toAbsolutePath().normalize()), "safe filename stays inside root");

        expectThrows(IllegalArgumentException.class,
                () -> FileUploadSecurity.resolveSafeDownloadPath(base, "../../etc/passwd"),
                "dot-dot traversal blocked");
        expectThrows(IllegalArgumentException.class,
                () -> FileUploadSecurity.resolveSafeDownloadPath(base, "sub/file.png"),
                "nested slash filename blocked");
        expectThrows(IllegalArgumentException.class,
                () -> FileUploadSecurity.resolveSafeDownloadPath(base, "..\\windows\\win.ini"),
                "backslash traversal blocked");

        System.out.println("ALL " + passed + " FILE UPLOAD SECURITY CHECKS PASSED!");
    }
}
