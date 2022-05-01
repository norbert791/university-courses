//
// Created by norbert on 24.04.22.
//
#include <limits>
#include <random>
#include <fstream>
#include "../selects/DeterministicSelect.hpp"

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

    DeterministicSelect<int> select3;
    select3.setBucketSize(3);
    DeterministicSelect<int> select5;
    select5.setBucketSize(5);
    DeterministicSelect<int> select7;
    select7.setBucketSize(7);
    DeterministicSelect<int> select9;
    select9.setBucketSize(9);

    std::vector<std::string> temps = {"0","1","2","3","4"};

    for (size_t k = 0; k < 5; k++){
        std::ofstream file("dumps/zad3" + temps[k] + ".csv");
        if (file.bad()) {
            std::cerr<<"Io issue"<<std::endl;
            return 1;
        }
        file<<"Size,k=3 comparisons,k=3 swaps,k=5 comparisons,k=5 swaps,k=7 comparisons,k=7 swaps,k=9 comparisons,k=9 swaps"<<std::endl;
        for(size_t i = 100; i <= 10'000; i += 100) {
            for (size_t j = 0; j < repeats; j ++) {
                auto temp = randomVector(i, mt);
                auto copy = temp;
                auto r1 = select3.select(temp, i / 4 * k - (k == 4));
                temp = copy;
                auto r2 = select5.select(temp, i / 4 * k - (k == 4));
                temp = copy;
                auto r3 = select7.select(temp, i / 4 * k - (k == 4));
                temp = copy;
                auto r4 = select9.select(temp, i / 4 * k - (k == 4));
                if (r1 != r2 || r2 != r3 || r2 != r4) {
                    std::cerr<<"return mismatch"<<std::endl;
                    return EXIT_FAILURE;
                }
            }
            file<<i<<","<<select3.getComparisons() / repeats<<","<<select3.getSwaps() / repeats<<
                ","<<select5.getComparisons() / repeats<<","<<select5.getSwaps() / repeats<<","<<
                select7.getComparisons() / repeats<<","<<select7.getSwaps() / repeats<<","<<
                select9.getComparisons() / repeats <<","<< select9.getSwaps() / repeats<<std::endl;
            select3.clear();
            select5.clear();
            select7.clear();
            select9.clear();
        }
        file.close();
        }

    std::ofstream file("dumps/zad3r.csv");
    if (file.bad()) {
        std::cerr<<"Io issue"<<std::endl;
        return 1;
    }
    file<<"Size,k=3 comparisons,k=3 swaps,k=5 comparisons,k=5 swaps,k=7 comparisons,k=7 swaps,k=9 comparisons,k=9 swaps"<<std::endl;
    for(size_t i = 100; i <= 10'000; i += 100) {
        auto rng = std::uniform_int_distribution<size_t>(0, i);
        for (size_t j = 0; j < repeats; j ++) {
            size_t index = rng(mt);
            auto temp = randomVector(i, mt);
            auto copy = temp;
            auto r1 = select3.select(temp, index);
            temp = copy;
            auto r2 = select5.select(temp,index);
            temp = copy;
            auto r3 = select7.select(temp, index);
            temp = copy;
            auto r4 = select9.select(temp, index);
            if (r1 != r2 || r2 != r3 || r2 != r4) {
                std::cerr<<"return mismatch"<<std::endl;
                return EXIT_FAILURE;
            }
        }
        file<<i<<","<<select3.getComparisons() / repeats<<","<<select3.getSwaps() / repeats<<
            ","<<select5.getComparisons() / repeats<<","<<select5.getSwaps() / repeats<<","<<
            select7.getComparisons() / repeats<<","<<select7.getSwaps() / repeats<<","<<
            select9.getComparisons() / repeats <<","<< select9.getSwaps() / repeats<<std::endl;
        select3.clear();
        select5.clear();
        select7.clear();
        select9.clear();
    }
    file.close();
}