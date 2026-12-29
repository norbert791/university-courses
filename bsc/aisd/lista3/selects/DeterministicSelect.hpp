#pragma once
#include <vector>
#include "SelectAlgorithm.hpp"

template<typename T>
class DeterministicSelect : public SelectAlgorithm<T> {
    public:
        virtual T select(std::vector<T>& array, size_t stat) override final;
        void setBucketSize(size_t size);
    protected:
        void keyMoment(const std::vector<T>& array) const override final;
    private:
        std::vector<T> computeMedians(std::vector<T>& array, size_t p, size_t q);
        T select(std::vector<T>& array, size_t p, size_t q, size_t stat);
        size_t bucketSize = 5;
        void insertionSort(std::vector<T>& array, size_t p, size_t q);
        bool activated = true;
        size_t myFind(std::vector<T> array, T element);
};

#include "DeterministicSelect.tpp"