#include <cstdlib>
#include <limits>
#include <cmath>
#include <iterator>
#include <algorithm>
#include <iostream>
#include "Quantizer.hpp"

struct pixelProxy {
    uint_fast32_t red;
    uint_fast32_t green;
    uint_fast32_t blue;

    pixelProxy() = default;

    pixelProxy(const pixel& p1) {
        red = p1.red;
        green = p1.green;
        blue = p1.blue;
    }

    void add(const pixel& p1) {
        red += p1.red;
        green += p1.green;
        blue += p1.blue;
    }

    void div(uint64_t number) {
        red /= number;
        green /= number;
        blue /= number;
    }
};

pixel convert(pixelProxy p) {
    return {(u_int8_t)(p.red), (u_int8_t)(p.green), (u_int8_t)(p.blue)};
}

void computeCentroids(const std::map<pixel, pixelProxy>& centroids, std::vector<pixel>& quantifs) {
    
    quantifs.clear();
    for (auto iter : centroids) {
        quantifs.push_back(convert(iter.second));
    }

}

Quantizer::Quantizer(std::vector<pixel> pixels){
    std::random_device rd;
    this->pixels = pixels;
};

double Quantizer::getNoise() const{
    return distortion / mse;
}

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
       // std::cout<<"Iteration: "<<iteration<<std::endl;
    }

    std::vector<pixel> result(pixels.size(), {0,0,0});

    for (size_t i = 0; i < pixels.size(); i++) {
        result[i] = mapping[pixels[i]];
    }

    //std::cout<<regionCount.size()<<std::endl;
    return result;
}

void Quantizer::lgb() {
    distortion = 0;
    prevDistortion = 0;
    std::map<pixel, pixelProxy> quantifierToCentroid;
    bool anotherIteration = true;

    while (anotherIteration) {
        
        mapping.clear();
        regionCount.clear();
        quantifierToCentroid.clear();

        for (auto pix : pixels) {
            if (!mapping.contains(pix)) {
                double distanceSoFar = std::numeric_limits<double>::max();
                pixel bestQuantifier;

                for (auto quant : quantifiers) {
                    uint16_t dst = distance(pix, quant);
                    if (dst < distanceSoFar) {
                        bestQuantifier = quant;
                        distanceSoFar = dst;
                    }
                }
                mapping.insert(std::make_pair(pix, bestQuantifier));
                if (!regionCount.contains(bestQuantifier)) {
                    regionCount.insert(std::make_pair(bestQuantifier, 1));
                    pixelProxy pProxTemp = {bestQuantifier};
                    quantifierToCentroid.insert(std::make_pair(bestQuantifier, pProxTemp));
                }
                else {
                    quantifierToCentroid[bestQuantifier].add(pix);
                    regionCount[bestQuantifier]++;
                }
            }
            else {
                pixel bestQuantifier = mapping[pix];
                regionCount[bestQuantifier]++;
            }
        }
         //Remove empty regions
        if (removeEmptyRegions()) {
            continue;
          //  std::cout<<"Empty regions removed"<<std::endl;
        }

        prevDistortion = distortion;
        distortion = computeDistortion();
       
      //  std::cout<<"Computing centroids"<<std::endl;
        if ((distortion - prevDistortion) / distortion < epsilon) {
            for (auto pix : quantifierToCentroid) {
                pix.second.div(regionCount[pix.first]);
            }
            computeCentroids(quantifierToCentroid, this->quantifiers);
        } else {
            anotherIteration = false;
        }
       // std::cout<<"Empty regions before leave: "<<regionCount.size()<<std::endl;
    }
}

double Quantizer::meanSquereError(const std::vector<pixel>& encoded) {
    double result = 0;
    for (size_t i = 0; i < encoded.size(); i++) {
        double temp = distance(encoded[i], pixels[i]);
        result += temp * temp;
    }

    result /= encoded.size();
    mse = result;
    return result;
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


double Quantizer::distance(pixel firstPixel, pixel secondPixel) {
    return abs(firstPixel.red - 1.0 * secondPixel.red) + abs(firstPixel.green - 1.0 * secondPixel.green)
            + abs(firstPixel.blue - 1.0 * secondPixel.blue);
}

void Quantizer::perturbQuantifiers() {
    
    std::uniform_int_distribution<uint8_t> uniform(0,255);

    std::vector<pixel> newQuantifiers;

    for (auto pix : quantifiers) {
        pixel temp = {uniform(rng), uniform(rng), uniform(rng)};
        temp.red += pix.red;
        temp.green += pix.green;
        temp.blue += pix.blue;
        newQuantifiers.push_back(temp);
    }
    
    quantifiers.insert(quantifiers.end(), std::make_move_iterator(newQuantifiers.begin()), std::make_move_iterator(newQuantifiers.end()));
    newQuantifiers.clear();
    //std::cout<<"Quantifiers "<<quantifiers.size()<<std::endl;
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

    pixel result = {(uint8_t)std::floor(meanRed), (uint8_t)std::floor(meanGreen), (uint8_t) std::floor(meanBlue)};
    quantifiers.push_back(result);
    
    for (auto pix : pixels) {
        mapping.insert(std::make_pair(pix, result));
    }
}

bool Quantizer::removeEmptyRegions() {
    bool result = false;
    std::vector<pixel> marked;
    std::vector<pixel> good;
    for (auto pix : quantifiers) {
        if (!regionCount.contains(pix)) {
            marked.push_back(pix);
            result = true;
            break;
        }
    }
    if (!result) {
        return false;
    }
    for (auto pix : marked) {
        
        auto pr = std::max_element(regionCount.begin(), regionCount.end(), [](const auto& x, const auto& y){
           return x.second < y.second;
        });
        auto pr2 = std::find_if(mapping.begin(), mapping.end(), [&](const auto& x){return x.second == pr->first && !(x.first == pr->first);});
        good.push_back(pr2->first);
        regionCount[pr->first] = 0;
    
        auto index =  std::find(quantifiers.begin(), quantifiers.end(), pix);
        quantifiers.erase(index);
    }
    //std::cout<<"Before insert empty "<<quantifiers.size()<<std::endl;
    quantifiers.insert(quantifiers.end(), std::make_move_iterator(good.begin()), std::make_move_iterator(good.end()));
    //std::cout<<"After removing empty: "<<quantifiers.size()<<std::endl;

    return true;
}