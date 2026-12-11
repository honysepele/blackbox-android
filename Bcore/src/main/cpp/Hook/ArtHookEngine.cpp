#include "ArtHookEngine.h"

#include "Dobby/dobby.h"
#include <xdl.h>
#include <lsplant.hpp>

#include <string>

#include "Log.h"
#include "BoxCore.h"

namespace {
void *g_art_handle = nullptr;
bool g_initialized = false;

void *resolveArtSymbol(std::string_view name) {
    if (g_art_handle == nullptr || name.empty()) return nullptr;
    const std::string symbol(name);
    if (void *address = xdl_sym(g_art_handle, symbol.c_str(), nullptr)) return address;
    return xdl_dsym(g_art_handle, symbol.c_str(), nullptr);
}
}  // namespace

bool ArtHookEngine::init(JNIEnv *env) {
    if (g_initialized) return true;
    if (env == nullptr) return false;

    // LSPlant 6.4 is validated for Android API 21–35. Do not attempt
    // initialization on newer ART versions with this pinned release.
    const int api = BoxCore::getApiLevel();
    if (api < 21 || api > 35) {
        ALOGE("LSPlant 6.4 does not support Android API %d", api);
        return false;
    }

    g_art_handle = xdl_open("libart.so", XDL_DEFAULT);
    if (g_art_handle == nullptr) {
        ALOGE("Unable to open libart.so for ART symbol resolution");
        return false;
    }

    lsplant::InitInfo info;
    info.inline_hooker = [](void *target, void *replacement) -> void * {
        void *backup = nullptr;
        if (target == nullptr || replacement == nullptr) return nullptr;
        if (DobbyHook(target, replacement, &backup) != 0) return nullptr;
        return backup;
    };
    info.inline_unhooker = [](void *target) -> bool {
        return target != nullptr && DobbyDestroy(target) == 0;
    };
    info.art_symbol_resolver = resolveArtSymbol;

    g_initialized = lsplant::Init(env, info);
    if (!g_initialized) {
        ALOGE("lsplant::Init failed; ART method hooking remains disabled");
        xdl_close(g_art_handle);
        g_art_handle = nullptr;
        return false;
    }

    ALOGD("LSPlant ART hook engine initialized (API %d)", api);
    return true;
}

bool ArtHookEngine::isInitialized() {
    return g_initialized;
}
