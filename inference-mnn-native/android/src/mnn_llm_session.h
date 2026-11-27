#pragma once

#include <atomic>
#include <cstdint>
#include <functional>
#include <mutex>
#include <string>

namespace inference_mnn {

/** Opaque session wrapping MNN::Transformer::Llm (headers from prebuilt/include). */
class MnnLlmSession {
public:
    using DeltaCallback = std::function<bool(const std::string& delta)>;

    explicit MnnLlmSession(std::string config_path);
    ~MnnLlmSession();

    MnnLlmSession(const MnnLlmSession&) = delete;
    MnnLlmSession& operator=(const MnnLlmSession&) = delete;

    bool load(std::string* error_out);
    bool set_config_json(const std::string& json, std::string* error_out);

    /**
     * Stream text generation. Invokes on_delta for each chunk; return true from
     * on_delta to request stop. Cooperative stop via request_stop() is also honored.
     * @return 0 ok finished, 1 stopped by user, -1 error
     */
    int generate(const std::string& prompt, int max_new_tokens, DeltaCallback on_delta,
                 std::string* error_out);

    void request_stop();
    void reset_kv();

    /** Prompt token count from last generate (0 if unknown). */
    int last_prompt_tokens() const { return last_prompt_tokens_; }
    /** Newly generated token count from last generate (0 if unknown). */
    int last_gen_tokens() const { return last_gen_tokens_; }

private:
    std::string config_path_;
    void* llm_ = nullptr; // MNN::Transformer::Llm*
    std::atomic<bool> stop_requested_{false};
    std::mutex mu_;
    int last_prompt_tokens_ = 0;
    int last_gen_tokens_ = 0;
};

} // namespace inference_mnn
