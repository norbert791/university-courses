#include "RandomizedSelect.hpp"

template<typename T, size_t S>
T RandomizedSelect<T, S>::select(std::array<T, S>& array, size_t p, size_t q, size_t stat) {
    if (p == q) {
        return array[p];
    }
    size_t r = generator(std::uniform_int_distribution<size_t>(p, q + 1));
    replace(array[r], array[q]);
    r = partition(array, r, q);
    size_t k = r - p + 1;
    if (compare(stat, k) == 0) {
        return array[r];
    }
    else if (compare(stat, k) < 0) {
        return select(array, p, r - 1, stat);
    }
    else {
        return select(array, r + 1, q, stat - k);
    }
}

template<typename T, size_t S>
T RandomizedSelect<T, S>::select(const std::array<T, S>& array, size_t stat){
    auto temp = std::copy(array);
    return select(temp, 0, S - 1, stat);
}