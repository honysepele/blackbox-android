#ifndef BLACKBOX_RUNTIMEEXECHook_H
#define BLACKBOX_RUNTIMEEXECHook_H

#include <jni.h>

class RuntimeExecHook {
public:
    static bool init(JNIEnv *env);
};

#endif
