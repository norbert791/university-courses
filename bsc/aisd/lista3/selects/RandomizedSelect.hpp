#pragma once

#include "SelectAlgorithm.hpp"
#include <random>
#include <limits>

template <typename T, size_t S>
class RandomizedSelect : public SelectAlgorithm<T, S> {
    public:
        T select(const std::array<T, S>& array, size_t stat) override final;
    private:
        T select(std::array<T, S>& array, size_t p, size_t q, size_t stat);
        std::mt19937_64 generator;
};

#include "RandomizedSelect.tpp"