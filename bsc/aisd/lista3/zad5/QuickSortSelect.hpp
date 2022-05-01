//
// Created by norbert on 01.05.22.
//
#pragma once

#ifndef LISTA3_QUICKSORTSELECT_HPP
#define LISTA3_QUICKSORTSELECT_HPP

#include <vector>
#include "PartitionSorting.hpp"

template <typename T>
class QuickSortSelect : public PartitionSorting<T>{
public:
    void sort(std::vector<T>& array) override;
private:
    void sort(std::vector<T>& array, size_t p, size_t q);
};

#include "QuickSortSelect.tpp"
#endif //LISTA3_QUICKSORTSELECT_HPP
