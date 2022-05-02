#include <random>
#include <vector>
#include <array>
#include <chrono>
#include <fstream>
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

int main() {

    std::vector<size_t> Qduration(100, 0);
    std::vector<size_t>  Sduration(100, 0);
    std::vector<size_t>  Qcomps(100, 0);
    std::vector<size_t>  Scomps(100, 0);

    constexpr size_t maximum = 10'000;
    constexpr size_t repeats = 100;

    std::random_device rd;
    std::mt19937 mt(rd());

    QuickSortSelect<int> selectSort;
    QuickSortAlgorithm<int> quickSort;

    for (size_t n = 100; n <= maximum; n += 100) {
        auto temp = randomVector(n, mt);
        int* copy = new int[n];
        myCopy(temp, copy);
        std::sort(temp.begin(), temp.end());
        std::sort(copy, copy + 100);
        size_t duration = 0;
        
        for (size_t i = 0; i < repeats; i++) {
            auto start = std::chrono::high_resolution_clock::now();
            selectSort.sort(temp);
            auto stop = std::chrono::high_resolution_clock::now();
            duration += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();
        }

        Sduration[n / 100 - 1] = duration / repeats;
        Scomps[n / 100 - 1] = selectSort.getComparisons() / repeats;
        selectSort.clear();

        duration = 0;
        for (size_t i = 0; i < repeats; i++) {
            auto start = std::chrono::high_resolution_clock::now();
            quickSort.sort(n, copy);
            auto stop = std::chrono::high_resolution_clock::now();
            duration += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();
        }

        Qduration[n / 100 - 1] = duration / repeats;
        Qcomps[n / 100 - 1] = quickSort.getNumberOfComparisons() / repeats;
        Qcomps.clear();

        delete copy;
    }

    std::ofstream results("dumps/zad5Qs.csv");

    results<<"Size,QS comps,QS time,SelSort comps,SelSort time"<<std::endl;

    for (size_t i = 100; i <= 10'000; i += 100) {
        results<<i<<","<<Qcomps[i / 100 - 1]<<","<<Qduration[i / 100 - 1]<<","<<Scomps[i / 100 - 1]<<","<<Sduration[i / 100 - 1]<<std::endl;
    }
    results.close();
}
