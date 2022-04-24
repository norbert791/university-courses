#include<random>
#include<exception>
#include<iostream>

using namespace std;

int main(int N, char** args) {
    int length;
    int pos;
    try {
        length = stoi(args[1]);
        pos = stoi(args[2]);
    } catch(invalid_argument &e) {
        cerr<<"Given argument is not a number \n"<<endl;
        return 0;
    } catch(out_of_range &e) {
        cerr<<"Given number is too large \n"<<endl;
        return 0;
    }
    random_device rd;
    mt19937 mt(rd());
    uniform_int_distribution<int> uniform(0, 2 * length - 1);
    cout<<length<<" ";
    cout<<pos<<" ";
    for (int i = 0; i < length; i++) {
        cout<<uniform(mt)<<" ";
    }
    cout<<endl;
}