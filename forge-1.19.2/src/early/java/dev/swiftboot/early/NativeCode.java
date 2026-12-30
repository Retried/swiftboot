package dev.swiftboot.early;

import java.nio.file.Path;

/** This version has no Windows DLL, so Java does everything itself. */
final class NativeCode {
    private NativeCode() {
    }

    static void beginEarly(Path cache) {
    }

    /** False, so the shared code never calls the methods below. */
    static boolean install(Path cache) {
        return false;
    }

    static void closeInBackground() {
    }

    static void stopBackgroundClosing() {
    }

    static int openZip(String path) {
        return -1;
    }

    static byte[] readEntry(int file, long header, long packedSize, int size, int method, int checksum) {
        return null;
    }

    static void closeZips() {
    }
}
