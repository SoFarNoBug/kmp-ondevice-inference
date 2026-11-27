#include "mnn_llm_session.h"

#include <sstream>
#include <streambuf>

#include "llm/llm.hpp"

namespace inference_mnn {
namespace {

using MNN::Transformer::Llm;
using MNN::Transformer::LlmStatus;

// MNN end_with marker used by response(..., "<eop>", ...). Control only.
constexpr const char* kEopMarker = "<eop>";
constexpr size_t kEopMarkerLen = 5; // strlen("<eop>")

/** Bytes needed for the UTF-8 sequence starting at lead, or 0 if invalid lead. */
size_t utf8_seq_len(unsigned char lead) {
    if ((lead & 0x80u) == 0) {
        return 1;
    }
    if ((lead & 0xE0u) == 0xC0u) {
        return 2;
    }
    if ((lead & 0xF0u) == 0xE0u) {
        return 3;
    }
    if ((lead & 0xF8u) == 0xF0u) {
        return 4;
    }
    return 0;
}

/**
 * Stream deltas to JNI only as complete UTF-8 + without "<eop>".
 * Partial multi-byte chars crash NewStringUTF (CheckJNI Modified UTF-8).
 */
class DeltaStreambuf : public std::streambuf {
public:
    DeltaStreambuf(MnnLlmSession::DeltaCallback cb, std::atomic<bool>* stop_flag)
        : cb_(std::move(cb)), stop_flag_(stop_flag) {}

    void flush_complete() {
        emit_from_pending(/*force_tail=*/true);
    }

protected:
    std::streamsize xsputn(const char* s, std::streamsize n) override {
        if (n <= 0) {
            return n;
        }
        pending_.append(s, static_cast<size_t>(n));
        emit_from_pending(/*force_tail=*/false);
        return n;
    }

    int overflow(int ch) override {
        if (ch == traits_type::eof()) {
            return traits_type::not_eof(ch);
        }
        char c = static_cast<char>(ch);
        return xsputn(&c, 1) == 1 ? ch : traits_type::eof();
    }

private:
    void emit_from_pending(bool force_tail) {
        if (stop_flag_ != nullptr && stop_flag_->load()) {
            pending_.clear();
            hold_.clear();
            return;
        }
        // Peel complete UTF-8 codepoints off pending_.
        std::string complete;
        size_t i = 0;
        while (i < pending_.size()) {
            const auto need = utf8_seq_len(static_cast<unsigned char>(pending_[i]));
            if (need == 0) {
                // Invalid lead — drop one byte so we never hand junk to JNI.
                ++i;
                continue;
            }
            if (i + need > pending_.size()) {
                break;
            }
            bool cont_ok = true;
            for (size_t k = 1; k < need; ++k) {
                if ((static_cast<unsigned char>(pending_[i + k]) & 0xC0u) != 0x80u) {
                    cont_ok = false;
                    break;
                }
            }
            if (!cont_ok) {
                ++i;
                continue;
            }
            complete.append(pending_, i, need);
            i += need;
        }
        pending_.erase(0, i);

        if (force_tail && !pending_.empty()) {
            // Incomplete trailing bytes at end-of-generate: drop (avoid NewStringUTF abort).
            pending_.clear();
        }

        if (complete.empty() && hold_.empty()) {
            return;
        }
        hold_.append(complete);

        // Strip full <eop> markers; keep a short ASCII prefix that might be "<eop>".
        for (;;) {
            const auto pos = hold_.find(kEopMarker);
            if (pos == std::string::npos) {
                break;
            }
            std::string before = hold_.substr(0, pos);
            hold_.erase(0, pos + kEopMarkerLen);
            if (!before.empty()) {
                deliver(before);
            }
        }
        // Hold back a proper prefix of "<eop>" so a split marker is not shown.
        size_t keep = 0;
        const size_t n = hold_.size();
        for (size_t p = 1; p < kEopMarkerLen && p <= n; ++p) {
            if (hold_.compare(n - p, p, kEopMarker, p) == 0) {
                keep = p;
            }
        }
        if (n > keep) {
            deliver(hold_.substr(0, n - keep));
            hold_.erase(0, n - keep);
        }
        if (force_tail && !hold_.empty()) {
            bool eop_prefix = false;
            for (size_t p = 1; p < kEopMarkerLen; ++p) {
                if (hold_ == std::string(kEopMarker, p)) {
                    eop_prefix = true;
                    break;
                }
            }
            if (!eop_prefix) {
                deliver(hold_);
            }
            hold_.clear();
        }
    }

    void deliver(const std::string& delta) {
        if (delta.empty() || cb_ == nullptr) {
            return;
        }
        if (stop_flag_ != nullptr && stop_flag_->load()) {
            return;
        }
        if (cb_(delta)) {
            if (stop_flag_ != nullptr) {
                stop_flag_->store(true);
            }
        }
    }

    MnnLlmSession::DeltaCallback cb_;
    std::atomic<bool>* stop_flag_;
    std::string pending_;
    std::string hold_;
};

} // namespace

MnnLlmSession::MnnLlmSession(std::string config_path) : config_path_(std::move(config_path)) {}

MnnLlmSession::~MnnLlmSession() {
    std::lock_guard<std::mutex> lock(mu_);
    if (llm_ != nullptr) {
        Llm::destroy(static_cast<Llm*>(llm_));
        llm_ = nullptr;
    }
}

bool MnnLlmSession::load(std::string* error_out) {
    std::lock_guard<std::mutex> lock(mu_);
    if (llm_ != nullptr) {
        return true;
    }
    Llm* llm = Llm::createLLM(config_path_);
    if (llm == nullptr) {
        if (error_out != nullptr) {
            *error_out = "Llm::createLLM failed for: " + config_path_;
        }
        return false;
    }
    // Prefill research defaults: no KV reuse; sync decode so streambuf runs on JNI caller thread.
    llm->set_config(R"({"reuse_kv":false,"async":false})");
    if (!llm->load()) {
        Llm::destroy(llm);
        if (error_out != nullptr) {
            *error_out = "Llm::load failed for: " + config_path_;
        }
        return false;
    }
    llm_ = llm;
    return true;
}

bool MnnLlmSession::set_config_json(const std::string& json, std::string* error_out) {
    std::lock_guard<std::mutex> lock(mu_);
    if (llm_ == nullptr) {
        if (error_out != nullptr) {
            *error_out = "Session not loaded";
        }
        return false;
    }
    if (!static_cast<Llm*>(llm_)->set_config(json)) {
        if (error_out != nullptr) {
            *error_out = "Llm::set_config failed";
        }
        return false;
    }
    return true;
}

int MnnLlmSession::generate(const std::string& prompt, int max_new_tokens,
                            DeltaCallback on_delta, std::string* error_out) {
    Llm* llm = nullptr;
    {
        std::lock_guard<std::mutex> lock(mu_);
        llm = static_cast<Llm*>(llm_);
        if (llm == nullptr) {
            if (error_out != nullptr) {
                *error_out = "Session not loaded";
            }
            return -1;
        }
        stop_requested_.store(false);
        last_prompt_tokens_ = 0;
        last_gen_tokens_ = 0;
    }

    try {
        DeltaStreambuf buf(std::move(on_delta), &stop_requested_);
        std::ostream os(&buf);
        const int tokens = max_new_tokens > 0 ? max_new_tokens : -1;

        // Prefill + decode: response(..., 0) then step generate(1) so stop can
        // break between tokens (MnnLlmChat pattern).
        // Each generate(1) ends with MAX_TOKENS_FINISHED — that is a step
        // boundary, NOT whole-response end. Only stop on EOS (stoped()), user
        // cancel, internal error, or hitting the overall token limit.
        llm->response(prompt, &os, "<eop>", 0);
        int current = 0;
        const int limit = tokens > 0 ? tokens : 512;
        while (!stop_requested_.load() && !llm->stoped() && current < limit) {
            llm->generate(1);
            ++current;
            const auto* ctx = llm->getContext();
            if (ctx != nullptr &&
                (ctx->status == LlmStatus::USER_CANCEL ||
                 ctx->status == LlmStatus::INTERNAL_ERROR)) {
                break;
            }
        }
        buf.flush_complete();

        {
            const auto* ctx = llm->getContext();
            if (ctx != nullptr) {
                last_prompt_tokens_ = ctx->prompt_len;
                const int from_output = static_cast<int>(ctx->output_tokens.size());
                last_gen_tokens_ = from_output > 0 ? from_output : current;
            } else {
                last_gen_tokens_ = current;
            }
        }

        if (stop_requested_.load()) {
            return 1;
        }
        const auto* ctx = llm->getContext();
        if (ctx != nullptr && ctx->status == LlmStatus::INTERNAL_ERROR) {
            if (error_out != nullptr) {
                *error_out = "Llm internal error during generate";
            }
            return -1;
        }
        return 0;
    } catch (const std::exception& ex) {
        if (error_out != nullptr) {
            *error_out = ex.what();
        }
        return -1;
    } catch (...) {
        if (error_out != nullptr) {
            *error_out = "Unknown native exception during generate";
        }
        return -1;
    }
}

void MnnLlmSession::request_stop() { stop_requested_.store(true); }

void MnnLlmSession::reset_kv() {
    std::lock_guard<std::mutex> lock(mu_);
    if (llm_ != nullptr) {
        static_cast<Llm*>(llm_)->reset();
    }
}

} // namespace inference_mnn
