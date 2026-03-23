cmake_minimum_required(VERSION 3.22.1)
project(vsdroid_llama)

add_library(vsdroid_llama SHARED llama_jni_bridge.cpp)

find_library(log-lib log)

target_link_libraries(vsdroid_llama ${log-lib})
