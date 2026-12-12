#include "RuntimeExecHook.h"

#include <lsplant.hpp>
#include <vector>

#include "ArtHookEngine.h"
#include "Log.h"

namespace {
bool g_runtime_exec_hooked = false;

// Release JNI references according to their actual kind. LSPlant can retain or
// promote reflected Method references during hook installation.
void DeleteJniRef(JNIEnv *env, jobject ref) {
    if (env == nullptr || ref == nullptr) return;
    switch (env->GetObjectRefType(ref)) {
        case JNILocalRefType:
            env->DeleteLocalRef(ref);
            break;
        case JNIGlobalRefType:
            env->DeleteGlobalRef(ref);
            break;
        case JNIWeakGlobalRefType:
            env->DeleteWeakGlobalRef(ref);
            break;
        default:
            break;
    }
}

struct ExecOverload {
    const char *signature;
};

constexpr ExecOverload kExecOverloads[] = {
    {"(Ljava/lang/String;)Ljava/lang/Process;"},
    {"(Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/Process;"},
    {"(Ljava/lang/String;[Ljava/lang/String;Ljava/io/File;)Ljava/lang/Process;"},
    {"([Ljava/lang/String;)Ljava/lang/Process;"},
    {"([Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/Process;"},
    {"([Ljava/lang/String;[Ljava/lang/String;Ljava/io/File;)Ljava/lang/Process;"}
};
}

bool RuntimeExecHook::init(JNIEnv *env) {
    if (g_runtime_exec_hooked) return true;
    if (env == nullptr || !ArtHookEngine::init(env)) {
        ALOGE("Runtime.exec hook skipped: LSPlant is not initialized");
        return false;
    }

    jclass runtimeClass = env->FindClass("java/lang/Runtime");
    jclass hookerClass = env->FindClass("com/tegufy/blackbox/core/RuntimeExecHooker");
    if (runtimeClass == nullptr || hookerClass == nullptr) {
        if (env->ExceptionCheck()) env->ExceptionClear();
        ALOGE("Runtime.exec hook classes are unavailable");
        return false;
    }

    jmethodID constructor = env->GetMethodID(hookerClass, "<init>", "()V");
    jmethodID callback = env->GetMethodID(
        hookerClass, "dispatch", "([Ljava/lang/Object;)Ljava/lang/Object;");
    jmethodID setBackup = env->GetMethodID(
        hookerClass, "setBackup", "(Ljava/lang/reflect/Method;)V");
    jobject reflectedCallback = callback == nullptr ? nullptr : env->ToReflectedMethod(hookerClass, callback, JNI_FALSE);
    if (constructor == nullptr || callback == nullptr || reflectedCallback == nullptr || setBackup == nullptr) {
        if (env->ExceptionCheck()) env->ExceptionClear();
        ALOGE("RuntimeExecHooker callback methods are unavailable");
        return false;
    }

    std::vector<jobject> installedMethods;
    for (const auto &overload : kExecOverloads) {
        jmethodID targetId = env->GetMethodID(runtimeClass, "exec", overload.signature);
        if (targetId == nullptr) {
            if (env->ExceptionCheck()) env->ExceptionClear();
            ALOGE("Runtime.exec overload missing: %s", overload.signature);
            for (jobject method : installedMethods) {
                lsplant::UnHook(env, method);
                DeleteJniRef(env, method);
            }
            return false;
        }

        jobject reflectedTarget = env->ToReflectedMethod(runtimeClass, targetId, JNI_FALSE);
        jobject hooker = env->NewObject(hookerClass, constructor);
        if (reflectedTarget == nullptr || hooker == nullptr) {
            if (env->ExceptionCheck()) env->ExceptionClear();
            for (jobject method : installedMethods) {
                lsplant::UnHook(env, method);
                DeleteJniRef(env, method);
            }
            return false;
        }

        jobject backup = lsplant::Hook(env, reflectedTarget, hooker, reflectedCallback);
        if (backup == nullptr || env->ExceptionCheck()) {
            if (env->ExceptionCheck()) env->ExceptionClear();
            ALOGE("LSPlant failed to hook Runtime.exec overload: %s", overload.signature);
            for (jobject method : installedMethods) {
                lsplant::UnHook(env, method);
                DeleteJniRef(env, method);
            }
            return false;
        }
        env->CallVoidMethod(hooker, setBackup, backup);
        if (env->ExceptionCheck()) {
            env->ExceptionClear();
            lsplant::UnHook(env, reflectedTarget);
            for (jobject method : installedMethods) {
                lsplant::UnHook(env, method);
                DeleteJniRef(env, method);
            }
            return false;
        }

        installedMethods.push_back(env->NewGlobalRef(reflectedTarget));
        // LSPlant::Hook returns a global reference for the backup Method.
        // The Java hooker has retained its own reference via setBackup().
        DeleteJniRef(env, backup);
        DeleteJniRef(env, hooker);
        DeleteJniRef(env, reflectedTarget);
    }

    for (jobject method : installedMethods) DeleteJniRef(env, method);
    DeleteJniRef(env, reflectedCallback);
    g_runtime_exec_hooked = true;
    ALOGD("All six Runtime.exec overloads are hooked through LSPlant");
    return true;
}
