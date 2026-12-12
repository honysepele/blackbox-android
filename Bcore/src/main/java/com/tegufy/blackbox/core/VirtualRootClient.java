package com.tegufy.blackbox.core;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;

import com.tegufy.blackbox.BlackBoxCore;
import com.tegufy.blackbox.virtualroot.IVirtualRootService;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/** Guest-side client for Kumbau's private userspace Virtual Root Binder service. */
public final class VirtualRootClient {
    private static final Object LOCK = new Object();
    private static final AtomicLong REQUEST_IDS = new AtomicLong(1);
    private static final Executor BIND_EXECUTOR = Executors.newSingleThreadExecutor();
    private static volatile IVirtualRootService service;
    private static volatile boolean binding;
    private static volatile CountDownLatch connected = new CountDownLatch(0);

    private static final ServiceConnection CONNECTION = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            service = IVirtualRootService.Stub.asInterface(binder);
            synchronized (LOCK) { binding = false; connected.countDown(); }
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            service = null;
            synchronized (LOCK) { binding = false; }
        }
        @Override public void onBindingDied(ComponentName name) {
            service = null;
            synchronized (LOCK) { binding = false; }
        }
        @Override public void onNullBinding(ComponentName name) {
            service = null;
            synchronized (LOCK) { binding = false; connected.countDown(); }
        }
    };

    private VirtualRootClient() {}

    /** Starts the private Binder connection early; it never executes a command. */
    public static void warmUp() { getService(); }

    public static Process execute(List<String> argv) {
        if (argv == null || argv.isEmpty()) return deniedProcess(2, "Perintah virtual kosong.");
        try {
            IVirtualRootService endpoint = getService();
            if (endpoint == null) return deniedProcess(126, "Binder Virtual Root Kumbau tidak tersedia.");
            Bundle request = new Bundle();
            long requestId = REQUEST_IDS.getAndIncrement();
            request.putInt("protocol_version", 1);
            request.putLong("request_id", requestId);
            request.putStringArray("argv", argv.toArray(new String[0]));
            request.putLong("timeout_ms", 2000L);
            Bundle result = endpoint.execute(request);
            if (result == null || result.getLong("request_id", -1L) != requestId) {
                return deniedProcess(126, "Respons Binder Virtual Root tidak valid.");
            }
            String status = result.getString("status", "INTERNAL_ERROR");
            int exitCode = result.getInt("exit_code", 126);
            String stdout = result.getString("stdout", "");
            String stderr = result.getString("stderr", "");
            if (!"OK".equals(status) && stderr.isEmpty()) stderr = "Virtual Root: " + status;
            return new CompletedProcess(exitCode, stdout, stderr);
        } catch (Throwable error) {
            return deniedProcess(126, "Virtual Root Binder gagal: " +
                    (error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage()));
        }
    }

    private static IVirtualRootService getService() {
        IVirtualRootService current = service;
        if (current != null && current.asBinder().isBinderAlive()) return current;

        Context context;
        String hostPackage;
        try {
            context = BlackBoxCore.getContext();
            hostPackage = BlackBoxCore.getHostPkg();
        } catch (Throwable error) {
            return null;
        }
        if (context == null || hostPackage == null || hostPackage.isEmpty()) return null;

        CountDownLatch waitForConnection;
        synchronized (LOCK) {
            current = service;
            if (current != null && current.asBinder().isBinderAlive()) return current;
            if (!binding) {
                binding = true;
                connected = new CountDownLatch(1);
                Intent intent = new Intent();
                intent.setComponent(new ComponentName(hostPackage,
                        hostPackage + ".VirtualRootBinderService"));
                boolean accepted;
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        accepted = context.bindService(intent, Context.BIND_AUTO_CREATE, BIND_EXECUTOR, CONNECTION);
                    } else {
                        accepted = context.bindService(intent, CONNECTION, Context.BIND_AUTO_CREATE);
                    }
                } catch (Throwable error) {
                    accepted = false;
                }
                if (!accepted) {
                    binding = false;
                    connected.countDown();
                }
            }
            waitForConnection = connected;
        }

        // Never block the guest main thread waiting for ServiceConnection's main-thread callback.
        if (Looper.myLooper() == Looper.getMainLooper() && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return service;
        try {
            waitForConnection.await(1500, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
        current = service;
        return current != null && current.asBinder().isBinderAlive() ? current : null;
    }

    public static Process deniedProcess(int exitCode, String message) {
        return new CompletedProcess(exitCode, "", message == null ? "Virtual Root denied." : message);
    }

    private static final class CompletedProcess extends Process {
        private final int exitCode;
        private final InputStream stdout;
        private final InputStream stderr;
        private final OutputStream stdin = new ByteArrayOutputStream();

        CompletedProcess(int exitCode, String out, String err) {
            this.exitCode = exitCode;
            this.stdout = new ByteArrayInputStream(out.getBytes(StandardCharsets.UTF_8));
            this.stderr = new ByteArrayInputStream(err.getBytes(StandardCharsets.UTF_8));
        }
        @Override public OutputStream getOutputStream() { return stdin; }
        @Override public InputStream getInputStream() { return stdout; }
        @Override public InputStream getErrorStream() { return stderr; }
        @Override public int waitFor() { return exitCode; }
        @Override public boolean waitFor(long timeout, TimeUnit unit) { return true; }
        @Override public int exitValue() { return exitCode; }
        @Override public void destroy() { }
        @Override public Process destroyForcibly() { return this; }
        @Override public boolean isAlive() { return false; }
    }
}
