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
    virtual void clear();
protected:
    virtual size_t partition(std::vector<T>& input, size_t p, size_t q);
    void keyMoment(const std::vector<T>& input) const;
    bool activated = true;
    DeterministicSelect<T> selection;
private:
    size_t dividing(std::vector<T>& input, size_t p, size_t q);
    std::vector<T> computeMedians(std::vector<T>& array, size_t p, size_t q);
    size_t bucketSize = 5;
    size_t myfind(const std::vector<T>& array, T value, size_t p, size_t q);
    void insertionSort(std::vector<T>& array, size_t p, size_t q);

};

#include "PartitionSorting.tpp"
#endif //LISTA3_PARTITIONSORTING_HPP
