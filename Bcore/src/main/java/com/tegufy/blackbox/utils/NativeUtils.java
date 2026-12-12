package com.tegufy.blackbox.utils;

import android.os.Build;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Extracts native libraries for the ABIs supported by the host, in Android's
 * preferred order. The package installer clears the destination first so
 * same-length libraries from a previous app version cannot be reused.
 */
public class NativeUtils {
    public static final String TAG = "VirtualM";

    public static void copyNativeLib(File apk, File nativeLibDir) throws Exception {
        long startTime = System.currentTimeMillis();
        if (!nativeLibDir.exists() && !nativeLibDir.mkdirs()) {
            throw new IOException("Unable to create native library directory: " + nativeLibDir);
        }
        try (ZipFile zipfile = new ZipFile(apk.getAbsolutePath())) {
            String[] supportedAbis = Build.SUPPORTED_ABIS;
            if (supportedAbis == null || supportedAbis.length == 0) {
                supportedAbis = new String[]{Build.CPU_ABI};
            }

            for (String abi : supportedAbis) {
                if (abi != null && !abi.isEmpty()
                        && findAndCopyNativeLib(zipfile, abi, nativeLibDir)) {
                    return;
                }
            }

            // Retain compatibility with legacy APKs that package armeabi only.
            findAndCopyNativeLib(zipfile, "armeabi", nativeLibDir);
        } finally {
            Log.d(TAG, "Native library extraction finished in "
                    + (System.currentTimeMillis() - startTime) + "ms");
        }
    }

    private static boolean findAndCopyNativeLib(ZipFile zipfile, String cpuArch,
                                                 File nativeLibDir) throws Exception {
        Log.d(TAG, "Checking native ABI: " + cpuArch);
        boolean hasLibDirectory = false;
        boolean foundMatchingSo = false;
        byte[] buffer = null;
        String libPrefix = "lib/" + cpuArch + "/";
        Enumeration<? extends ZipEntry> entries = zipfile.entries();

        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            String entryName = entry.getName();
            if (!hasLibDirectory && !entryName.startsWith("lib/")) {
                continue;
            }
            hasLibDirectory = true;
            if (!entryName.endsWith(".so") || !entryName.startsWith(libPrefix)) {
                continue;
            }

            if (buffer == null) {
                foundMatchingSo = true;
                Log.d(TAG, "Found native ABI directory: " + cpuArch);
                buffer = new byte[8192];
            }

            String libName = entryName.substring(entryName.lastIndexOf('/') + 1);
            File libFile = new File(nativeLibDir, libName);
            Log.d(TAG, "Extracting " + entryName + " (" + entry.getSize() + " bytes)");
            try (InputStream input = zipfile.getInputStream(entry);
                 FileOutputStream output = new FileOutputStream(libFile)) {
                copySo(buffer, input, output);
            }
        }

        // An APK with no native libraries needs no ABI fallback.
        if (!hasLibDirectory) {
            return true;
        }
        return foundMatchingSo;
    }

    private static void copySo(byte[] buffer, InputStream input, OutputStream output)
            throws IOException {
        BufferedInputStream bufferedInput = new BufferedInputStream(input);
        BufferedOutputStream bufferedOutput = new BufferedOutputStream(output);
        int count;
        while ((count = bufferedInput.read(buffer)) > 0) {
            bufferedOutput.write(buffer, 0, count);
        }
        bufferedOutput.flush();
    }
}
