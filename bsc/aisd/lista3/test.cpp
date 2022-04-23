#include <array>
#include <iostream>
#include "selects/Algorithm.hpp"
#include "selects/RandomizedSelect.hpp"
#include "selects/SelectAlgorithm.hpp"
#include "selects/RandomizedSelect.hpp"
#include "selects/DeterministicSelect.hpp"

int main() {
    const std::vector<int> temp = {1,5,2,0,4}; //0,1,2,4,5

    std::vector<int> temp2 = temp;
    DeterministicSelect<int> algorithm;

    std::cout<<algorithm.select(temp, 4)<<std::endl;

}