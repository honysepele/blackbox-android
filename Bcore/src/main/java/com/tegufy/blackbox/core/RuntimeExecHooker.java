package com.tegufy.blackbox.core;

import androidx.annotation.Keep;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

/** LSPlant callback for Runtime.exec overloads. */
@Keep
public final class RuntimeExecHooker {
    private volatile Method backup;

    public RuntimeExecHooker() {}

    public void setBackup(Method method) {
        backup = method;
    }

    /** LSPlant callback signature: Object callback(Object[] args). */
    public Object dispatch(Object[] args) throws Throwable {
        if (args == null || args.length < 2) {
            throw new IllegalArgumentException("Invalid Runtime.exec invocation");
        }
        Object receiver = args[0];
        Object[] parameters = Arrays.copyOfRange(args, 1, args.length);
        List<String> command = readCommand(parameters.length == 0 ? null : parameters[0]);
        if (command == null || command.isEmpty() || !isSu(command.get(0))) {
            return invokeBackup(receiver, parameters);
        }

        // Never invoke the original Runtime.exec for su. Bare su opens a bounded virtual shell.
        if (command.size() == 1) {
            return VirtualRootClient.interactiveShell();
        }
        if (command.size() < 3 || !"-c".equals(command.get(1))) {
            return VirtualRootClient.deniedProcess(2, "Gunakan su atau su -c <perintah> virtual.");
        }
        List<String> argv = new ArrayList<>();
        for (int i = 2; i < command.size(); i++) {
            String token = command.get(i);
            if (token == null || token.isEmpty()) {
                return VirtualRootClient.deniedProcess(2, "Argumen perintah kosong.");
            }
            argv.addAll(Arrays.asList(token.trim().split("\\s+")));
        }
        return VirtualRootClient.execute(argv);
    }

    private Object invokeBackup(Object receiver, Object[] parameters) throws Throwable {
        Method original = backup;
        if (original == null) {
            throw new IllegalStateException("Runtime.exec backup method is unavailable");
        }
        try {
            return original.invoke(receiver, parameters);
        } catch (InvocationTargetException e) {
            throw e.getCause() == null ? e : e.getCause();
        }
    }

    private static List<String> readCommand(Object value) {
        if (value instanceof String) {
            // Runtime.exec(String) uses whitespace tokenization, not shell quote parsing.
            String trimmed = ((String) value).trim();
            if (trimmed.isEmpty()) return new ArrayList<>();
            return new ArrayList<>(Arrays.asList(trimmed.split("\\s+")));
        }
        if (value instanceof String[]) {
            return new ArrayList<>(Arrays.asList((String[]) value));
        }
        return null;
    }

    private static boolean isSu(String executable) {
        if (executable == null) return false;
        return "su".equals(new File(executable).getName());
    }
}
