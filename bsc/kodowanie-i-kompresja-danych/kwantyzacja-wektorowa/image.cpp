#include "image.h"

inline uint32_t pixValue(const pixel& pix) {
    uint32_t red = pix.red;
    uint32_t green = pix.green;
    uint32_t blue = pix.blue;

    return (red << 16) + (green << 8) + blue;
}

bool operator<(const pixel& left, const pixel& right) {
    return pixValue(left) > pixValue(right);
}

bool operator==(const pixel& left, const pixel& right) {
    return (left.red) == (right.red) && (left.green) == (right.green) && (left.blue) == (right.blue);
}
