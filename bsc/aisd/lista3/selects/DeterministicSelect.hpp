#pragma once
#include <vector>
#include "SelectAlgorithm.hpp"

template<typename T>
class DeterministicSelect : public SelectAlgorithm<T> {
    public:
        virtual T select(const std::vector<T>& array, size_t stat) override final;
        void setBucketSize(size_t size);
    private:
        std::vector<T> computeMedians(std::vector<T>& array);
        T select(std::vector<T>& array, size_t p, size_t q, size_t stat);
        size_t bucketSize = 5;
        void insertionSort(std::vector<T>& array, size_t p, size_t q);
};

#include "DeterministicSelect.tpp"