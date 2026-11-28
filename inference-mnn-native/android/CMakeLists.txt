cmake_minimum_required(VERSION 3.18.1)
project(inference_mnn_jni)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

set(PREBUILT_ROOT "${CMAKE_CURRENT_SOURCE_DIR}/prebuilt")
set(PREBUILT_INCLUDE "${PREBUILT_ROOT}/include")
set(PREBUILT_LIB_DIR "${PREBUILT_ROOT}/jniLibs/${ANDROID_ABI}")

if(NOT EXISTS "${PREBUILT_INCLUDE}/llm/llm.hpp")
    message(FATAL_ERROR
        "Missing MNN LLM headers at ${PREBUILT_INCLUDE}/llm/llm.hpp. "
        "See inference-mnn-native/README.md")
endif()
if(NOT EXISTS "${PREBUILT_LIB_DIR}/libMNN.so")
    message(FATAL_ERROR
        "Missing libMNN.so under ${PREBUILT_LIB_DIR}. "
        "See inference-mnn-native/README.md")
endif()

add_library(MNN SHARED IMPORTED)
set_target_properties(MNN PROPERTIES IMPORTED_LOCATION "${PREBUILT_LIB_DIR}/libMNN.so")

# Optional Express / LLM companion libs if present in the same ABI folder.
set(OPTIONAL_LIBS MNN_Express MNNOpenCL MNN_CL MNN_Vulkan MNN_GL)
foreach(libName IN LISTS OPTIONAL_LIBS)
    if(EXISTS "${PREBUILT_LIB_DIR}/lib${libName}.so")
        add_library(${libName} SHARED IMPORTED)
        set_target_properties(${libName} PROPERTIES
            IMPORTED_LOCATION "${PREBUILT_LIB_DIR}/lib${libName}.so")
        list(APPEND LINK_OPTIONAL ${libName})
    endif()
endforeach()

add_library(inference_mnn_jni SHARED
    src/mnn_llm_session.cpp
    src/mnn_llm_jni.cpp
)

target_include_directories(inference_mnn_jni PRIVATE
    "${CMAKE_CURRENT_SOURCE_DIR}/src"
    "${PREBUILT_INCLUDE}"
)

find_library(log-lib log)

target_link_libraries(inference_mnn_jni
    MNN
    ${LINK_OPTIONAL}
    ${log-lib}
)

# Drop DWARF only (--strip-debug); keeps more symbols than --strip-all for crash triage.
if(CMAKE_STRIP)
    add_custom_command(TARGET inference_mnn_jni POST_BUILD
        COMMAND ${CMAKE_STRIP} --strip-debug -- "$<TARGET_FILE:inference_mnn_jni>"
        COMMENT "strip-debug libinference_mnn_jni.so"
        VERBATIM
    )
endif()

# Ensure companion .so are packaged beside ours via jniLibs (Gradle copies prebuilt).
