#include "Algorithm.hpp"

template<typename T>
size_t Algorithm<T>::getSwaps() const {
    return this->swaps;
}

template<typename T>
size_t Algorithm<T>::getComparisons() const {
    return this->comparisons;
}

template<typename T>
int Algorithm<T>::compare(const T& element1, const T& element2) {
    comparisons++;
    return element1 - element2;
}

template<typename T>
void Algorithm<T>::replace(T& element1,  T& element2) {
    std::swap(element1, element2);
    swaps += 2;
}