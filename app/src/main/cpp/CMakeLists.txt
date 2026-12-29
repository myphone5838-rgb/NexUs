cmake_minimum_required(VERSION 3.22.1)
project("nexus_llama" LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

set(LLAMA_CPP_DIR "${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp")
if(EXISTS "${LLAMA_CPP_DIR}/include/llama.h" AND EXISTS "${LLAMA_CPP_DIR}/CMakeLists.txt")
    set(NEXUS_HAS_LLAMA_CPP ON)
    set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
    set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
    set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
    set(LLAMA_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
    set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
    set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
    add_subdirectory("${LLAMA_CPP_DIR}" llama_build EXCLUDE_FROM_ALL)
else()
    set(NEXUS_HAS_LLAMA_CPP OFF)
endif()

add_library(nexus_llama SHARED
    nexus_llama_jni.cpp
)

find_library(log-lib log)

if(NEXUS_HAS_LLAMA_CPP)
    target_compile_definitions(nexus_llama PRIVATE NEXUS_HAS_LLAMA_CPP=1)
    target_include_directories(nexus_llama PRIVATE
        "${LLAMA_CPP_DIR}/include"
        "${LLAMA_CPP_DIR}/ggml/include"
    )
    target_link_libraries(nexus_llama PRIVATE llama ggml ${log-lib})
else()
    target_link_libraries(nexus_llama PRIVATE ${log-lib})
endif()
