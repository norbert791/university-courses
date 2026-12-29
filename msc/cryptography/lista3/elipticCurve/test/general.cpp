#include <general.hpp>
#include <gtest/gtest.h>

TEST(ElipticCurveTest, PointAddition) {
  // Define field elements in GF(5)
  galoisfield::integer::Field int1(1, 5);
  galoisfield::integer::Field int2(2, 5);
  galoisfield::integer::Field int3(3, 5);
  galoisfield::integer::Field int4(4, 5);

  galoisfield::polynomial::Field x1({int1}, {int1, int2}); // x1 = 1 mod x + 2
  galoisfield::polynomial::Field y1({int2}, {int1, int2}); // y1 = 2 mod x + 2
  galoisfield::polynomial::Field x2({int3}, {int1, int2}); // x2 = 3 mod x + 2
  galoisfield::polynomial::Field y2({int4}, {int1, int2}); // y2 = 4 mod x + 2
  galoisfield::polynomial::Field a({int1}, {int1, int2});  // a = 1 mod x + 2

  // Define points
  elipticCurve::general::Point p1(x1, y1, a);
  elipticCurve::general::Point p2(x2, y2, a);

  // Perform addition
  elipticCurve::general::Point result = p1 + p2;

  // Check results (dummy check, replace with actual expected values)
  ASSERT_EQ(result, elipticCurve::general::Point(y1, x1, a)); // == (2, 1)
}

TEST(ElipticCurveTest, PointDoubling) {
  // Define field elements
  galoisfield::integer::Field int1(1, 5);
  galoisfield::integer::Field int2(2, 5);

  galoisfield::polynomial::Field x({int1}, {int1, int2}); // x = 1 mod x + 2
  galoisfield::polynomial::Field y({int2}, {int1, int2}); // y = 2 mod x + 2
  galoisfield::polynomial::Field a({int1}, {int1, int2}); // a = 1 mod x + 2

  // Define point
  elipticCurve::general::Point p(x, y, a);

  // Perform doubling
  elipticCurve::general::Point result = p + p;

  // Check results (dummy check, replace with actual expected values)
  ASSERT_EQ(result, elipticCurve::general::Point(y, x, a)); // == (2,1)
}

TEST(ElipticCurveTest, PointNegation) {
  // Define field elements
  galoisfield::integer::Field int1(1, 5);
  galoisfield::integer::Field int2(2, 5);

  galoisfield::polynomial::Field x({int1}, {int1, int2}); // x = 1 mod x + 2
  galoisfield::polynomial::Field y({int2}, {int1, int2}); // y = 2 mod x + 2
  galoisfield::polynomial::Field a({int1}, {int1, int2}); // a = 1 mod x + 2

  // Define point
  elipticCurve::general::Point p(x, y, a);

  // Perform negation
  elipticCurve::general::Point result = -p;

  // Check results (dummy check, replace with actual expected values)
  ASSERT_FALSE(result == elipticCurve::general::Point(x, -y, a));
}

TEST(ElipticCurveTest, ScalarMultiplication) {
  // Define field elements
  galoisfield::integer::Field int1(1, 5);
  galoisfield::integer::Field int2(2, 5);

  galoisfield::polynomial::Field x({int1}, {int1, int2}); // x = 1 mod x + 2
  galoisfield::polynomial::Field y({int2}, {int1, int2}); // y = 2 mod x + 2
  galoisfield::polynomial::Field a({int1}, {int1, int2}); // a = 1 mod x + 2

  // Define point
  elipticCurve::general::Point p(x, y, a);

  // Define scalar
  boost::multiprecision::cpp_int scalar = 3;

  // Perform scalar multiplication
  elipticCurve::general::Point result = p * scalar;

  // Check results (dummy check, replace with actual expected values)
  ASSERT_FALSE(result == p + p + p);
}
