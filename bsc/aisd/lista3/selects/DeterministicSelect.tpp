#include "DeterministicSelect.hpp"
#include <algorithm>

template<typename T>
std::vector<T> DeterministicSelect<T>::computeMedians(std::vector<T>& array, size_t p, size_t q) {
    std::vector<T> result;
    size_t i = 0;

    for (i = p; i + bucketSize <= q + 1; i += bucketSize) {
        insertionSort(array, i, i + bucketSize);
        result.push_back(array[i + bucketSize / 2]);
    }
    if (i != q + 1) {
        if (i > q + 1) {
            i -= bucketSize;
        }
        insertionSort(array, i, q + 1);
        result.push_back(array[(q + i) / 2]);
    }
    return result;
}

template<typename T>
void DeterministicSelect<T>::setBucketSize(size_t size) {
    bucketSize = size;
}

template<typename T>
T DeterministicSelect<T>::select(std::vector<T>& array, size_t p, size_t q, size_t stat) {
    if (p == q) {
        return array[p];
    }

    std::vector<T> temp = computeMedians(array, p, q);
    T median = select(temp, 0, temp.size() - 1, temp.size() / 2);
    size_t index = myFind(array, median);

    this->replace(array[index], array[q]);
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
T DeterministicSelect<T>::select(std::vector<T>& array, size_t stat) {
    activated = (array.size() <= 50);
    return select(array, 0, array.size() - 1, stat);
}

template<typename T>
void DeterministicSelect<T>::insertionSort(std::vector<T>& array, size_t p, size_t q) {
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

template<typename T>
void DeterministicSelect<T>::keyMoment(const std::vector<T>& array) const {
    if (activated && array.size() <= 50) {
        for (auto el : array) {
            std::cout<<el<<" ";
        }
        std::cout<<std::endl;
    }
}

template<typename T>
size_t DeterministicSelect<T>::myFind(std::vector<T> array, T element) {
    for (size_t i = 0; i < array.size(); i++) {
        if (this->compareElements(element, array[i]) == 0) {
            return i;
        }
    }
    return 0;
}