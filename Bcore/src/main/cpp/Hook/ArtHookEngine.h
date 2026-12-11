#ifndef BLACKBOX_ARTHOOKENGINE_H
#define BLACKBOX_ARTHOOKENGINE_H

#include <jni.h>

class ArtHookEngine {
public:
    static bool init(JNIEnv *env);
    static bool isInitialized();
};

#endif
