#pragma once
#include <iostream>
#include <vector>

template<typename T>
class SortingAlgorithm {
    public:
        virtual void sort(const int& n, T* array) = 0;
        virtual ~SortingAlgorithm() {}
};

template<typename T>
class SortingAlgorithmExperiment : public SortingAlgorithm<T> {
    public:
        int getNumberOfComparisons () {return numberOfComparisons;}
        int getNumberOfReplacements () {return numberOfReplacements;}
    protected:
        int numberOfReplacements = 0;       
        virtual void replace(T &target, T &replacement) = 0;
        virtual void keyMoment(int n , T* array);
        virtual int compare(const T &leftside, const T &rightside);
        int numberOfComparisons = 0;
        std::vector<T> computeMedians(T* array, size_t p, size_t q);
        const size_t bucketSize = 5;
};

template<typename T>
class QuickSortAlgorithm : public SortingAlgorithmExperiment<T> {
    public:
        void sort(const int& n, T* array);
    protected:
        void replace(T &target, T &replacement);
    private:
        size_t partition(T* array, int p, int q);
        void quickSortStep(T* array, int p, int q);
        int n = 0;
};

template<typename T>
class DualPivotQuickSortAlgorithm : public SortingAlgorithmExperiment<T> {
    public:
        void sort(const int& n, T* array);
    protected:
        void replace(T &target, T &replacement);
    private:
        int partition(T* array, int p, int q, int* t);
        void sortStep(T* array, int p, int q);
        int n = 0;
};

#include "sortingClasses.tpp"
