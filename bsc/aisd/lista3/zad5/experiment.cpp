#include <random>
#include <vector>
#include <array>
#include <chrono>
#include <fstream>
#include "DualSelectSort.hpp"
#include "QuickSortSelect.hpp"
#include "sortingClasses.h"

constexpr int limit = std::numeric_limits<int>::max();

std::vector<int> randomVector(size_t size, std::mt19937& generator) {
    std::uniform_int_distribution<int> uniform(0, limit);
    std::vector<int> result(size, 0);
    for (size_t i = 0; i < size; i++) {
        result[i] = uniform(generator);
    }
    return result;
}

void myCopy(std::vector<int> src, int* target) {
    for (size_t i = 0; i < src.size(); i++) {
        target[i] = src[i];
    }
}

int main () {
    std::array<std::vector<size_t>, 4> comps = {std::vector<size_t>(10), std::vector<size_t>(10), std::vector<size_t>(10), std::vector<size_t>(10)};
    std::array<std::vector<size_t>, 4> swaps = {std::vector<size_t>(10), std::vector<size_t>(10), std::vector<size_t>(10), std::vector<size_t>(10)};
    std::array<std::vector<size_t>, 4> times = {std::vector<size_t>(10), std::vector<size_t>(10), std::vector<size_t>(10), std::vector<size_t>(10)};
    constexpr size_t k = 100;
    std::random_device rd;
    std::mt19937 mt(rd());
    
    DualSelectSort<int> dualS;
    QuickSortSelect<int> quickS;
    QuickSortAlgorithm<int> qs;
    DualPivotQuickSortAlgorithm<int> dp;

    for (size_t i = 100; i <= 1000; i += 100) {
        auto temp = randomVector(i, mt);
        auto copy = temp;
        size_t duration = 0;
        int* copy2 = new int[i];

        std::cout<<"iteration: "<<i<<std::endl;

        for (size_t j = 0; j < k; j++) { 
            auto start = std::chrono::high_resolution_clock::now();
            quickS.sort(copy);
            auto stop = std::chrono::high_resolution_clock::now();
            duration += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();
            copy = temp;
        }
        times[0][i / 100 - 1] = duration / k;
        swaps[0][i / 100 - 1] = quickS.getSwaps() / k;
        comps[0][i / 100 - 1] = quickS.getComparisons() / k;
        quickS.clear();
        
        duration = 0;
        for (size_t j = 0; j < k; j++) { 
            auto start = std::chrono::high_resolution_clock::now();
            dualS.sort(copy);
            auto stop = std::chrono::high_resolution_clock::now();
            duration += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();
            copy = temp;
        }
        times[1][i / 100 - 1] = duration / k;
        swaps[1][i / 100 - 1] = dualS.getSwaps() / k;
        comps[1][i / 100 - 1] = dualS.getComparisons() / k;
        dualS.clear();

        duration = 0;
        myCopy(temp, copy2);
        for (size_t j = 0; j < k; j++) { 
            auto start = std::chrono::high_resolution_clock::now();
            qs.sort(i, copy2);
            auto stop = std::chrono::high_resolution_clock::now();
            duration += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();
            myCopy(temp, copy2);
        }
        times[2][i / 100 - 1] = duration / k;
        swaps[2][i / 100 - 1] = qs.getNumberOfReplacements() / k;
        comps[2][i / 100 - 1] = qs.getNumberOfComparisons() / k;
        qs.clear();

        duration = 0;
        myCopy(temp, copy2);
        for (size_t j = 0; j < k; j++) { 
            auto start = std::chrono::high_resolution_clock::now();
            dp.sort(i, copy2);
            auto stop = std::chrono::high_resolution_clock::now();
            duration += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();
            myCopy(temp, copy2);
        }
        times[3][i / 100 - 1] = duration / k;
        swaps[3][i / 100 - 1] = dp.getNumberOfReplacements() / k;
        comps[3][i / 100 - 1] = dp.getNumberOfComparisons() / k;
        dp.clear();

        delete copy2;
    }
    std::ofstream out("dumps/zad5comps.csv");
    out<<"Size,QuickSortSelect,DualSelect,QuickSort,DualPivot"<<std::endl;
    for (size_t i = 0; i < 10; i++) {
        out<<((i + 1) * 100)<<",";
        for (size_t j = 0; j < 3; j++) {
            out<<comps[j][i]<<",";
        }
        out<<comps[4][i];
        out<<std::endl;
    }
    out.close();
    out.open("dumps/zad5swaps.csv");
    out<<"Size,QuickSortSelect,DualSelect,QuickSort,DualPivot"<<std::endl;
    for (size_t i = 0; i < 10; i++) {
        out<<((i + 1) * 100)<<",";
        for (size_t j = 0; j < 3; j++) {
            out<<swaps[j][i]<<",";
        }
        out<<swaps[4][i];
        out<<std::endl;
    }
    out.close();
    out.open("dumps/zad5times.csv");
    out<<"Size,QuickSortSelect,DualSelect,QuickSort,DualPivot"<<std::endl;
    for (size_t i = 0; i < 10; i++) {
        out<<((i + 1) * 100)<<",";
        for (size_t j = 0; j < 3; j++) {
            out<<swaps[j][i]<<",";
        }
        out<<times[4][i];
        out<<std::endl;
    }

    out.close();
}