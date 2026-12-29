template<typename T>
void insertionSort(int n, T array[]) {
    T temp;
    int j;

    for (int i = 1; i < n; i++ ) {
        temp = array[i];
        j = i - 1;
        while (j >= 0 && array[j] > temp) {
            array[j + 1] = array[j];
            j--;
        }
        array[j + 1] = temp;
    }
}

template<typename T>
void insertionStep(T* resultArray, T* sourceArray, const int& firstIndex, const int& lastIndex) {
    if (lastIndex - firstIndex == 1) {
        return;
    }
    else {
        int mid = (firstIndex + lastIndex) / 2;
        insertionStep(sourceArray, resultArray, firstIndex, mid);
        insertionStep(sourceArray, resultArray, mid, lastIndex);
        //Merge
        int i = firstIndex;
        int j = mid;
        int t = firstIndex;
        while (i < mid && j < lastIndex) {
            if(sourceArray[i] < sourceArray[j]) {
                resultArray[t++] = sourceArray[i++];
            }
            else {
                resultArray[t++] = sourceArray[j++];
            }
        }
        while (i < mid) {
            resultArray[t++] = sourceArray[i++];
        }
        while(j < lastIndex) {
            resultArray[t++] = sourceArray[j++];
        }
    }
}

template<typename T>
void mergeSort(const int& n, T* array) {
    T* temp = new T[n];
    for (int i = 0; i < n; i++) {
        temp[i] = array[i];
    }
    insertionStep(array, temp, 0, n);
    delete[] temp;
}
template<typename T>
void printArray(T* array, int n) {
    for (int i = 0; i < n; i++) {
        std::cout<<array[i]<<" ";
    }
    std::cout<<std::endl;
}

template<typename T>
void quickSortStep(T* array, int p, int q) {
    if(q <= p || p < 0) {
        return;
    }
    int pivot = array[q];
    int i = p - 1;
    for (int j = p; j < q; j++) {
        if (array[j] <= pivot) {
           std::swap<T>(array[++i], array[j]);
        }
    }
    std::swap<T>(array[++i], array[q]);
    quickSortStep(array, p, i - 1);
    quickSortStep(array, i + 1, q);
}

template<typename T>
void quickSort(const int &n, T* array) {
    quickSortStep(array, 0, n - 1);
}