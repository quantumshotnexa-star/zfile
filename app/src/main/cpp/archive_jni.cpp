// JNI bridge placeholder. Every symbol is a stub that reports "not built".
#include <jni.h>

extern "C" JNIEXPORT jint JNICALL
Java_app_zfile_data_archive_NativeArchiveEngine_nativeExtract(
        JNIEnv* env, jobject /* thiz */, jstring /* archivePath */,
        jstring /* destinationPath */, jstring /* password */) {
    return -2;
}

extern "C" JNIEXPORT jint JNICALL
Java_app_zfile_data_archive_NativeArchiveEngine_nativeList(
        JNIEnv* env, jobject /* thiz */, jstring /* archivePath */, jstring /* password */) {
    return -2;
}
