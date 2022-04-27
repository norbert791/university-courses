#include <array>
#include <iostream>
#include "selects/Algorithm.hpp"
#include "selects/RandomizedSelect.hpp"
#include "selects/SelectAlgorithm.hpp"
#include "selects/RandomizedSelect.hpp"
#include "selects/DeterministicSelect.hpp"

int main() {
    std::vector<int> temp = {11, 15, 16, 18, 18, 0, 0, 9, 18, 19 };

    std::vector<int> temp2 = temp;
    DeterministicSelect<int> algorithm;
    algorithm.setBucketSize(9);
    std::cout<<algorithm.select(temp, 6)<<std::endl;

}