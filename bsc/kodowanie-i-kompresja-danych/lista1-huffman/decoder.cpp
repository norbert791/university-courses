#include<iostream>
#include<vector>
#include<fstream>
#include<exception>
#include "huffman.h"
#include "bitbuffers.h"

using namespace std;

void printNyt(vector<bool> temp) {
    for (bool b : temp) {
        cout<<b;
    }
    cout<<endl;
}

int main (int N, char** args) {
        try{
        ofstream output(args[2]);
        BitReader input(args[1]);
        unsigned char buffer;
        HuffmanTree tree;
        vector<bool> symbol;

        buffer = input.readByte();
        output<<buffer;
        tree.insertSymbol(buffer);

        while(input.good()) {
            //cout<<"New tree"<<endl;
            //tree.print();
            symbol.push_back(input.readBit());
            OptionalChar temp = tree.findSymbol(symbol);
            if (temp.flag == 0) {
                //cout<<"nyt found"<<endl;
                //printNyt(tree.currentNYT());
                buffer = input.readByte();
                if (!input.good()) {break;}
               // cout<<buffer<<endl;
                tree.insertSymbol(buffer);
                output<<buffer;
                symbol = vector<bool>();
            }
            else if (temp.flag == 1) {
                //cout<<"decoded"<<endl;
                //cout<<temp.symbol<<endl;
                tree.insertSymbol(temp.symbol);
                symbol = vector<bool>();
                output<<temp.symbol;
            }
        }
        output.close();
    }
    catch(exception &e) {
        cout<<e.what()<<endl;
    }
}
