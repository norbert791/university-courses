#pragma once

#include <iostream>

template<typename T>
class Algorithm {
    public:
        size_t getSwaps() const;
        size_t getComparisons() const;
    protected:
        size_t comparisons = 0;
        size_t swaps = 0;
        virtual void replace(T& element1, T& element2);
        virtual int compare(const T& element1, const T& element2);
};