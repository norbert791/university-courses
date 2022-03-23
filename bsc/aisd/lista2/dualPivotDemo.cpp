#include "sortingClasses.h"
#include "myFunctions.h"
#include <iostream>
#include <string>

using namespace std;

int main () {
    Demo* test = new Demo(new DualPivotQuickSortAlgorithm<int>());
    test->startDemonstration();
}