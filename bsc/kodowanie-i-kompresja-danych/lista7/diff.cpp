#include <iostream>
#include <fstream>

constexpr uint8_t upperHalfMask = 0xF0;
constexpr uint8_t lowwerHalfMask = 0x0F;

int main (int argc, char* argv[]) {
    if (argc < 3) {
        std::cerr << ("No input file1 specified or file2 specified") << std::endl;
        return EXIT_FAILURE;
    }
    
    std::ifstream inputFile1(argv[1], std::ios::binary | std::ios::in);
    std::ifstream inputFile2(argv[2], std::ios::binary | std::ios::in);

    if (!inputFile1.good()) {
        std::cerr << ("Could not open input file1") << std::endl;
        return EXIT_FAILURE;
    }

    if (!inputFile2.good()) {
        std::cerr << ("Could not open input file2") << std::endl;
        return EXIT_FAILURE;
    }

    size_t counter = 0;

    while (!inputFile1.eof() && !inputFile2.eof()) {
        uint8_t temp1;
        uint8_t temp2;
        inputFile1.read((char*)(&temp1), sizeof(temp1));
        inputFile2.read((char*)(&temp2), sizeof(temp2));
        if ((temp1 & upperHalfMask) != (temp2 & upperHalfMask)) {
            counter++;
        }
        if ((temp1 & lowwerHalfMask) != (temp2 & lowwerHalfMask)) {
            counter++;
        }
    }

    std::cout<<counter<<"4 bit blocks are different"<<std::endl;

    inputFile1.close();
    inputFile2.close();

    return 0;
}