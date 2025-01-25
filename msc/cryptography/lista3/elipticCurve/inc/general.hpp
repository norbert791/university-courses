#ifndef ELIPICT_CURVE_POLYNOMIAL_HPP
#define ELIPICT_CURVE_POLYNOMIAL_HPP

#include <boost/multiprecision/cpp_int.hpp>
#include <polynomial.hpp>

namespace elipticCurve {
namespace general {
class Point {
public:
  Point() : isInfinite{true} {};
  Point(galoisfield::polynomial::Field x, galoisfield::polynomial::Field y,
        galoisfield::polynomial::Field a)
      : x{x}, y{y}, a{a}, isInfinite{false} {};

  Point(const Point&) = default;
  Point(Point&&) = default;
  Point& operator=(const Point&) = default;
  Point& operator=(Point&&) = default;

  Point operator+(const Point&) const;
  Point operator-(const Point&) const;
  Point operator-() const;
  Point operator*(const boost::multiprecision::cpp_int) const;

  inline bool operator==(const Point& p) const {
    return x == p.x && y == p.y && isInfinite == p.isInfinite;
  }

private:
  galoisfield::polynomial::Field x{};
  galoisfield::polynomial::Field y{};
  galoisfield::polynomial::Field a{};
  bool isInfinite{};
};
} // namespace general
} // namespace elipticCurve

#endif // ELIPICT_CURVE_POLYNOMIAL_HPP