cmake_minimum_required(VERSION 3.22.1)
project("uniplayer_native" LANGUAGES C CXX)

add_library(uniplayer_native SHARED
    uni_color_math.c
    uni_native_core.cpp
)

target_compile_options(uniplayer_native PRIVATE -O3 -ffast-math)

find_library(log-lib log)
target_link_libraries(uniplayer_native ${log-lib})
