#include <bitset>
#include <iostream>
#include <fstream>
#include <array>

std::bitset<16> getCode(std::bitset<8> byte);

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

    std::ifstream inputFile(argv[1], std::ios::in);

    if (!inputFile.good()) {
        std::cerr<<("Could not open input file")<<std::endl;
        return EXIT_FAILURE;
    }

    while (!inputFile.eof()) {
        uint8_t temp;
        inputFile.read((char*)(&temp), sizeof(temp));
        if(!inputFile.good()) {break;}
        auto res = getCode(std::bitset<8>(temp));
        uint16_t res_ulong = (uint16_t) res.to_ulong();
        outputFile.write((char*)&res_ulong, sizeof(res_ulong));
    }

    inputFile.close();
    outputFile.close();

    return 0;
}

std::bitset<16> getCode(std::bitset<8> byte) {
    
    constexpr static std::array<const std::array<int, 8>, 4> x = {{{1, 1, 1, 0, 0, 0, 0, 1},
                                                            {1, 0, 0, 1, 1, 0, 0, 1},
                                                            {0, 1, 0, 1, 0, 1, 0, 1},
                                                                {1, 1, 0, 1, 0, 0, 1, 0}}};
    std::bitset<16> result;

    for (int i = 0; i < 16; i++) {
        uint8_t move = (i >= 8) ? 4 : 0;
        uint8_t sum = 0;
        for (int j = 0; j < 4; j++)
            sum += x[j][i % 8] * byte[move + j];
        (sum % 2 == 0) ? result.reset(i) : result.set(i);
    }

    return result;
    
}