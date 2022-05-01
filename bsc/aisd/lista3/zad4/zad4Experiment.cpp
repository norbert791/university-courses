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

    output<<"n,Left,mid,right,Out of array,random"<<std::endl;
    BinarySearch<int> algorithm1;
    BinarySearch<int> algorithm2;
    BinarySearch<int> algorithm3;
    BinarySearch<int> algorithm4;
    BinarySearch<int> algorithm5;

    for (size_t n = 1000; n <= 100'000; n += 1000) {
        for (size_t j = 0; j < repeats; j++) {
            
            auto temp = randomSortedVector(n, mt);
            algorithm1.find(temp, temp[n / 10]);
            algorithm2.find(temp, temp[n / 2]);
            algorithm3.find(temp, temp[(n / 10) * 9]);      
            algorithm4.find(temp, n + 1);
            std::uniform_int_distribution<size_t> uniform(0, n - 1);
            auto index = uniform(mt);
            algorithm5.find(temp, temp[index]);
        }
        output<<n<<",";
        output<<(algorithm1.getComparisons() / repeats)<<",";
        output<<(algorithm2.getComparisons() / repeats)<<",";
        output<<(algorithm3.getComparisons() / repeats)<<",";
        output<<(algorithm4.getComparisons() / repeats)<<",";
        output<<(algorithm5.getComparisons() / repeats)<<std::endl;
        algorithm1.clear();
        algorithm2.clear();
        algorithm3.clear();
        algorithm4.clear();
        algorithm5.clear();
    }

    output.close();
    output.open("dumps/zad4TimesDump.csv");
    output<<"n,Left,mid,right,Out of array,random"<<std::endl;
    for (size_t n = 1000; n <= 100'000; n += 1000) {
        size_t t1 = 0, t2 = 0, t3 = 0, t4 = 0, t5 = 0;
        for (size_t j = 0; j < repeats; j++) {
            auto temp = randomSortedVector(n, mt);

            auto start = std::chrono::high_resolution_clock::now();
            algorithm1.find(temp, temp[n / 10]);
            auto stop = std::chrono::high_resolution_clock::now();
            t1 += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();

            start = std::chrono::high_resolution_clock::now();
            algorithm2.find(temp, temp[n / 2]);
            stop = std::chrono::high_resolution_clock::now();
            t2 += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();

            start = std::chrono::high_resolution_clock::now();
            algorithm3.find(temp, temp[(n / 10) * 9]);
            stop = std::chrono::high_resolution_clock::now();
            t3 += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();

            start = std::chrono::high_resolution_clock::now();
            algorithm4.find(temp, n + 1);
            stop = std::chrono::high_resolution_clock::now();
            t4 += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();

            std::uniform_int_distribution<size_t> uniform(0, n - 1);
            auto index = uniform(mt);

            start = std::chrono::high_resolution_clock::now();
            algorithm5.find(temp, temp[index]);
            stop = std::chrono::high_resolution_clock::now();
            t5 += std::chrono::duration_cast<std::chrono::nanoseconds>(stop - start).count();
        }
        output<<n<<",";
        output<<t1 / repeats<<",";
        output<<t2 / repeats<<",";
        output<<t3 / repeats<<",";
        output<<t4 / repeats<<",";
        output<<t5 / repeats<<std::endl;

    }
    output.close();
    return 0;
}