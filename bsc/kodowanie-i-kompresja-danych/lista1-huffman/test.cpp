#include<iostream>
#include<vector>
#include<fstream>
#include "huffman.h"

using namespace std;

int main() {

    HuffmanTree tree;
    auto temp = tree.currentNYT();
    tree.insertSymbol('a');
    tree.insertSymbol('b');
    tree.insertSymbol('b');
    tree.insertSymbol('o');
    tree.insertSymbol('q');
    tree.insertSymbol('h');
    tree.insertSymbol('o');
    tree.insertSymbol('o');
    tree.insertSymbol('o');
    tree.insertSymbol('q');
    tree.insertSymbol('h');
    tree.insertSymbol('o');
    tree.insertSymbol('o');
    temp = tree.currentNYT();
   // tree.print();
    for (bool b : temp) {
        cout<<b<<" ";
    }
    cout<<endl;

}