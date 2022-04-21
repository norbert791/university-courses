#include "SelectAlgorithm.hpp"

template<typename T, size_t S>
size_t SelectAlgorithm<T, S>::partition(const std::array<T, S>& array, size_t p, size_t q) {
    T pivot = array[q];
    size_t i = p - 1;
    for (size_t j = p; j < q; j++) {
        if (this->compare(array[j], pivot) < 1) {//array[j] <= pivot
           replace(array[++i], array[j]); //std::swap<T>(array[++i], array[j]);     
        }
    }
    replace(array[++i], array[q]); //std::swap<T>(array[++i], array[q]);
    this->keyMoment(this->n, array);
    quickSortStep(array, p, i - 1);
    quickSortStep(array, i + 1, q);
}

