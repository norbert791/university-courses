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

  Field c = newPolynomial({0, 1});

  Field val = c * c * c;
  Field exp = newPolynomial({6, 5});

  EXPECT_EQ(val, exp);
}

TEST(galois_field_polynomial_arithmetic, inversion) {
  Field a = newPolynomial({1, 1});

  EXPECT_EQ(a.inverse(), newPolynomial({5, 3, 4}));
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

TEST(galois_field_polynomial_df, key_exchange) {
  using namespace galoisfield::polynomial;
  using cpp_int = boost::multiprecision::cpp_int;
  using Gf3 = galoisfield::integer::Field;

  std::vector<Gf3> irreducible(
      8, galoisfield::integer::Field{cpp_int{0}, cpp_int{3}});

  irreducible[7] = Gf3{cpp_int{1}, cpp_int{3}};
  irreducible[2] = Gf3{cpp_int{2}, cpp_int{3}};
  irreducible[0] = Gf3{cpp_int{1}, cpp_int{3}};

  Field g{std::vector<Gf3>{{cpp_int{0}, cpp_int{3}}, {cpp_int{1}, cpp_int{3}}},
          irreducible};

  Field alicePub = g.exp(5);
  Field bobPub = g.exp(9);

  std::vector<Gf3> aliceCoeffs(6, Gf3{cpp_int{0}, cpp_int{3}});
  aliceCoeffs[5] = Gf3{cpp_int{1}, cpp_int{3}};

  std::vector<Gf3> bobCoeffs(5, Gf3{cpp_int{0}, cpp_int{3}});
  bobCoeffs[4] = Gf3{cpp_int{1}, cpp_int{3}};
  bobCoeffs[2] = Gf3{cpp_int{2}, cpp_int{3}};

  Field expectedPubAlice{aliceCoeffs, irreducible};
  Field expectedPubBob{bobCoeffs, irreducible};

  EXPECT_EQ(alicePub, expectedPubAlice);
  EXPECT_EQ(bobPub, expectedPubBob);

  auto sharedSecret1 = alicePub.exp(9);
  auto sharedSecret2 = bobPub.exp(5);

  const auto newGf = [](int a) { return Gf3{cpp_int{a}, cpp_int{3}}; };

  std::vector<Gf3> expectedSharedCoeffs{newGf(0), newGf(1), newGf(2),
                                        newGf(2), newGf(1), newGf(1)};
  Field expectedShared{expectedSharedCoeffs, irreducible};

  EXPECT_EQ(sharedSecret1, sharedSecret2);
  EXPECT_EQ(sharedSecret1, expectedShared);
};
