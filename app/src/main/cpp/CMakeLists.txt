cmake_minimum_required(VERSION 3.22.1)
project("zarchive_jni")

add_library(zarchive_jni SHARED archive_jni.cpp)
target_link_libraries(zarchive_jni log)
