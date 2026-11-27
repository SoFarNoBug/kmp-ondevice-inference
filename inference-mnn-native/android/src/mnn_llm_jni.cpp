#include <jni.h>

#include <string>

#include "mnn_llm_session.h"

namespace {

jstring to_jstring(JNIEnv* env, const std::string& s) {
    return env->NewStringUTF(s.c_str());
}

std::string from_jstring(JNIEnv* env, jstring js) {
    if (js == nullptr) {
        return {};
    }
    const char* chars = env->GetStringUTFChars(js, nullptr);
    if (chars == nullptr) {
        return {};
    }
    std::string out(chars);
    env->ReleaseStringUTFChars(js, chars);
    return out;
}

inference_mnn::MnnLlmSession* as_session(jlong handle) {
    return reinterpret_cast<inference_mnn::MnnLlmSession*>(handle);
}

} // namespace

extern "C" {

JNIEXPORT jlong JNICALL
Java_com_jlj_kmp_inference_mnn_MnnJni_nativeCreate(
    JNIEnv* env,
    jclass,
    jstring configPath,
    jobjectArray errorOut) {
    const std::string path = from_jstring(env, configPath);
    if (path.empty()) {
        if (errorOut != nullptr && env->GetArrayLength(errorOut) > 0) {
            env->SetObjectArrayElement(errorOut, 0, to_jstring(env, "config path is empty"));
        }
        return 0;
    }
    auto* session = new inference_mnn::MnnLlmSession(path);
    std::string err;
    if (!session->load(&err)) {
        delete session;
        if (errorOut != nullptr && env->GetArrayLength(errorOut) > 0) {
            env->SetObjectArrayElement(errorOut, 0, to_jstring(env, err));
        }
        return 0;
    }
    return reinterpret_cast<jlong>(session);
}

JNIEXPORT jboolean JNICALL
Java_com_jlj_kmp_inference_mnn_MnnJni_nativeSetConfig(
    JNIEnv* env,
    jclass,
    jlong handle,
    jstring json,
    jobjectArray errorOut) {
    auto* session = as_session(handle);
    if (session == nullptr) {
        if (errorOut != nullptr && env->GetArrayLength(errorOut) > 0) {
            env->SetObjectArrayElement(errorOut, 0, to_jstring(env, "null handle"));
        }
        return JNI_FALSE;
    }
    std::string err;
    const bool ok = session->set_config_json(from_jstring(env, json), &err);
    if (!ok && errorOut != nullptr && env->GetArrayLength(errorOut) > 0) {
        env->SetObjectArrayElement(errorOut, 0, to_jstring(env, err));
    }
    return ok ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jint JNICALL
Java_com_jlj_kmp_inference_mnn_MnnJni_nativeGenerate(
    JNIEnv* env,
    jclass,
    jlong handle,
    jstring prompt,
    jint maxNewTokens,
    jobject listener,
    jobjectArray errorOut) {
    auto* session = as_session(handle);
    if (session == nullptr) {
        if (errorOut != nullptr && env->GetArrayLength(errorOut) > 0) {
            env->SetObjectArrayElement(errorOut, 0, to_jstring(env, "null handle"));
        }
        return -1;
    }

    jclass listenerClass = nullptr;
    jmethodID onDelta = nullptr;
    if (listener != nullptr) {
        listenerClass = env->GetObjectClass(listener);
        onDelta = env->GetMethodID(listenerClass, "onDelta", "(Ljava/lang/String;)Z");
        if (onDelta == nullptr) {
            if (errorOut != nullptr && env->GetArrayLength(errorOut) > 0) {
                env->SetObjectArrayElement(
                    errorOut, 0, to_jstring(env, "listener.onDelta(String):Boolean missing"));
            }
            return -1;
        }
    }

    std::string err;
    const int rc = session->generate(
        from_jstring(env, prompt),
        static_cast<int>(maxNewTokens),
        [&](const std::string& delta) -> bool {
            if (listener == nullptr || onDelta == nullptr) {
                return false;
            }
            jstring jdelta = to_jstring(env, delta);
            const jboolean stop = env->CallBooleanMethod(listener, onDelta, jdelta);
            env->DeleteLocalRef(jdelta);
            if (env->ExceptionCheck()) {
                env->ExceptionClear();
                return true;
            }
            return stop == JNI_TRUE;
        },
        &err);

    if (rc < 0 && errorOut != nullptr && env->GetArrayLength(errorOut) > 0) {
        env->SetObjectArrayElement(errorOut, 0, to_jstring(env, err));
    }
    return rc;
}

JNIEXPORT void JNICALL
Java_com_jlj_kmp_inference_mnn_MnnJni_nativeRequestStop(JNIEnv*, jclass, jlong handle) {
    auto* session = as_session(handle);
    if (session != nullptr) {
        session->request_stop();
    }
}

JNIEXPORT jint JNICALL
Java_com_jlj_kmp_inference_mnn_MnnJni_nativeLastPromptTokens(JNIEnv*, jclass, jlong handle) {
    auto* session = as_session(handle);
    return session != nullptr ? session->last_prompt_tokens() : 0;
}

JNIEXPORT jint JNICALL
Java_com_jlj_kmp_inference_mnn_MnnJni_nativeLastGenTokens(JNIEnv*, jclass, jlong handle) {
    auto* session = as_session(handle);
    return session != nullptr ? session->last_gen_tokens() : 0;
}

JNIEXPORT void JNICALL
Java_com_jlj_kmp_inference_mnn_MnnJni_nativeRelease(JNIEnv*, jclass, jlong handle) {
    auto* session = as_session(handle);
    delete session;
}

} // extern "C"
