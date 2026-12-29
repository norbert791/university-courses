#include "general.hpp"

namespace elipticCurve {
namespace general {
Point Point::operator+(const Point& other) const {
  // Handle infinite point cases
  if (isInfinite)
    return other;
  if (other.isInfinite)
    return *this;

  // Compute point addition based on curve equation
  if (x == other.x) {
    // Point doubling case
    if (y != other.y)
      return Point(); // Infinite point

    // Compute tangent slope
    auto lambda = (x * x * 3) / (y * 2);
    auto new_x = lambda * lambda - x * 2;
    auto new_y = lambda * (x - new_x) - y;

    return Point(new_x, new_y, a);
  }

  // Different points case
  auto lambda = (other.y - y + this->a) / (other.x - x);
  auto new_x = lambda * lambda - x - other.x;
  auto new_y = lambda * (x - new_x) - y;

  return Point(new_x, new_y, a);
}

Point Point::operator-() const { return Point(x, -this->y, a); }

Point Point::operator-(const Point& other) const { return *this + -other; }

// Scalar multiplication
Point Point::operator*(boost::multiprecision::cpp_int scalar) const {
  Point result;
  Point current = *this;

  while (scalar > 0) {
    if (scalar & 1) {
      if (result.isInfinite)
        result = current;
      else
        result = result + current;
    }
    current = current + current;
    scalar >>= 1;
  }

  return result;
}

} // namespace general
} // namespace elipticCurve