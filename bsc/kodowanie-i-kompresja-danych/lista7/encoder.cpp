#include <bitset>
#include <iostream>
#include <fstream>
#include <array>

uint16_t getCode(uint8_t byte);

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

    while (!inputFile.eof()) {
        uint16_t temp;
        inputFile.read((char*)(&temp), sizeof(temp));
        temp = getCode(temp);
        outputFile.write((char*)&temp, sizeof(temp));
    }

    inputFile.close();
    outputFile.close();

    return 0;
}

uint16_t getCode(uint8_t byte) {
    
    constexpr static std::array<const std::array<int, 8>, 4> x = {{{1, 1, 1, 0, 0, 0, 0, 1},
                                                            {1, 0, 0, 1, 1, 0, 0, 1},
                                                            {0, 1, 0, 1, 0, 1, 0, 1},
                                                                {1, 1, 0, 1, 0, 0, 1, 0}}};
    
    

    uint16_t result;

    for (int i = 0; i < 16; i++) {
        uint8_t move = (i >= 8) ? 4 : 0;
        uint8_t sum = 0;
        for (int j = 0; j < 4; j++)
            sum += x[j][i % 8] * (byte & (1 << (move + j))); //move + j
        (sum % 2 == 0) ? result & (~(1 << i)) : result | (1 << i);
    }

    return result;
}