#include "sortingClasses.h"
#include<iostream>
#include<exception>

using namespace std;

int main (int N, char** args) {
    try {
        SortingAlgorithmExperiment<int>* temp;
        if (N < 2) {
        cerr<<"Za malo argumentow"<<endl;
        return 1;
        }
        else if (args[1][0] == '-') {
            switch (args[1][1]) {
                case 'h':
                    temp = new HybridMergeSortAlgorithm<int>(10); 
                    break;
                case 'i':
                    temp = new InsertionSortAlgorithm<int>();
                    break;
                case 'm':
                    temp = new MergeSortAlgorithm<int>();
                    break;
                case 'q':
                    temp = new QuickSortAlgorithm<int>();
                    break;
                case 'd':
                    temp = new DualPivotQuickSortAlgorithm<int>();
                    break;
                default:
                    cerr<<"Incorrect specifier: -h -> hybrid sort \n -i -> insertionSort + " 
                    "\n -m -> mergeSort \n -q -> quickSort \n -d -> dualPivot"<<endl;
                    return 1;
            }
            Demo* demo = new Demo(temp);
            demo->startExperiment();
            delete demo;
            temp = nullptr;
            demo = nullptr;
        }
        else {
            cerr<<"Incorrect specifier: -h -> hybrid sort \n -i -> insertionSort + " 
                    "\n -m -> mergeSort \n -q -> quickSort \n -d -> dualPivot"<<endl;
        }
    }
    catch (const exception &e) {
        cerr<<e.what()<<endl;
    }
}