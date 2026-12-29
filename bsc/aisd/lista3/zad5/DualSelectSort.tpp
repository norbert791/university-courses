
#include "DualSelectSort.hpp"


template<typename T>
void DualSelectSort<T>::sort(std::vector<T>& array, size_t p, size_t q) {
    if (q <= p) {
        return;
    }
    
    auto pivot1 = this->partition(array, p, q);
    if (pivot1 > 0) {
        sort(array, p, pivot1 - 1);
        this->keyMoment(array);
    }
    if (pivot1 < q) {
        auto pivot2 = this->partition(array, pivot1 + 1, q);
        this->keyMoment(array);
        sort(array, pivot1 + 1, pivot2 - 1);
        sort(array, pivot2 + 1, q);
    } 
}

template<typename T>
void DualSelectSort<T>::sort(std::vector<T>& array) {
    this->activated =(array.size() <= 50);
    sort(array, 0, array.size() - 1);
    this->swaps += this->selection.getSwaps();
    this->comparisons += this->selection.getComparisons();
}