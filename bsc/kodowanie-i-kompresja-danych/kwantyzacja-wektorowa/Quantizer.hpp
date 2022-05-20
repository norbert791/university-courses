#ifndef QUANTIZER_HPP
#define QUANTIZER_HPP

#include <vector>
#include <map>
#include <unordered_map>
#include <random>
#include "image.h"

class Quantizer {
    public:
        [[nodiscard]] std::vector<pixel> quantize(uint16_t numberOfColors, double epsilon);
        Quantizer(std::vector<pixel> pixel);
    private:
        std::vector<pixel> pixels;
        std::vector<pixel> quantifiers;
        std::map<pixel,pixel> mapping;
        std::map<pixel, uint64_t> regionCount;
        uint32_t iteration = 0;
        double epsilon = 0.0;
        double distortion = 0.0;
        double prevDistortion = 0.0;
        std::default_random_engine rng;
        

        void lgb();
        void perturbQuantifiers();
        void initializeQuantifiers();
        double computeDistortion();
        uint16_t distance(pixel firstPixel, pixel secondPixel);
};
#endif