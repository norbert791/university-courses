//
// Created by norbert on 30.04.22.
//
#pragma once
#include "../selects/Algorithm.hpp"
#include <vector>

#ifndef LISTA3_QUICKSORTALGORITHM_HPP
#define LISTA3_QUICKSORTALGORITHM_HPP

template<typename T>
class QuickSortAlgorithm : public Algorithm<T>{
public:
    void sort(std::vector& array);
private:
    const size_t bucketSize = 5;
    void sort(std::vector& array, size_t p, size_t q);
    size
};


#endif //LISTA3_QUICKSORTALGORITHM_HPP

#include "QuickSortAlgorithm.hpp"