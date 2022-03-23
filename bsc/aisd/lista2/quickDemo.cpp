#include "sortingClasses.h"
#include "myFunctions.h"
#include <iostream>
#include <string>

using namespace std;

int main() {
    int size;
    int* array;
    string temp;
    try {
        SortingAlgorithmExperiment<int>* sort = new QuickSortAlgorithm<int>();
        cin>>temp;
        size = stoi(temp);
        array = new int[size];
        for (int i = 0; i < size; i++) {
            cin>>temp;
            array[i] = stoi(temp);
        }
        if (size < 50) {
            printArray<int>(size, array);
            sort->sort(size, array);
            printArray<int>(size, array);
            
        }
        else {
            sort->sort(size, array);
            cout<<"Liczba porownan kluczy: "<<sort->getNumberOfComparisons()<<endl;
            cout<<"Liczba podstawien kluczy: "<<sort->getNumberOfReplacements()<<endl;
        }
        if ([] (int k, int* temp) -> bool {
                for (int i = 0; i < k - 1; i++) {
                    if(temp[i] > temp[i + 1]) {
                        return false;
                    }
                }
                return true;
            }(size, array)) {
                cout<<"Sorted correctly"<<endl;
            }
            else {
                cout<<"Sorted incorrectly"<<endl;
            }
        delete sort;
    } catch(exception &e) {
        cerr<<"Exception occurred"<<endl;
        cout<<e.what()<<endl;
    }
}