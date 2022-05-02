#include<iostream>
#include<string>
#include<exception>
#include "sortingClasses.h"
#include "myFunctions.h"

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
void SortingAlgorithmExperiment<T>::clear() {
    this->numberOfComparisons = 0;
    this->numberOfReplacements = 0;
}

template<typename T>
void MergeSortAlgorithm<T>::insertionStep(T* resultArray, T* sourceArray, const int& firstIndex, const int& lastIndex) {
    if (lastIndex - firstIndex == 1) {
        return;
    }
    else {
        int mid = (firstIndex + lastIndex) / 2;
        insertionStep(sourceArray, resultArray, firstIndex, mid);
        insertionStep(sourceArray, resultArray, mid, lastIndex);
        //Merge
        int i = firstIndex;
        int j = mid;
        int t = firstIndex;
        while (i < mid && j < lastIndex) {
            if(this->compare(sourceArray[i], sourceArray[j]) == -1) { //sourceArray[i] < sourceArray[j]
                replace(resultArray[t++], sourceArray[i++]);
            }
            else {
                replace(resultArray[t++], sourceArray[j++]);;
            }
        }
        while (i < mid) {
            replace(resultArray[t++], sourceArray[i++]);
        }
        while(j < lastIndex) {
            replace(resultArray[t++], sourceArray[j++]);
        }
        this->keyMoment(this->n, resultArray);
    }
}

template<typename T>
void MergeSortAlgorithm<T>::sort(const int& n, T* array) {
    this->n = n;
    T* temp = new T[n];
    for (int i = 0; i < n; i++) {
        temp[i] = array[i];
    }
    insertionStep(array, temp, 0, n);
    delete[] temp;
}

template<typename T>
void MergeSortAlgorithm<T>::replace(T &target, T &replacement) {
    this->numberOfReplacements++;
    target = replacement;
}

template<typename T>
void InsertionSortAlgorithm<T>::sort(const int& n, T* array) {
    T temp;
    int j;
    for (int i = 1; i < n; i++ ) {
        replace(temp, array[i]);
        j = i - 1;
        while (j >= 0 && this->compare(array[j],temp) == 1) { //array[j] > temp
            replace(array[j+1], array[j]);
            j--;
        }
        replace(array[j+1], temp);
        this->keyMoment(n, array);
    }
}

template<typename T>
void InsertionSortAlgorithm<T>::replace(T& target, T& replacement) {
    this->numberOfReplacements++;
    target = replacement;
}

template<typename T>
void QuickSortAlgorithm<T>::quickSortStep(T* array, int p, int q) {
    if(q <= p || p < 0) {
        return;
    }
    int pivot = array[q];
    int i = p - 1;
    for (int j = p; j < q; j++) {
        if (this->compare(array[j], pivot) < 1) {//array[j] <= pivot
           replace(array[++i], array[j]); //std::swap<T>(array[++i], array[j]);     
        }
    }
    replace(array[++i], array[q]); //std::swap<T>(array[++i], array[q]);
    this->keyMoment(this->n, array);
    quickSortStep(array, p, i - 1);
    quickSortStep(array, i + 1, q);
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

template<typename T>
HybridMergeSortAlgorithm<T>::HybridMergeSortAlgorithm(int treshhold) {
    this->treshhold = treshhold;
    this->supportingAlgorithm = new InsertionSortAlgorithmForHybrid<T>();
}

template<typename T>
HybridMergeSortAlgorithm<T>::~HybridMergeSortAlgorithm() {
    delete supportingAlgorithm;
}

template<typename T>
void HybridMergeSortAlgorithm<T>::sort(const int &n, T* array) {
    this->n = n;
    T* temp = new T[n];
    for (int i = 0; i < n; i++) {
        temp[i] = array[i];
    }
    insertionStep(array, temp, 0, n);
    this->numberOfComparisons += supportingAlgorithm->getNumberOfComparisons();
    this->numberOfReplacements += supportingAlgorithm->getNumberOfReplacements();
    delete[] temp;
}

template<typename T>
void HybridMergeSortAlgorithm<T>::insertionStep(T* resultArray, T* sourceArray, const int& firstIndex, const int& lastIndex) {
    if (lastIndex - firstIndex < this->treshhold) {
        this->supportingAlgorithm->sort(lastIndex - firstIndex, resultArray + firstIndex);
        return;
    }
    else {
        int mid = (firstIndex + lastIndex) / 2;
        insertionStep(sourceArray, resultArray, firstIndex, mid);
        insertionStep(sourceArray, resultArray, mid, lastIndex);
        //Merge
        int i = firstIndex;
        int j = mid;
        int t = firstIndex;
        while (i < mid && j < lastIndex) {
            if(this->compare(sourceArray[i], sourceArray[j]) == -1) { //sourceArray[i] < sourceArray[j]
                this->replace(resultArray[t++], sourceArray[i++]);
            }
            else {
                this->replace(resultArray[t++], sourceArray[j++]);;
            }
        }
        while (i < mid) {
            this->replace(resultArray[t++], sourceArray[i++]);
        }
        while(j < lastIndex) {
            this->replace(resultArray[t++], sourceArray[j++]);
        }
        this->keyMoment(this->n, resultArray);
    }
}

void Demo::startDemonstration() {
    int size;
    int* array;
    std::string temp;
    try {
        SortingAlgorithmExperiment<int>* sort = this->algorithm;
        std::cin>>temp;
        size = stoi(temp);
        array = new int[size];
        for (int i = 0; i < size; i++) {
            std::cin>>temp;
            array[i] = stoi(temp);
        }
        if (size < 50) {
            printArray<int>(size, array);
            sort->sort(size, array);
            printArray<int>(size, array);
            
        }
        else {
            sort->sort(size, array);
            std::cout<<"Liczba porownan kluczy: "<<sort->getNumberOfComparisons()<<std::endl;
            std::cout<<"Liczba podstawien kluczy: "<<sort->getNumberOfReplacements()<<std::endl;
        }
        if ([] (int k, int* temp) -> bool {
                for (int i = 0; i < k - 1; i++) {
                    if(temp[i] > temp[i + 1]) {
                        return false;
                    }
                }
                return true;
            }(size, array)) {
                std::cout<<"Sorted correctly"<<std::endl;
            }
            else {
                std::cout<<"Sorted incorrectly"<<std::endl;
            }
        delete sort;
    } catch(std::exception &e) {
        std::cerr<<"Exception occurred"<<std::endl;
        std::cout<<e.what()<<std::endl;
    }
}


void Demo::startExperiment() {
    int size;
    int* array;
    std::string temp;
    try {
        SortingAlgorithmExperiment<int>* sort = this->algorithm;
        std::cin>>temp;
        size = stoi(temp);
        array = new int[size];
        for (int i = 0; i < size; i++) {
            std::cin>>temp;
            array[i] = stoi(temp);
        }
        if (size < 50) {
            printArray<int>(size, array);
            sort->sort(size, array);
            printArray<int>(size, array);
            
        }
        else {
            sort->sort(size, array);
            std::cout<<sort->getNumberOfComparisons()<<" "<<sort->getNumberOfReplacements()<<std::endl;
        }
    } catch(std::exception &e) {
        std::cerr<<"Exception occurred"<<std::endl;
        std::cout<<e.what()<<std::endl;
    }
}

Demo::Demo(SortingAlgorithmExperiment<int>* sortingAlgorithm) {
    this->algorithm = sortingAlgorithm;
}

Demo::~Demo() {
    delete algorithm;
}

template<typename T>
void HybridQuickSortAlgorithm<T>::quickSortStep(T* array, int p, int q) {
    if (p < 0 || q - p <= 0) {
        return;
    }
    else if(q - p <= this->treshhold) {
        this->supportingAlgorithm->sort(q - p, array + p);
        return;
    }
    int pivot = array[q];
    int i = p - 1;
    for (int j = p; j < q; j++) {
        if (this->compare(array[j], pivot) < 1) {//array[j] <= pivot
           this->replace(array[++i], array[j]); //std::swap<T>(array[++i], array[j]);     
        }
    }
    this->replace(array[++i], array[q]); //std::swap<T>(array[++i], array[q]);
    this->keyMoment(this->n, array);
    quickSortStep(array, p, i - 1);
    quickSortStep(array, i + 1, q);
}

template<typename T>
void HybridQuickSortAlgorithm<T>::sort(const int &n, T* array) {
    this->n = n;
    quickSortStep(array, 0, n - 1);
    this->numberOfComparisons += supportingAlgorithm->getNumberOfComparisons();
    this->numberOfReplacements += supportingAlgorithm->getNumberOfReplacements();
}

template<typename T>
HybridQuickSortAlgorithm<T>::HybridQuickSortAlgorithm(int treshhold) {
    this->treshhold = treshhold;
    this->supportingAlgorithm = new InsertionSortAlgorithmForHybrid<T>();
}

template<typename T>
HybridQuickSortAlgorithm<T>::~HybridQuickSortAlgorithm() {
    delete supportingAlgorithm;
}
