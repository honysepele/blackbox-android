cmake_minimum_required(VERSION 3.22.1)
project(blackbox LANGUAGES C CXX)

find_package(lsplant REQUIRED CONFIG)

set(CMAKE_C_STANDARD 11)
set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS ON)

set(BB_ROOT ${CMAKE_CURRENT_SOURCE_DIR})
set(BB_ABI ${ANDROID_ABI})

add_library(dobby STATIC IMPORTED)
set_target_properties(dobby PROPERTIES
    IMPORTED_LOCATION "${BB_ROOT}/Dobby/${BB_ABI}/libdobby.a"
)

add_library(xdl STATIC
    xdl/xdl.c
    xdl/xdl_iterate.c
    xdl/xdl_linker.c
    xdl/xdl_lzma.c
    xdl/xdl_util.c
)
target_include_directories(xdl PUBLIC "${BB_ROOT}")
target_compile_options(xdl PRIVATE -fno-exceptions -fno-rtti)

add_library(blackbox SHARED
    BoxCore.cpp
    hidden_api.cpp
    IO.cpp
    Utils/elf_util.cpp
    Hook/DexFileHook.cpp
    Hook/FileSystemHook.cpp
    Utils/VirtualSpoof.cpp
    Utils/HexDump.cpp
    Utils/AntiDetection.cpp
    Hook/VMClassLoaderHook.cpp
    Hook/UnixFileSystemHook.cpp
    Hook/BinderHook.cpp
    Hook/BaseHook.cpp
    Hook/ArtHookEngine.cpp
    Hook/RuntimeHook.cpp
    Hook/RuntimeExecHook.cpp
    JniHook/JniHook.cpp
)

target_include_directories(blackbox PRIVATE "${BB_ROOT}")
target_compile_options(blackbox PRIVATE
    -Wno-error=format-security
    -fvisibility=hidden
    -ffunction-sections
    -fdata-sections
    -w
    -fms-extensions
)
target_link_options(blackbox PRIVATE
    -Wl,--gc-sections
    -Wl,-z,max-page-size=16384
)
target_link_libraries(blackbox PRIVATE dobby xdl lsplant::lsplant log android z)
