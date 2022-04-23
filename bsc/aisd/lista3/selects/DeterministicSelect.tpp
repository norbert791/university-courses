#include "DeterministicSelect.hpp"
#include <algorithm>

template<typename T>
std::vector<T> DeterministicSelect<T>::computeMedians(std::vector<T>& array) {
    std::vector<T> result;
    size_t i = 0;

    for (i = 0; i + bucketSize <= array.size(); i += bucketSize) {
        insertionSort(array, i, i + bucketSize);
        result.push_back(array[i / 2 + bucketSize / 2]);
    }
    if (i != array.size()) {
        insertionSort(array, i, i + bucketSize);
        result.push_back(array[(array.size() - i) / 2]);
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
T DeterministicSelect<T>::select(const std::vector<T>& array, size_t stat) {
    std::vector<T> result;
    for (auto it : array) {
        result.push_back(it);
    }
    std::vector<T> temp = computeMedians(result);
    T median = select(temp, 0, temp.size() - 1, temp.size() / 2);
    auto index = std::find(result.begin(), result.end(), median) - result.begin();

    this->replace(result[index], result[result.size() - 1]);
    auto k = this->partition(result, 0, result.size() - 1);
    if (this->compare(stat, k) == 0) {
        return median;
    }
    else if (this->compare(stat, k) < 0) {
        return select(result, 0, index - 1, stat);
    }
    else {
        return select(result, index + 1, result.size() - 1, stat - k - 1);
    }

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