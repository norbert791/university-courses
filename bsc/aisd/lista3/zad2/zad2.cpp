//
// Created by norbert on 24.04.22.
//
#include <limits>
#include <random>
#include <array>
#include <fstream>
#include "../selects/DeterministicSelect.hpp"
#include "../selects/RandomizedSelect.hpp"

constexpr int limit = std::numeric_limits<int>::max();

void saveToFile(const std::vector<int>& randComps, const std::vector<int>& randSwaps, 
                const std::vector<int>& determSwaps, const std::vector<int>& determComps, const char* filename) {
    
    std::ofstream file(filename);
    if (file.bad()) {
        std::cerr<<"Io issue"<<std::endl;
        return;
    }
    file<<"Size,Random comparisons,Random swaps,Deterministic comparisons,Deterministic swaps"<<std::endl;
    for (size_t i = 0; i < randComps.size(); i++) {
        file<<((i + 1) * 100)<<","<<randComps[i]<<","<<randSwaps[i]<<","<<determComps[i]<<","<<determSwaps[i]<<std::endl;
    }
    file.close();
}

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

    std::array<std::vector<int>,5> randomComps = {std::vector<int>(100), std::vector<int>(100),
            std::vector<int>(100), std::vector<int>(100), std::vector<int>(100)};
    std::array<std::vector<int>,5> determComps = {std::vector<int>(100), std::vector<int>(100),
            std::vector<int>(100), std::vector<int>(100), std::vector<int>(100)};
    std::array<std::vector<int>,5> randomSwaps = {std::vector<int>(100), std::vector<int>(100),
            std::vector<int>(100), std::vector<int>(100), std::vector<int>(100)};
    std::array<std::vector<int>,5> determSwaps = {std::vector<int>(100), std::vector<int>(100),
            std::vector<int>(100), std::vector<int>(100), std::vector<int>(100)};

    size_t counter = 0;

    RandomizedSelect<int> rSelect;
    DeterministicSelect<int> dSelect;

    
    for(size_t i = 100; i <= 10'000; i += 100) {
        std::vector<int> temp;
        auto copy = temp;
        for (size_t k = 0; k < i; k += i/4) {
            for (size_t j = 0; j < repeats; j++) {
                temp = randomVector(i, mt);
                copy = temp;
                if (rSelect.select(temp, k) != dSelect.select(copy, k)) {
                    std::cerr<<"Mismatch"<<std::endl;
                    return 1;
                }
            }
            determComps[counter][i / 100 - 1] = dSelect.getComparisons() / repeats;
            randomComps[counter][i / 100 - 1] = rSelect.getComparisons() / repeats;
            determSwaps[counter][i / 100 - 1] = dSelect.getSwaps() / repeats;
            randomSwaps[counter][i / 100 - 1] = rSelect.getSwaps() / repeats;
            dSelect.clear();
            rSelect.clear();
            counter++;
        }
        for (size_t j = 0; j < repeats; j ++) {
            temp = randomVector(i, mt);
            copy = temp;
            if (rSelect.select(temp, i - 1) != dSelect.select(copy, i - 1)) {
                std::cerr<<"Mismatch"<<std::endl;
                return 1;
            }
        }
        determComps[counter][i / 100 - 1] = dSelect.getComparisons() / repeats;
        randomComps[counter][i / 100 - 1] = rSelect.getComparisons() / repeats;
        determSwaps[counter][i / 100 - 1] = dSelect.getSwaps() / repeats;
        randomSwaps[counter][i / 100 - 1] = rSelect.getSwaps() / repeats;
        dSelect.clear();
        rSelect.clear();
        counter = 0;
    }
    
    saveToFile(randomComps[0], randomSwaps[0], determSwaps[0], determComps[0], "dumps/zad20.csv");
    saveToFile(randomComps[1], randomSwaps[1], determSwaps[1], determComps[1], "dumps/zad21.csv");
    saveToFile(randomComps[2], randomSwaps[2], determSwaps[2], determComps[2], "dumps/zad22.csv");
    saveToFile(randomComps[3], randomSwaps[3], determSwaps[3], determComps[3], "dumps/zad23.csv");
    saveToFile(randomComps[4], randomSwaps[4], determSwaps[4], determComps[4], "dumps/zad24.csv");

    for (size_t i = 0; i < 100; i++) {
        randomComps[0][i] = randomComps[0][i] / 5 + randomComps[1][i] / 5 + randomComps[2][i] / 5 + randomComps[3][i] / 5
                + randomComps[4][i] / 5;
        randomSwaps[0][i] = randomSwaps[0][i] /5 + randomSwaps[1][i] / 5 + randomSwaps[2][i] / 5 + randomSwaps[3][i] / 5
                + randomSwaps[4][i] / 5;
        determComps[0][i] = determComps[0][i] / 5 + determComps[1][i] / 5 + determComps[2][i] / 5 + determComps[3][i] / 5
                + determComps[4][i] / 5;
        determSwaps[0][i] = determSwaps[0][i] / 5 + determSwaps[1][i] / 5 + determSwaps[2][i] / 5 + determSwaps[3][i] / 5
                + determSwaps[4][i] / 5;
    }

    saveToFile(randomComps[0], randomSwaps[0], determSwaps[0], determComps[0], "dumps/zad2t.csv");
    
}