//
// Created by norbert on 24.04.22.
//

#include "../selects/RandomizedSelect.hpp"
#include "../selects/DeterministicSelect.hpp"
#include <iostream>
#include <vector>
#include <memory>
#include <cstring>

void printVector(std::vector<int> input) {
    for (auto i : input) {
        std::cout<<i<<" ";
    }
    std::cout<<std::endl;
}

int main(int argc, char** argv) {
    if (argc < 2 || strlen(argv[1]) < 2) {
        std::cerr<<"Not enough data"<<std::endl;
        return 1;
    }
    char program = argv[1][1];
    std::unique_ptr<SelectAlgorithm<int>> algorithm = nullptr;
    switch (program) {
        case 'd':
            algorithm = std::make_unique<DeterministicSelect<int>>();
            break;
        case 'r':
            algorithm = std::make_unique<RandomizedSelect<int>>();
            break;
        default:
            std::cerr<<"Not enough data"<<std::endl;
            return 1;
    }
    int length = 0;
    int pos = 0;
    std::cin>>length;
    std::cin>>pos;
    std::vector<int> input(length, 0);

    for (int i = 0; i < length; i++) {
        int temp;
        std::cin>>temp;
        input[i] = temp;
    }
    auto copy = input;
    auto result =  algorithm->select(input, pos - 1);
   if (input.size() <= 50) {
       std::cout<<"Initial array: ";
       printVector(copy);
       std::cout<<"Final array: ";
       printVector(input);
       std::cout<<pos<<"-th stat: "<<result<<std::endl;
       std::sort(input.begin(), input.end());
       std::cout<<"Sorted array: "<<std::endl;
       printVector(input);
       std::cout<<"Is correct?: "<<(result == input[pos - 1] ? "Yes" : "No")<<std::endl;
   }
   std::cout<<"Number of comparisons: "<<algorithm->getComparisons()<<std::endl;
   std::cout<<"Number of swaps: "<<algorithm->getSwaps()<<std::endl;
}