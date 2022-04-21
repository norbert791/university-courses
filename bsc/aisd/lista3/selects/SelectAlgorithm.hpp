#pragma once

#include "Algorithm.hpp"
#include <array>

template<typename T, size_t S>
class SelectAlgorithm : public Algorithm<T> {
    public:
        virtual size_t select(const std::array<T, S>& array, size_t stat) = 0;
    protected:
        virtual size_t partition(const std::array<T, S>& array, size_t p, size_t q);
};