#include <iostream>
#include <fstream>
#include <random>

uint8_t addNoise(uint8_t byte, double p) {
    static std::random_device rd;
    static std::mt19937 rng(rd());
    static std:: uniform_real_distribution<double> uniform(0.0, 1.0);

    bool flag = false;
    uint8_t bit = 1;
    uint8_t result = byte;

    for (size_t i = 0; i < 8; i++) {
        auto t = uniform(rng);
        if (t <= p) {
            result = result ^ bit;
            flag = true;
        }
        bit = bit << 1;
    }
    if (flag) {
        std::cout<<(int) byte<<" "<<(int) result<<std::endl;
    }
    return result;
}

int main(int argc, char* argv[]) {

    if (argc < 4) {
        std::cerr<<("No input file, output file or noise ratio specified")<<std::endl;
        return EXIT_FAILURE;
    }

    std::ifstream inputFile(argv[1], std::ios::binary | std::ios::in);

    if (!inputFile.good()) {
        std::cerr<<("Could not open input file")<<std::endl;
        return EXIT_FAILURE;
    }

    std::ofstream outputFile(argv[2], std::ios::binary | std::ios::out);

    if (!outputFile.good()) {
        std::cerr<<("Could not open output file")<<std::endl;
        return EXIT_FAILURE;
    }

    double noiseRatio = std::stod(argv[3]);

    while (!inputFile.eof()) {
        uint8_t temp;
        inputFile.read((char*)(&temp), sizeof(temp));
        temp = addNoise(temp, noiseRatio);
        outputFile.write((char*)&temp, sizeof(temp));
    }

    inputFile.close();
    outputFile.close();
    return 0;
}