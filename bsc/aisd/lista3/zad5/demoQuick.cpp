//
// Created by norbert on 29.04.22.
//

#include <iostream>
#include <vector>
#include <algorithm>
#include "QuickSortSelect.hpp"

int main() {

    size_t size = 0;
    int searched = 0;
    /*std::cin>>size;
    std::vector<int> temp(size);

    for (size_t i = 0; i < size; i++) {
        std::cin>>temp[i];
        std::cout<<temp[i]<<" ";
    }

    std::cout<<std::endl;
    std::cin>>searched;*/
    std::vector<int> temp = {1,32,0,5,17,8, 100, 3};
    QuickSortSelect<int> quick;
    quick.sort(temp);
    bool s = std::is_sorted(temp.begin(), temp.end());
    std::cout<<"Sorted? "<<(s ? "Yes" : "No")<<std::endl;
    return 0;
}