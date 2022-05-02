//
// Created by norbert on 01.05.22.
//

#include "PartitionSorting.hpp"

template<typename T>
size_t PartitionSorting<T>::partition(std::vector<T>& array, size_t p, size_t q) {
    
    //std::cout<<p<<" "<<q<<std::endl;
    std::vector<T> temp = computeMedians(array, p, q);
    auto selected = selection.select(temp, temp.size() / 2);
    
    size_t piv = myfind(array, selected, p, q);
    this->replace(array[q], array[piv]);
      
    return dividing(array, p, q); 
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
std::vector<T> PartitionSorting<T>::computeMedians(std::vector<T>& array, size_t p, size_t q) {
    std::vector<T> result;
    size_t i = 0;
    //std::cout<<"medians: "<<p<<" "<<q<<std::endl;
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
size_t PartitionSorting<T>::myfind(const std::vector<T>& array, T value, size_t p, size_t q) {
      for (size_t i = p; i <= q; i++) {
        if (this->compareElements(value, array[i]) == 0) {
            return i;
        }
    }
    return 0;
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

template<typename T>
size_t PartitionSorting<T>::dividing(std::vector<T>& array, size_t p, size_t q) {
    int i = p - 1;
    for (size_t j = p; j < q; j++) {
        if (this->compareElements(array[j], array[q]) < 1) {//array[j] <= pivot
           this->replace(array[++i], array[j]); //std::swap<T>(array[++i], array[j]);     
        }
    }
    this->replace(array[++i], array[q]);
    return (size_t)i;
}

template<typename T>
void PartitionSorting<T>::clear() {
    this->swaps = 0;
    this->comparisons = 0;
    selection.clear();
}