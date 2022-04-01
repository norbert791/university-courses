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

        input>>buffer;
        tree.insertSymbol(buffer);
        output.writeChar(buffer);

        while(input.good()) {
           // cout<<"New tree"<<endl;
            //tree.print();
            input>>buffer;
            if(tree.isInTree(buffer)) {
                auto temp = tree.generateCode(buffer);
                cout<<"code size"<<" "<<temp.size()<<endl;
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
        input.close();
    }
    catch(exception &e) {
        cout<<e.what()<<endl;
    }
}