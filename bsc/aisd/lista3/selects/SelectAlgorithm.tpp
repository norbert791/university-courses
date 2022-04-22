#include "SelectAlgorithm.hpp"

template<typename T, size_t S>
size_t SelectAlgorithm<T, S>::partition(std::array<T, S>& array, size_t p, size_t q) {
    T pivot = array[q];
    size_t i = p - 1;
    for (size_t j = p; j < q; j++) {
        if (this->compareElements(array[j], pivot) < 1) {//array[j] <= pivot
           this->replace(array[++i], array[j]); //std::swap<T>(array[++i], array[j]);     
        }
    }
    this->replace(array[++i], array[q]); //std::swap<T>(array[++i], array[q]);
    
    return i;
}

