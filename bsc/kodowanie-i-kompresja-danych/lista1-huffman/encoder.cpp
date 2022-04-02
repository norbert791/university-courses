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

        buffer = input.get();
        tree.insertSymbol(buffer);
        output.writeChar(buffer);

        while(input.peek() != EOF) {
           // cout<<"New tree"<<endl;
            //tree.print();
            buffer = input.get();
            if(tree.isInTree(buffer)) {
                auto temp = tree.generateCode(buffer);
                output.writeBits(temp);
                tree.insertSymbol(buffer);
               // cout<<"charater insert"<<endl;
            }
            else {
             //   cout<<"nyt insert"<<endl;
                auto temp = tree.currentNYT();
                output.writeBits(temp);
                output.writeChar(buffer);
                tree.insertSymbol(buffer);
            }
        }
        output.writeBits(tree.currentNYT());
        input.close();
    }
    catch(exception &e) {
        cout<<e.what()<<endl;
    }
}