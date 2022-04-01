#include<iostream>
#include<vector>
#include<fstream>
#include "huffman.h"
#include "bitbuffers.h"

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
    tree.print();
    /*for (bool b : temp) {
        cout<<b<<" ";
    }*/
   // tree.print();
    auto temp3 = tree.generateCode('b');
  //  cout<<temp3<<endl;
    for (auto b : temp3) {
        cout<<b;
    }
    cout<<endl;
    OptionalChar temp2 = tree.findSymbol(temp);
  //  cout<<(int)temp2.flag;
    /*
    BitWriter writer("sample.txt");
    vector<bool> bools;
    bools.push_back(false);
    writer.writeBits(bools);
    writer.writeChar('a');
    bools.push_back(true);
    writer.writeBits(bools);
    bools.push_back(true);
    writer.push_back(bools);
    writer.writeChar('b');
    BitReader reader("sample2.txt");
    cout<<reader.readBit();
    cout<<reader.readByte();
    cout<<reader.readBit();
    cout<<reader.readBit();
    cout<<reader.readByte();
    cout<<endl;*/

}
