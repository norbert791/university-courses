project(Kikd - lista 7)

cmake_minimum_required(VERSION 3.10)
set(CMAKE_CXX_STANDARD 20)

set(CMAKE_CXX_COMPILER_ID)

add_executable(encoder encoder.cpp)
add_executable(decoder encoder.cpp)
add_executable(noise noise.cpp)
add_executable(diff diff.cpp)