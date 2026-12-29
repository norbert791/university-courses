#pragma once
#include<iostream>
#include<memory>
#include<array>
#include<vector>

using namespace std;

#define ull unsigned long long
#define uc unsigned char

void printCode(vector<bool> code) {
    for (auto b : code){
        cout<<b;
    }
    cout<<endl;
}

class OptionalChar {
    public:
        OptionalChar(uc flag, uc symbol) {
            this->flag = flag;
            this->symbol = symbol;
        }
        uc flag; //0-nyt,1-char,2-node
        uc symbol;
};

class Node {
    public:
        Node() = default;
        Node(ull weight, uc symbol, bool isLeaf) {
            this->weight = weight;
            this->symbol = symbol;
            this->leaf = isLeaf;
        }
        void setRight(unique_ptr<Node> &node) {
            right = move(node);
        }
        void setLeft(unique_ptr<Node> &node) {
            left = move(node);
        }
        void setweight(ull weight) {
            this -> weight = weight;
        }
        ull getWeight() {
            return weight;
        }
        ull getSymbol() {
            return symbol;
        }
        int addFirst(uc symbol) {
            //cout<<"First occurence "<<symbol<<endl;
            int temp = 0;
            if (left != nullptr){
                if (left.get()->getWeight() == 0) {
                    auto temp = move(left);
                    left = make_unique<Node>(1, 0, false);
                    left.get()->setLeft(temp);
                    temp = make_unique<Node>(1, symbol, true);
                    left.get()->setRight(temp);
                    this->weight++;
                    return 1;
                }
                else {
                    temp += left->addFirst(symbol);
                }
            }
            if (right != nullptr) {
                temp += right->addFirst(symbol);
            }
            weight += temp;
            return temp;
        }
        int addAnother(uc symbol) {
            if(this->leaf){
                if (this->symbol == symbol) {
                    this->weight++;
                    return 1;
                }
                else {
                    return 0;
                }
            }
            else {
                int temp = left.get()->addAnother(symbol) + right.get()->addAnother(symbol);
                this->weight += temp;
                return temp;
            }
        }
        void balance(){
            if (!(this->leaf) && left.get()->weight > right.get()->weight) { //TODO: refactor
                auto temp = move(left);
                left = move(right);
                right = move(temp);
                left.get()->balance();
                right.get()->balance();
            }
            else if (!(this->leaf)) {
                left.get()->balance();
                right.get()->balance();
            }

        }
        void printTree() {
            //cout<<weight<<" "<<symbol<<" "<<leaf<<endl;
            if (leaf) {return;}
            left->printTree();
            right->printTree();
        }

        vector<bool> generateCode(uc symbol, vector<bool> previous) {
           // printCode(previous);
            if (leaf && (weight > 0) && this->symbol == symbol) {
                vector<bool> temp = previous;
                return temp;
            }
            else if (leaf) {
                auto temp = previous;
                temp.clear();
                return temp;
            }
            else {
                auto temp1 = previous;
                temp1.push_back(false);
                temp1 = left->generateCode(symbol, temp1);
                if (!temp1.empty()) {
                    return temp1;
                }
                else {
                    temp1 = previous;
                    temp1.push_back(true);
                    temp1 = right->generateCode(symbol, temp1);
                    return temp1;
                }
            }

        }

        vector<bool> currentNYT(vector<bool> previous) {
            if (leaf && weight == 0) {
                auto temp = previous;
                return temp;
            }
            else if (leaf && weight != 0) {
                previous.clear();
                auto temp = previous;
                return temp;
            }
            else {
                auto temp1 = previous;
                temp1.push_back(false);
                temp1 = left->currentNYT(temp1);
                if (!temp1.empty()) {
                    return temp1;
                }
                else {
                    temp1 = previous;
                    temp1.push_back(true);
                    temp1 = right->currentNYT(temp1);
                    return temp1;
                }
            }
        }

        OptionalChar findSymbol(vector<bool> symbol, unsigned int index) {
            bool temp = symbol[index];
            if (leaf && weight == 0) {
                OptionalChar result = OptionalChar(0,0);
                return result;
            }
            else if (leaf && weight > 0) {
                OptionalChar result = OptionalChar(1,this->symbol);
                return result;
            }
            else {
                if (index >= symbol.size()) {
                    return OptionalChar(2,0);
                }
                else {
                    if (temp) {
                        return right->findSymbol(symbol, index + 1);
                    }
                    else {
                        return left->findSymbol(symbol, index + 1);
                    }
                }
            }
        }

    private:
        ull weight = 0;
        uc symbol = 0;
        bool leaf = true;
        unique_ptr<Node> left = nullptr;
        unique_ptr<Node> right = nullptr;
};


class HuffmanTree{
    private:
        unique_ptr<Node> root = make_unique<Node>(0,0,true);
        array<bool, 256> firstOccurence;
        void insertFirst(uc symbol) {
            if (root.get() -> getWeight() == 0) {
                auto temp = move(root);
                root = make_unique<Node>(1,0,false);
                root -> setLeft(temp);
                temp = make_unique<Node>(1,symbol,true);
                root -> setRight(temp);
            }
            else {
                root->addFirst(symbol);
            }
            balance();
        }
        void insertAnother(uc symbol) {
            root.get()->addAnother(symbol);
        }
        void balance() {
            root->balance();
        }
    public:
        HuffmanTree() {
            for (int i = 0; i < 256; i++) {
                firstOccurence[i] = true;
            }
        }
        void insertSymbol(uc symbol) {
            if (firstOccurence[symbol]) {
                insertFirst(symbol);
                firstOccurence[symbol] = false;
                balance();
            }
            else {
                insertAnother(symbol);
                balance();
            }
        }
        void print() {
            root->printTree();
        }
        vector<bool> generateCode(char symbol) {
            vector<bool> temp;
            return root->generateCode(symbol, temp);
        }
        bool isInTree(uc symbol) {
            return !firstOccurence[symbol];
        }
        vector<bool> currentNYT() {
            vector<bool> temp;
            return root->currentNYT(temp);
        }
        OptionalChar findSymbol(vector<bool> symbol) {
            return root->findSymbol(symbol, 0);
        }
};
