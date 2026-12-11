package com.tegufy.blackbox.core.system.pm.installer;


import java.io.File;
import java.io.IOException;

import com.tegufy.blackbox.core.env.BEnvironment;
import com.tegufy.blackbox.core.system.pm.BPackageSettings;
import com.tegufy.blackbox.entity.pm.InstallOption;
import com.tegufy.blackbox.utils.FileUtils;
import com.tegufy.blackbox.utils.NativeUtils;


public class CopyExecutor implements Executor {

    @Override
    public int exec(BPackageSettings ps, InstallOption option, int userId) {
        File baseApk = new File(ps.pkg.baseCodePath);
        String[] sourceSplits = ps.pkg.applicationInfo == null
                ? null : ps.pkg.applicationInfo.splitSourceDirs;

        try {
            if (!option.isFlag(InstallOption.FLAG_SYSTEM)) {
                NativeUtils.copyNativeLib(baseApk, BEnvironment.getAppLibDir(ps.pkg.packageName));
                if (sourceSplits != null) {
                    for (String splitPath : sourceSplits) {
                        if (splitPath != null) {
                            NativeUtils.copyNativeLib(new File(splitPath),
                                    BEnvironment.getAppLibDir(ps.pkg.packageName));
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }

        if (option.isFlag(InstallOption.FLAG_STORAGE)) {
            File appDir = BEnvironment.getAppDir(ps.pkg.packageName);
            File newBaseApk = BEnvironment.getBaseApkDir(ps.pkg.packageName);
            try {
                if (!appDir.exists() && !appDir.mkdirs()) {
                    return -1;
                }
                if (option.isFlag(InstallOption.FLAG_URI_FILE)) {
                    boolean renamed = FileUtils.renameTo(baseApk, newBaseApk);
                    if (!renamed) {
                        FileUtils.copyFile(baseApk, newBaseApk);
                    }
                } else {
                    FileUtils.copyFile(baseApk, newBaseApk);
                }
                newBaseApk.setReadOnly();
                ps.pkg.baseCodePath = newBaseApk.getAbsolutePath();

                if (sourceSplits != null && sourceSplits.length > 0) {
                    String[] installedSplits = new String[sourceSplits.length];
                    for (int i = 0; i < sourceSplits.length; i++) {
                        File sourceSplit = new File(sourceSplits[i]);
                        File targetSplit = new File(appDir, "split_" + i + ".apk");
                        FileUtils.copyFile(sourceSplit, targetSplit);
                        targetSplit.setReadOnly();
                        installedSplits[i] = targetSplit.getAbsolutePath();
                    }
                    ps.pkg.applicationInfo.splitSourceDirs = installedSplits;
                    ps.pkg.applicationInfo.splitPublicSourceDirs = installedSplits.clone();
                }
                ps.pkg.applicationInfo.sourceDir = newBaseApk.getAbsolutePath();
                ps.pkg.applicationInfo.publicSourceDir = newBaseApk.getAbsolutePath();
            } catch (IOException e) {
                e.printStackTrace();
                return -1;
            }
        }
        return 0;
    }
}
