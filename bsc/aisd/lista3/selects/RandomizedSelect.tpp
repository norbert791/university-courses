#include "RandomizedSelect.hpp"

template<typename T>
T RandomizedSelect<T>::select(std::vector<T>& array, size_t p, size_t q, size_t stat) {
    if (p == q) {
        return array[p];
    }
    //Randomly picking pivot and moving it at the end of the array
    auto rng = std::uniform_int_distribution<size_t>(p, q);
    size_t pivotIndex = rng(generator);
    this->replace(array[pivotIndex], array[q]);
    pivotIndex = this->partition(array, p, q);
    size_t k = pivotIndex - p;
    
    this->keyMoment(array);
    
    if (this->compare(stat, k) == 0) {
        return array[pivotIndex];
    }
    else if (this->compare(stat, k) < 0) {
        return this->select(array, p, pivotIndex - 1, stat);
    }
    else {
        return this->select(array, pivotIndex + 1, q, stat - k - 1);
    }
}

template<typename T>
T RandomizedSelect<T>::select(const std::vector<T>& array, size_t stat){
    std::vector<T> temp = array;
    return select(temp, 0, array.size() - 1, stat);
}