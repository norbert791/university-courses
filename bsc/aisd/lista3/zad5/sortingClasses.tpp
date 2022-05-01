#include <iostream>
#include <string>
#include <exception>
#include <vector>
#include "sortingClasses.h"

template<typename T>
int SortingAlgorithmExperiment<T>::compare(const T &leftside, const T &rightside) {
    numberOfComparisons++;
    if (leftside < rightside) {return -1;}
    if (leftside == rightside) {return 0;}
    else {return 1;}
}

template<typename T>
void SortingAlgorithmExperiment<T>::keyMoment(int n , T* array) {
    if (n < 50) {
        for (int i = 0; i < n; i++) {
            std::cout<<array[i]<<" ";
        }
        std::cout<<std::endl;
    } 
}

template<typename T>
std::vector<T> SortingAlgorithmExperiment<T>::computeMedians(T* array, size_t p, size_t q) {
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
void QuickSortAlgorithm<T>::quickSortStep(T* array, int p, int q) {
    if(q <= p || p < 0) {
        return;
    }

    int i = this->partition(array, p, q);
    this->keyMoment(this->n, array);
    quickSortStep(array, p, i - 1);
    quickSortStep(array, i + 1, q);
}

template<typename T>
size_t QuickSortAlgorithm<T>::partition(T* array, int p, int q) {
    int pivot = array[q];
    int i = p - 1;

    for (int j = p; j < q; j++) {
        if (this->compare(array[j], pivot) < 1) {//array[j] <= pivot
            replace(array[++i], array[j]); //std::swap<T>(array[++i], array[j]);
        }
    }
    replace(array[++i], array[q]); //std::swap<T>(array[++i], array[q]);
    return i;
}

template<typename T>
void QuickSortAlgorithm<T>::sort(const int &n, T* array) {
    this->n = n;
    quickSortStep(array, 0, n - 1);
}

template<typename T>
void QuickSortAlgorithm<T>::replace(T &target, T &replacement) {
    this->numberOfReplacements += 2;
    std::swap(target, replacement);
}

template<typename T>
void DualPivotQuickSortAlgorithm<T>::replace(T &target, T &replacement) {
    this->numberOfReplacements += 2;
    std::swap(target, replacement);
}

template<typename T>
int DualPivotQuickSortAlgorithm<T>::partition(T* array, int p, int q, int* t) {
    int l = 0;
    int s = 0;
    if (this->compare(array[p], array[q]) == 1) {//array[p] > array[q]
        this->replace(array[p], array[q]);
    }
    int i = p + 1, j = q - 1, k = p + 1; 
    T pivot1 = array[p], pivot2 = array[q];
    while (k <= j) {
        if (l > s) {
            if (this->compare(array[k], pivot2) > -1) {//array[k] >= pivot2
                l++;
                while (this->compare(array[j], pivot2) == 1 && k < j) {//array[j] > pivot2
                    j--;
                }
                this->replace(array[k], array[j--]);
                if (array[k] < pivot1) {
                    this->replace(array[k], array[i++]);
                }
            }
            else if (array[k] < pivot1) {
                s++;
                this->replace(array[k], array[i++]);
            }            
        }
        else {
            if (array[k] < pivot1) {
                s++;
                this->replace(array[k], array[i++]);
            }
            else if (array[k] >= pivot2) {
                l++;
                while (array[j] > pivot2 && k < j) {
                    j--;
                }
                this->replace(array[k], array[j--]);
                if (array[k] < pivot1) {
                    this->replace(array[k], array[i++]);
                }
            }
        }   
        k++;
    }
    i--;
    j++;
    this->replace(array[p], array[i]);
    this->replace(array[q], array[j]);
    *t = i;
    this->keyMoment(this->n, array);
    return j;
}

template<typename T>
void DualPivotQuickSortAlgorithm<T>::sortStep(T* array, int p, int q) {
    if (p < q) {
        int t1, t2;
        t2 = partition(array, p, q, &t1);
        sortStep(array, p, t1 - 1);
        sortStep(array, t1 + 1, t2 - 1);
        sortStep(array, t2 + 1, q);
    }
}

template<typename T>
void DualPivotQuickSortAlgorithm<T>::sort(const int &n, T* array) {
    this-> n = n;
    sortStep(array, 0, n - 1);
}
