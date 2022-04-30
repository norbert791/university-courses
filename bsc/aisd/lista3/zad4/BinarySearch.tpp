//
// Created by norbert on 28.04.22.
//
#pragma once

#include "BinarySearch.hpp"
#include <vector>

template<typename T>
bool BinarySearch<T>::find(const std::vector<T>& array, T value) {
    return find(array, 0, array.size() - 1, value);
}

template<typename T>
bool BinarySearch<T>::find(const std::vector<T>& array, size_t l, size_t r, T val) {
    if (r >= l) {
        size_t mid = l + (r - l) / 2;

        if (this->compareElements(array[mid], val) == 0) {
            return true;
        }
        else if (this->compareElements(array[mid], val) > 0) {
            return find(array, l, mid - 1, val);
        }
        return find(array, mid + 1, r, val);
    }
    return false;
}