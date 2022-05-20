#ifndef QUANTIZER_HPP
#define QUANTIZER_HPP

#include <vector>
#include <map>
#include <unordered_map>
#include <random>
#include "image.h"

namespace std {
    template<> struct hash<pixel> {
        std::size_t operator()(const pixel &f) const {
            uint32_t r = f.red;
            uint32_t g = f.green;
            uint32_t b = f.blue;
            uint32_t val = (r << 16) + (g << 8) + (b);
            return std::hash<int>{}(val);
        }  
    };
}

class Quantizer {
    public:
        [[nodiscard]] std::vector<pixel> quantize(uint16_t numberOfColors, double epsilon);
        Quantizer(std::vector<pixel> pixel);
        double meanSquereError(const std::vector<pixel>& encoded);
        double getNoise() const;
    private:
        std::vector<pixel> pixels;
        std::vector<pixel> quantifiers;
        std::unordered_map<pixel, pixel> mapping;
        std::unordered_map<pixel, uint64_t> regionCount;
        uint32_t iteration = 0;
        double epsilon = 0.0;
        double distortion = 0.0;
        double prevDistortion = 0.0;
        double mse = 0.0;
        std::mt19937 rng{(unsigned) std::chrono::system_clock::now().time_since_epoch().count()};
    
        void lgb();
        void perturbQuantifiers();
        void initializeQuantifiers();
        bool removeEmptyRegions();
        double computeDistortion();
        double distance(pixel firstPixel, pixel secondPixel);
};
#endif