#include <array>
#include <iostream>
#include "selects/Algorithm.hpp"
#include "selects/RandomizedSelect.hpp"
#include "selects/SelectAlgorithm.hpp"
#include "selects/RandomizedSelect.hpp"
#include "selects/DeterministicSelect.hpp"
#include "zad4/BinarySearch.hpp"

int main() {
    std::vector<int> temp = {1, 2, 3, 4, 5, 9, 10};
    BinarySearch<int> algorithm;
    std::cout<<algorithm.find(temp, 11)<<std::endl;
}