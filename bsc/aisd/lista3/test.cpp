#include <array>
#include <iostream>
#include "selects/Algorithm.hpp"
#include "selects/RandomizedSelect.hpp"
#include "selects/SelectAlgorithm.hpp"
#include "selects/RandomizedSelect.hpp"

int main() {
    std::array<int, 5> temp({1,5,2,0,4}); //0,1,2,4,5
    RandomizedSelect<int, 5> algorithm;

    std::cout<<algorithm.select(temp, 5)<<std::endl;

}