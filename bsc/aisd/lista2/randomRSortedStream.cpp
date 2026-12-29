#include<random>
#include<exception>
#include<iostream>
#include<algorithm>

using namespace std;

int main(int N, char** args) {
    int length;
    try {
        length = stoi(args[1]); 
    } catch(invalid_argument &e) {
        cerr<<"Given argument is not a number \n"<<endl;
        return 0;
    } catch(out_of_range &e) {
        cerr<<"Given number is too large \n"<<endl;
        return 0;
    }
    int* array = new int[length];
    random_device rd;
    mt19937 mt(rd());
    uniform_int_distribution<int> uniform(0, 2 * length - 1);
    for (int i = 0; i < length; i++) {
        array[i] = uniform(mt);
    }
    sort(array, array + length, [] (int x, int y) {return x > y;});
    cout<<length<<" ";
    for (int i = 0; i < length; i++) {
        cout<<array[i]<<" ";
    }
    cout<<endl;
    delete [] array;
    return 0;
}