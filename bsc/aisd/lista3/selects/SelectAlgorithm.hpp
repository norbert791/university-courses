#pragma once

#include "Algorithm.hpp"
#include <array>
#include <iostream>

template<typename T>
class SelectAlgorithm : public Algorithm<T> {
    public:
        virtual T select(std::vector<T>& array, size_t stat) = 0;
        virtual ~SelectAlgorithm() = default;
    protected:
        virtual size_t partition(std::vector<T>& array, size_t p, size_t q);
        virtual void keyMoment(const std::vector<T>& array) const;
};

#include "SelectAlgorithm.tpp"