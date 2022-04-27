//
// Created by norbert on 24.04.22.
//
#include <limits>
#include <random>
#include <fstream>
#include "../selects/DeterministicSelect.hpp"
#include "../selects/RandomizedSelect.hpp"

constexpr int limit = std::numeric_limits<int>::max();

std::vector<int> randomVector(size_t size, std::mt19937& generator) {
    std::uniform_int_distribution<int> uniform(0, limit);
    std::vector<int> result(size, 0);
    for (size_t i = 0; i < size; i++) {
        result[i] = uniform(generator);
    }
    return result;
}

int main(int argc, char** argv) {
    constexpr size_t repeats = 100;
    std::random_device rd;
    std::mt19937 mt(rd());

    RandomizedSelect<int> rSelect;
    DeterministicSelect<int> dSelect;
    std::ofstream file("dumps/zad2Dump.csv");
    if (file.bad()) {
        std::cerr<<"Io issue"<<std::endl;
        return 1;
    }
    file<<"Size,Random comparisons,Random swaps,Deterministic comparisons,Deterministic swaps"<<std::endl;
    for(size_t i = 100; i <= 10'000; i += 100) {
        for (size_t j = 0; j < repeats; j ++) {
            for (size_t k = 0; k < i; k+= i/4){
                auto temp = randomVector(i, mt);
                auto copy = temp;
                if (rSelect.select(temp, j) != dSelect.select(copy, j)) {
                    std::cerr<<"Mismatch"<<std::endl;
                    file.close();
                    return 1;
                }
            }
        }
        file<<i<<","<<rSelect.getComparisons() / repeats<<","<<rSelect.getSwaps() / repeats<<
        ","<<dSelect.getComparisons() / repeats<<","<<dSelect.getSwaps() / repeats<<std::endl;
        rSelect.clear();
        dSelect.clear();
    }
    file.close();
}