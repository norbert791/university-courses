#pragma once
#include <random>
#include <limits>
#include <chrono>
#include "SelectAlgorithm.hpp"

template <typename T>
class RandomizedSelect : public SelectAlgorithm<T> {
    public:
        T select(const std::vector<T>& array, size_t stat) override final;
    private:
        T select(std::vector<T>& array, size_t p, size_t q, size_t stat);
        std::mt19937_64 generator = std::mt19937_64(std::chrono::system_clock::now().time_since_epoch().count());
};

#include "RandomizedSelect.tpp"