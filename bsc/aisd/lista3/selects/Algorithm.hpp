#pragma once

#include <iostream>

template<typename T>
class Algorithm {
    public:
        size_t getSwaps() const;
        size_t getComparisons() const;
        virtual void clear();
    protected:
        size_t comparisons = 0;
        size_t swaps = 0;
        virtual void replace(T& element1, T& element2);
        virtual int compareElements(const T& element1, const T& element2);
        virtual int compare(const size_t& element1, const size_t& element2);
        virtual ~Algorithm() = default;
};

#include "Algorithm.tpp"