#include "RandomizedSelect.hpp"

template<typename T, size_t S>
T RandomizedSelect<T, S>::select(std::array<T, S>& array, size_t p, size_t q, size_t stat) {
    if (p == q) {
        return array[p];
    }
    //Randomly picking pivot and moving it at the end of the array
    auto rng = std::uniform_int_distribution<size_t>(p, q + 1);
    size_t r = rng(generator);
    this->replace(array[r], array[q]);
    r = this->partition(array, r, q);
    size_t k = r - p + 1;
    
    if (this->compare(stat, k) == 0) {
        return array[r];
    }
    else if (this->compare(stat, k) < 0) {
        return this->select(array, p, r - 1, stat);
    }
    else {
        return this->select(array, r + 1, q, stat - k);
    }
}

template<typename T, size_t S>
T RandomizedSelect<T, S>::select(const std::array<T, S>& array, size_t stat){
    std::array<T, S> temp;
    std::copy(array.begin(), array.end(), temp.begin());
    return select(temp, 0, S - 1, stat);
}