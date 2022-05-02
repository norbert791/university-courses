
#pragma once

#include "PartitionSorting.hpp"

template<typename T>
class DualSelectSort : public PartitionSorting<T> {
    public:
        void sort(std::vector<T>& array);
    private:
        void sort(std::vector<T>& array, size_t p, size_t q);

};

#include "DualSelectSort.tpp"