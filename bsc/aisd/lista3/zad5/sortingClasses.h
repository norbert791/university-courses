#pragma once
#include<iostream>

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
        virtual void clear();
    protected:
        int numberOfReplacements = 0;       
        virtual void replace(T &target, T &replacement) = 0;
        virtual void keyMoment(int n , T* array);
        virtual int compare(const T &leftside, const T &rightside);
        int numberOfComparisons = 0;
};

template<typename T>
class MergeSortAlgorithm : public SortingAlgorithmExperiment<T> {
    public:
        virtual void sort(const int& n, T* array);
    protected:
        virtual void replace(T &target, T &replacement);
    private: 
        void insertionStep(T* resultArray, T* sourceArray, const int& firstIndex, const int& lastIndex);
        int n = 0;
};

template<typename T>
class InsertionSortAlgorithm : public SortingAlgorithmExperiment<T> {
    public:
        void sort(const int& n, T* array);
    protected:
        void replace(T &target, T &replacement);
};

template<typename T>
class QuickSortAlgorithm : public SortingAlgorithmExperiment<T> {
    public:
        void sort(const int& n, T* array);
    protected:
        void replace(T &target, T &replacement);
    private: 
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

template<typename T> 
class HybridMergeSortAlgorithm : public MergeSortAlgorithm<T>{
    public:
        void sort(const int& n, T* array);
        HybridMergeSortAlgorithm(int treshHold);
        virtual ~HybridMergeSortAlgorithm();
    private:
        void insertionStep(T* resultArray, T* sourceArray, const int& firstIndex, const int& lastIndex);
        int n = 0;
        int treshhold;
        SortingAlgorithmExperiment<T>* supportingAlgorithm;
};

template<typename T>
class InsertionSortAlgorithmForHybrid : public InsertionSortAlgorithm<T> {
    void keyMoment(int n , T* array) {return;}
};

template<typename T>
class HybridQuickSortAlgorithm : public QuickSortAlgorithm<T> {
    public:
        void sort(const int& n, T* array);
        HybridQuickSortAlgorithm(int treshHold);
        virtual ~HybridQuickSortAlgorithm();
    private: 
        void quickSortStep(T* array, int p, int q);
        int treshhold;
        int n = 0;
        SortingAlgorithmExperiment<T>* supportingAlgorithm;
};

class Demo {
    public:
        Demo(SortingAlgorithmExperiment<int>* algorithm);
        void startExperiment();
        void startDemonstration();
        virtual ~Demo();
    private:
        SortingAlgorithmExperiment<int>* algorithm;
};


#include "sortingClasses.tpp"
