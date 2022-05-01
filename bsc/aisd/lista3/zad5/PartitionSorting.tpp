//
// Created by norbert on 01.05.22.
//

#include "PartitionSorting.hpp"

template<typename T>
size_t PartitionSorting<T>::partition(std::vector<T>& array, size_t p, size_t q) {
    
    std::vector<T> temp = computeMedians(array);
    
    T median = select(temp, 0, temp.size() - 1, temp.size() / 2);
    size_t index = temp.size() / 2;

    this->replace(array[index], array[array.size() - 1]);
    auto k = this->partitionPrivate(array, 0, array.size() - 1);

    size_t pivot = array[q];
    size_t i = p - 1;
    
    for (size_t j = p; j < q; j++) {
        if (this->compare(array[j], pivot) < 1) {//array[j] <= pivot
            replace(array[++i], array[j]); //std::swap<T>(array[++i], array[j]);
        }
    }
    replace(array[++i], array[q]); //std::swap<T>(array[++i], array[q]);
    return i;
}

template<typename T>
void PartitionSorting<T>::keyMoment(const std::vector<T>& array) const {
    if (activated && array.size() <= 50) {
        for (auto el : array) {
            std::cout<<el<<" ";
        }
        std::cout<<std::endl;
    }
}

template<typename T>
std::vector<T> PartitionSorting<T>::computeMedians(std::vector<T>& array) {
    std::vector<T> result;
    size_t i = 0;

    for (i = 0; i + bucketSize <= array.size(); i += bucketSize) {
        insertionSort(array, i, i + bucketSize);
        result.push_back(array[i / 2 + bucketSize / 2]);
    }
    if (i != array.size()) {
        i -= bucketSize;
        insertionSort(array, i, array.size());
        result.push_back(array[(array.size() - i) / 2]);
    }
    return result;
}

template<typename T>
size_t PartitionSorting<T>::partitionPrivate(std::vector<T>& array, size_t p, size_t q) {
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

template<typename T>
T PartitionSorting<T>::select(std::vector<T>& array, size_t p, size_t q, size_t stat) {
    if (p == q) {
        return array[p];
    }
    size_t pivotIndex = this->partition(array, p, q);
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
void PartitionSorting<T>::insertionSort(std::vector<T>& array, size_t p, size_t q) {
    for (size_t i = p + 1; i < q; i++) {
        auto key = array[i];
        size_t j = i - 1;
        while (this->compare(j, p) > -1 && this->compareElements(array[j], key) > 0) // j >= p && array[j] > key
        {
            array[j + 1] = array[j];
            j = j - 1;
            this->swaps++;
        }
        this->swaps++;
        array[j + 1] = key;
    }
}