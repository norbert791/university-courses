#include <cstdlib>
#include <limits>
#include <cmath>
#include "Quantizer.hpp"

std::vector<pixel> Quantizer::quantize(uint16_t numberOfColors, double epsilon) {
    if (numberOfColors < 0 || numberOfColors >= 24) {
        return pixels;
    }
    
    iteration = 0;

    initializeQuantifiers();

    while (iteration < numberOfColors) {
        perturbQuantifiers();
        lgb();
        iteration++;
    }

    std::vector<pixel> result(pixels.size(), {0,0,0});

    for (size_t i = 0; i < pixels.size(); i++) {
        result[i] = mapping[pixels[i]];
    }

    return result;
}

void Quantizer::lgb() {
    distortion = 0;
    prevDistortion = 0;

    do {
        mapping.clear();
        regionCount.clear();

        for (auto pix : pixels) {
            if (!mapping.contains(pix)) {
                uint16_t distanceSoFar = std::numeric_limits<uint16_t>::max();
                pixel bestQuantifier;

                for (auto quant : quantifiers) {
                    uint16_t dst = distance(pix, quant);
                    if (dst < distanceSoFar) {
                        bestQuantifier = quant;
                        distanceSoFar = dst;
                    }
                }
                u_int32_t temp = 0;
                mapping.insert(std::make_pair(pix, bestQuantifier));
                if (!regionCount.contains(bestQuantifier)) {
                    regionCount.insert(std::make_pair(bestQuantifier, 0));
                    temp = 0;
                }
                temp++;
            }
            else {
                pixel bestQuantifier = mapping[pix];
            }
            //Remove empty regions
        }

        prevDistortion = distortion;
        distortion = computeDistortion();

    } while ((distortion - prevDistortion) / distortion < epsilon);
}

double Quantizer::computeDistortion() {
    double result = 0.0;
    double numPixels = pixels.size();
    for (auto pix : pixels) {
        pixel quant = mapping[pix];
        distortion += std::pow(distance(pix, quant), 2) / numPixels;
    }
}


uint16_t Quantizer::distance(pixel firstPixel, pixel secondPixel) {

}