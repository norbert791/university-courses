#pragma once
#include<iostream>
#include<utility>
#include<iostream>

template<typename T>
void printArray(const int &size, const T* array) {
    for (int i = 0; i < size; i++) {
        std::cout<<array[i]<<" ";
    }
    std::cout<<std::endl;
}



