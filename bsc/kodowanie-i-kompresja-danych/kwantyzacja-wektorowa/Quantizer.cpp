#include <cstdlib>
#include <limits>
#include <cmath>
#include <iterator>
#include "Quantizer.hpp"

Quantizer::Quantizer(std::vector<pixel> pixels){
    std::random_device rd;
    this->pixels = pixels;
};

[[nodiscard]] std::vector<pixel> Quantizer::quantize(uint16_t numberOfColors, double epsilon) {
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
                uint32_t temp = regionCount[bestQuantifier];
                temp++;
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
        result += std::pow(distance(pix, quant), 2) / numPixels;
    }
    return result;
}


uint16_t Quantizer::distance(pixel firstPixel, pixel secondPixel) {
    return abs(firstPixel.red - 1.0 * secondPixel.red) + abs(firstPixel.green - 1.0 * secondPixel.green)
            + abs(firstPixel.blue - 1.0 * firstPixel.blue);
}

void Quantizer::perturbQuantifiers() {
    
    std::uniform_int_distribution<> uniform(0,255);

    std::vector<pixel> newQuantifiers(quantifiers.size());

    for (auto pix : quantifiers) {
        pixel temp = {uniform(rng), uniform(rng), uniform(rng)};
        temp.red = ((temp.red + pix.red) % 256) + ((temp.green + pix.green) % 256) + ((temp.blue + pix.blue) % 256);
        newQuantifiers.push_back(std::move(temp));
    }
    
    quantifiers.insert(quantifiers.end(), std::make_move_iterator(quantifiers.begin()), std::make_move_iterator(quantifiers.end()));
    newQuantifiers.clear();
}

void Quantizer::initializeQuantifiers() {
    quantifiers.clear();
    mapping.clear();

    double meanRed = 0;
    double meanGreen = 0;
    double meanBlue = 0;

    for (auto pix : pixels) {
        meanRed += pix.red;
        meanGreen += pix.green;
        meanBlue += pix.blue;
    }

    meanRed /= pixels.size();
    meanGreen /= pixels.size();
    meanBlue /= pixels.size();

    pixel result = {(uint8_t) std::floor(meanRed) + (uint8_t) std::floor(meanGreen) + (uint8_t) std::floor(meanBlue)};
    quantifiers.push_back(result);
    
    for (auto pix : pixels) {
        mapping.insert(std::make_pair(pix, result));
    }
}