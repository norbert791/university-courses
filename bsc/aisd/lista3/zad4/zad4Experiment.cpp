//
// Created by norbert on 27.04.22.
//
#include <iostream>
#include <vector>
#include <random>
#include <algorithm>
#include <fstream>
#include <chrono>
#include "BinarySearch.hpp"

std::vector<int> randomSortedVector(size_t size, std::mt19937& generator) {
    std::uniform_int_distribution<size_t> uniform(0, size - 1);

    std::vector<int> result(size, 0);

    for (size_t i = 0; i < size; i++) {
        result[i] = uniform(generator);
    }
    std::sort(result.begin(), result.end());

    return result;
}

int main() {
    constexpr size_t repeats = 40;
    std::random_device rd;
    std::mt19937 mt(rd());
    std::ofstream output("dumps/zad4ComparisonsDump.csv");

    output<<"n, Left, mid, right, Out of array, random"<<std::endl;
    BinarySearch<int> algorithm;

    for (size_t n = 1000; n <= 100'000; n += 1000) {
        for (size_t j = 0; j < repeats; j++) {
            output<<n<<",";
            auto temp = randomSortedVector(n, mt);
            algorithm.find(temp, temp[n / 10]);
            output<<algorithm.getComparisons()<<",";
            output.clear();
            algorithm.find(temp, temp[n / 2]);
            output<<algorithm.getComparisons()<<",";
            output.clear();
            algorithm.find(temp, temp[(n / 10) * 9]);
            output<<algorithm.getComparisons()<<",";
            output.clear();
            algorithm.find(temp, n + 1);
            output<<algorithm.getComparisons()<<",";
            output.clear();
            std::uniform_int_distribution<size_t> uniform(0, n - 1);
            auto index = uniform(mt);

            algorithm.find(temp, temp[index]);
            output<<algorithm.getComparisons()<<std::endl;
            output.clear();
        }
    }

    output.close();
    output.open("dumps/zad4TimesDump.csv");
    output<<"n, Left, mid, right, Out of array, random"<<std::endl;
    for (size_t n = 1000; n <= 100'000; n += 1000) {
        for (size_t j = 0; j < repeats; j++) {
            auto temp = randomSortedVector(n, mt);

            auto start = std::chrono::high_resolution_clock::now();
            algorithm.find(temp, temp[n / 10]);
            auto stop = std::chrono::high_resolution_clock::now();
            output<<(std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count())<<",";
            output.clear();

            start = std::chrono::high_resolution_clock::now();
            algorithm.find(temp, temp[n / 2]);
            stop = std::chrono::high_resolution_clock::now();
            output<<(std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count())<<",";
            output.clear();

            start = std::chrono::high_resolution_clock::now();
            algorithm.find(temp, temp[(n / 10) * 9]);
            stop = std::chrono::high_resolution_clock::now();
            output<<(std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count())<<",";
            output.clear();

            start = std::chrono::high_resolution_clock::now();
            algorithm.find(temp, n + 1);
            stop = std::chrono::high_resolution_clock::now();
            output<<(std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count())<<",";
            output.clear();

            std::uniform_int_distribution<size_t> uniform(0, n - 1);
            auto index = uniform(mt);

            start = std::chrono::high_resolution_clock::now();
            algorithm.find(temp, temp[index]);
            stop = std::chrono::high_resolution_clock::now();
            output<<(std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count())<<std::endl;
            output.clear();
        }
    }
    output.close();
    return 0;
}