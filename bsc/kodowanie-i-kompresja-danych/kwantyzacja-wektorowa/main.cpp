#include <vector>
#include <random>
#include "TgaAdapter.hpp"
#include "Quantizer.hpp"

int main(int argc, char** argv) {

    TgaAdapter adapter;
    
    adapter.openFile("testy4/example0.tga");

    std::vector<pixel> temp = adapter.retrieve();
    Quantizer process(temp);
    
    temp = process.quantize(12, 0.001);

    adapter.persistCopy(temp, "test.tga");
    adapter.closeFile();

    return 0;
}
