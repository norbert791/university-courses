//
// Created by norbert on 27.04.22.
//
#include <iostream>
#include <vector>
#include <random>
#include <algorithm>
#include <fstream>
#include "BinarySearch.hpp"

std::vector<int> randomSortedVector(size_t size, std::mt19937& generator) {
    std::uniform_int_distribution<int> uniform(0, size);

    std::vector<int> result(size, 0);
    for (size_t i = 0; i < size; i++) {
        result[i] = uniform(generator);
    }
    std::sort(results);
    return result;
}

int main() {
    constexpr size_t repeats = 40;
    std::random_device rd;
    std::mt19937 mt(rd());
    ofstream output("zad4Dump.csv");

    output<<"Left, mid, right, Out of array, random"<<std::endl;
    BinarySearch<int> algorithm;
    std::cout<<algorithm.find(temp, 5)<<std::endl;

    for (size_t n = 1000; n <= 100'000; n += 1000) {
        for (size_t j = 0; j < repeats; j++) {
            auto temp = randomSortedVector(n, mt);
            algorithm.find(temp, temp[n / 10]);
            algorithm.find(temp, temp[n / 2]);
            algorithm.find(temp, temp[(n / 9) * 10]);
            algorithm.find(temp, n + 1);
            std::uniform_int_distribution<int> uniform(0, size);
            algorithm.
        }

    }

    return 0;
}