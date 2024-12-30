#include "integer.hpp"
#include <algorithm>
#include <cmath>
#include <gtest/gtest.h>
#include <polynomial.hpp>
#include <vector>

namespace {
using cpp_int = boost::multiprecision::cpp_int;
using Field = galoisfield::polynomial::Field;
using Gf = galoisfield::integer::Field;

Gf newGf(cpp_int d) { return Gf{cpp_int{d}, cpp_int{7}}; }

const std::vector<Gf> irreducible{newGf(1), newGf(2), newGf(0), newGf(1)};

Field newPolynomial(std::vector<cpp_int> coeffs) {
  std::vector<Gf> coeffs_(coeffs.size());
  std::transform(coeffs.begin(), coeffs.end(), coeffs_.begin(), newGf);
  return Field{coeffs_, irreducible};
}
} // namespace

TEST(galois_field_polynomial_arithmetic, addition) {
  Field a = newPolynomial({1, 2, 3});
  Field b = newPolynomial({6, 5, 4});
  Field expected = newPolynomial({});

  EXPECT_EQ(a + b, expected);
}

TEST(galois_field_polynomial_arithmetic, subtraction) {
  Field a = newPolynomial({1, 2, 3});
  Field b = newPolynomial({6, 5, 4});
  Field expected = newPolynomial({2, 4, 6});

  EXPECT_EQ(a - b, expected);
}

TEST(galois_field_polynomial_arithmetic, multiplication) {
  Field a = newPolynomial({1, 2});
  Field b = newPolynomial({3, 4});
  Field expected = newPolynomial({3, 3, 1});

  EXPECT_EQ(a * b, expected);
}

TEST(galois_field_polynomial_arithmetic, inversion) {
  Field a = newPolynomial({1, 1});

  EXPECT_EQ(a.inverse(), newPolynomial({0, 0, 6}));
}

TEST(galois_field_polynomial_arithmetic, inversion_bin) {
  auto newGf = [](cpp_int a) { return galoisfield::integer::Field(a, 2); };
  const std::vector<Gf> base{newGf(1), newGf(1), newGf(0), newGf(0), newGf(1)};

  Field a(std::vector<Gf>{newGf(1), newGf(1), newGf(0), newGf(1)}, base);
  Field expected(std::vector<Gf>{newGf(1), newGf(0), newGf(1)}, base);

  EXPECT_EQ(a.inverse(), expected);
}

TEST(galois_field_polynomial_arithmetic, division) {
  Field a = newPolynomial({1, 2, 3});
  Field b = newPolynomial({1, 1});
  Field expected = newPolynomial({2, 2, 1});

  EXPECT_EQ(a / b, expected);
}

TEST(galois_field_polynomial_arithmetic, exponentiation) {
  Field a = newPolynomial({1, 1});
  cpp_int b = 3;
  Field expected = newPolynomial({0, 1, 3});

  EXPECT_EQ(a.exp(b), expected);
}
