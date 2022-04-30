//
// Created by norbert on 29.04.22.
//

#include <iostream>
#include <vector>
#include <algorithm>
#include "sortingClasses.h"

int main() {

    size_t size = 0;
    int searched = 0;
    std::cin>>size;
    int* temp = new int[size];

    for (size_t i = 0; i < size; i++) {
        std::cin>>temp[i];
        std::cout<<temp[i]<<" ";
        size--;
    }

    std::cout<<std::endl;
    std::cin>>searched;
    QuickSortAlgorithm<int> quick;
    quick.sort(size, temp);
    bool s = std::is_sorted(temp, temp + size - 1);
    std::cout<<"Sorted? "<<(s ? "Yes" : "No")<<std::endl;
    delete[] temp;
    return 0;
}