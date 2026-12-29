//
// Created by norbert on 01.05.22.
//

#include "QuickSortSelect.hpp"

template<typename T>
void QuickSortSelect<T>::sort(std::vector<T>& input) {
    this->activated = (input.size() <= 50);
    sort(input, 0, input.size() - 1);
    this->swaps += this->selection.getSwaps();
    this->comparisons += this->selection.getComparisons();
}

template<typename T>
void QuickSortSelect<T>::sort(std::vector<T>& array, size_t p, size_t q) {
    if(q <= p || p < 0) {
        return;
    }

    size_t i = this->partition(array, p, q);
    this->keyMoment(array);
    //std::cout<<"p: "<<p<<" q: "<<q<<" i: "<<i<<std::endl;
    if (i > 0) {
        sort(array, p, i - 1);
    }
    sort(array, i + 1, q);
}

