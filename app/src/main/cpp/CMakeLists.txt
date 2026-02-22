cmake_minimum_required(VERSION 4.1.2)
project("myapplication")

add_library(myapplication SHARED
        native-lib.cpp)

target_link_libraries(myapplication
        android
        log
        jnigraphics)
