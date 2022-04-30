//
// Created by norbert on 28.04.22.
//
#include <iostream>
#include <vector>
#include "BinarySearch.hpp"

int main() {

    size_t size = 0;
    int searched = 0;
    std::cin>>size;
    std::vector<int> temp(size, 0);

    for (size_t i = 0; i < size; i++) {
        std::cin>>temp[i];
        std::cout<<temp[i]<<" ";
        size--;
    }

    std::cout<<std::endl;
    std::cin>>searched;
    std::cout<<"Searched: "<<searched<<std::endl;
    BinarySearch<int> search;
    std::cout<<(search.find(temp, searched))<<std::endl;
    return 0;
}