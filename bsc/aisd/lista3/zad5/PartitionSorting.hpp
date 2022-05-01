//
// Created by norbert on 01.05.22.
//
#pragma once

#ifndef LISTA3_PARTITIONSORTING_HPP
#define LISTA3_PARTITIONSORTING_HPP

#include <vector>
#include <random>
#include <chrono>
#include "../selects/Algorithm.hpp"
#include "../selects/DeterministicSelect.hpp"

template<typename T>
class PartitionSorting : public Algorithm<T>{
public:
    virtual void sort(std::vector<T>& array) = 0;
protected:
    virtual size_t partition(std::vector<T>& input, size_t p, size_t q);
    void keyMoment(const std::vector<T>& input) const;
    bool activated = true;
private:
    std::vector<T> computeMedians(std::vector<T>& array);
    size_t partitionPrivate(std::vector<T>& array, size_t p, size_t q);
    T select(std::vector<T>& array, size_t p, size_t q, size_t stat);
    size_t bucketSize = 5;
    void insertionSort(std::vector<T>& array, size_t p, size_t q);
};

#include "PartitionSorting.tpp"
#endif //LISTA3_PARTITIONSORTING_HPP
