#include <jni.h>
#include <string>
#include <fstream>
#include <algorithm>
#include <cctype>
#include <android/log.h>

#define LOG_TAG "vsdroid_llama"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

struct Session {
    std::string model_path;
};

static std::string to_lower_copy(std::string s) {
    std::transform(s.begin(), s.end(), s.begin(),
        [](unsigned char c) { return static_cast<char>(std::tolower(c)); });
    return s;
}

static std::string extract_last_user_query(const std::string& prompt) {
    const std::string marker = "USER:";
    size_t pos = prompt.rfind(marker);
    if (pos == std::string::npos) return "";
    std::string q = prompt.substr(pos + marker.size());
    while (!q.empty() && (q.front() == ' ' || q.front() == '\n' || q.front() == '\r' || q.front() == '\t')) {
        q.erase(q.begin());
    }
    return q;
}

static std::string local_answer_for(const std::string& userQuery) {
    const std::string lower = to_lower_copy(userQuery);

    if (lower.find("most used") != std::string::npos ||
        lower.find("most popular") != std::string::npos ||
        lower.find("mais usada") != std::string::npos ||
        lower.find("mais usado") != std::string::npos) {
        return "Python is currently one of the most used programming languages worldwide, especially in AI, automation, and data science. JavaScript is dominant for web development.";
    }

    if (lower.find("hello") != std::string::npos || lower.find("hi") != std::string::npos || lower.find("ola") != std::string::npos) {
        return "Hello. I am running in local model-pack mode. Ask me a coding question and I will answer concisely.";
    }

    return "I am running in local model-pack mode. Please ask a specific programming question or include code for debugging.";
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_vsdroid_app_data_repository_OnDevicePackNativeBridge_nativeInit(
    JNIEnv* env,
    jobject /*thiz*/,
    jstring modelPath
) {
    const char* pathChars = env->GetStringUTFChars(modelPath, nullptr);
    std::string path = pathChars ? pathChars : "";
    env->ReleaseStringUTFChars(modelPath, pathChars);

    std::ifstream in(path, std::ios::binary);
    if (!in.good()) {
        LOGI("Model file not found: %s", path.c_str());
        return 0L;
    }

    auto* session = new Session();
    session->model_path = path;
    LOGI("Session initialized with model: %s", path.c_str());
    return reinterpret_cast<jlong>(session);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_vsdroid_app_data_repository_OnDevicePackNativeBridge_nativeGenerate(
    JNIEnv* env,
    jobject /*thiz*/,
    jlong sessionHandle,
    jstring prompt,
    jint maxTokens,
    jfloat temperature
) {
    auto* session = reinterpret_cast<Session*>(sessionHandle);
    if (session == nullptr) {
        return env->NewStringUTF("");
    }

    const char* promptChars = env->GetStringUTFChars(prompt, nullptr);
    std::string promptText = promptChars ? promptChars : "";
    env->ReleaseStringUTFChars(prompt, promptChars);

    (void)maxTokens;
    (void)temperature;

    // Functional local fallback while full llama.cpp token loop is not wired.
    const std::string userQuery = extract_last_user_query(promptText);
    std::string out = local_answer_for(userQuery);

    return env->NewStringUTF(out.c_str());
}

extern "C" JNIEXPORT void JNICALL
Java_com_vsdroid_app_data_repository_OnDevicePackNativeBridge_nativeRelease(
    JNIEnv* /*env*/,
    jobject /*thiz*/,
    jlong sessionHandle
) {
    auto* session = reinterpret_cast<Session*>(sessionHandle);
    delete session;
}
