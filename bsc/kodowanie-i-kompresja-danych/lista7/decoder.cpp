#include <iostream>
#include <fstream>
#include <array>
#include <bitset>

uint8_t getCode(uint8_t byte, int& error);


int main(int argc, char* argv[]) {


    if (argc < 3) {
        std::cerr<<("No input file specified or output file specified")<<std::endl;
        return EXIT_FAILURE;
    }

    std::ofstream outputFile(argv[2], std::ios::binary | std::ios::out);

    if (!outputFile.good()) {
        std::cerr<<("Could not open output file")<<std::endl;
        return EXIT_FAILURE;
    }

    std::ifstream inputFile(argv[1], std::ios::binary | std::ios::in);

    if (!inputFile.good()) {
        std::cerr<<("Could not open input file")<<std::endl;
        return EXIT_FAILURE;
    }

    int errors = 0;

    while (!inputFile.eof()) {
        uint8_t temp1, temp2;
        inputFile.read((char*)(&temp1), sizeof(temp1));
        inputFile.read((char*)(&temp2), sizeof(temp2));
        if(!inputFile.good()) {break;}
        uint8_t decoded = getCode(temp1, errors) + 16 * getCode(temp2, errors);
        outputFile.write((char*)&decoded, sizeof(decoded));
    }

    std::cout<<"Number of double errors: "<<errors<<std::endl;
    inputFile.close();
    outputFile.close();

    return 0;   
}

uint8_t getCode(uint8_t byte, int& twoErrorsCounter) {
    constexpr static std::array<const std::array<int, 8>, 4> x = {{{1, 0, 1, 0, 1, 0, 1, 0},
                                                    {0, 1, 1, 0, 0, 1, 1, 0},
                                                    {0, 0, 0, 1, 1, 1, 1, 0},
                                                    {1, 1, 1, 1, 1, 1, 1, 1}}};
    std::bitset<8> value(byte);
    std::bitset<4> product;

    for (int i = 0; i < 4; i++) {
        uint8_t sum = 0;
        for (int j = 0; j < 8; j++)
            sum += x[i][j] * value[j];
        (sum % 2 == 0) ? product.reset(i) : product.set(i);
    }

    // check parity bit
    if (value.count() % 2 == 0) {
        // parity bit is correct
        if (product.to_ulong() % 8 != 0)
            // parity bit is correct, other number show error, double bit error
            twoErrorsCounter++;
    } else {
        // parity bit is incorrect
        uint8_t index = product.to_ulong() % 8;
        if (index > 0) {
            // other number show error, fix it
            value.flip(index - 1);
        }
    }

    return value.test(2) * 1 + value.test(4) * 2 + value.test(5) * 4 + value.test(6) * 8;
}