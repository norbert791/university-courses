#include<iostream>
#include<vector>
#include<fstream>
#include<exception>
#include "huffman.h"
#include "bitbuffers.h"

using namespace std;


int main(int N, char** args) {

    try{
        ifstream input(args[1]);
        BitWriter output(args[2]);
        unsigned char buffer;
        HuffmanTree tree;
        while(input.good()) {
            input>>buffer;
            cout<<"here"<<endl;
            if(tree.isInTree(buffer)) {
                auto temp = tree.generateCode(buffer);
                output.writeBits(temp);
                tree.insertSymbol(buffer);
            }
            else {
                auto temp = tree.currentNYT();
                output.writeBits(temp);
                output.writeChar(buffer);
                tree.insertSymbol(buffer);
            }
        }
        input.close();
    }
    catch(exception &e) {
        cout<<e.what()<<endl;
    }
}