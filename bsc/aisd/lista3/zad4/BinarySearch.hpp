//
// Created by norbert on 28.04.22.
//

#pragma once

#ifndef LISTA3_BINARYSEARCH_HPP
#define LISTA3_BINARYSEARCH_HPP

#include "../selects/Algorithm.hpp"

template<typename T>
class BinarySearch : public Algorithm<T> {
public:
    bool find(const std::vector<T> &array, T value);

private:
    bool find(const std::vector<T> &array, size_t l, size_t r, T val);
};

#include "BinarySearch.tpp"
#endif //LISTA3_BINARYSEARCH_HPP
