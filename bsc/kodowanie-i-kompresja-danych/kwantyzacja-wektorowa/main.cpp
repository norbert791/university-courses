#include <vector>
#include <random>
#include <iostream>
#include "TgaAdapter.hpp"
#include "Quantizer.hpp"

int main(int argc, char** argv) {

    TgaAdapter adapter;
    
    if (argc < 4) {
        perror("Too few arguments\n");
        return EXIT_FAILURE;
    }

   if(!adapter.openFile(argv[1])) {
       perror("Read failed\n");
       return EXIT_FAILURE;
   }

    std::vector<pixel> temp = adapter.retrieve();
    Quantizer process(temp);
    
    temp = process.quantize(std::stol(argv[3]), 0.001);

    if (!adapter.persistCopy(temp, argv[2])) {
        perror("Persisting error\n");
        return EXIT_FAILURE;
    }
    adapter.closeFile();

    std::cout<<"MSE: "<<process.meanSquereError(temp)<<std::endl;
    std::cout<<"Noise: "<<process.getNoise()<<std::endl;

    return 0;
}
