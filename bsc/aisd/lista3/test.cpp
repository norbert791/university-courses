#include <array>
#include <iostream>
#include "selects/Algorithm.hpp"
#include "selects/RandomizedSelect.hpp"
#include "SelectAlgorithm.hpp"
#include "RandomizedSelect.hpp"

int main() {
    std::array<int, 5> temp({1,5,2,0,4});
    RandomizedSelect<int, 5> algorithm;

    std::cout<<algorithm.select( temp, 2);

}