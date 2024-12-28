#include "binary.hpp"
#include <boost/multiprecision/cpp_int.hpp>
#include <gtest/gtest.h>

using namespace galoisfield::binary;

// Helper function to create a field element
Field make_field_element(boost::multiprecision::cpp_int value,
                         boost::multiprecision::cpp_int base) {
  return Field(value, base);
}

// Test addition operation
TEST(galois_field_binary_arithmetic, addition) {
  auto base = boost::multiprecision::cpp_int("0b10011"); // x^4 + x + 1

  Field a = make_field_element(0b1101, base);        // x^3 + x^2 + 1
  Field b = make_field_element(0b1011, base);        // x^3 + x + 1
  Field expected = make_field_element(0b0110, base); // x^2 + x

  Field result = a + b;
  EXPECT_EQ(result, expected);
}

// Test multiplication operation
TEST(galois_field_binary_arithmetic, multiplication) {
  auto base = boost::multiprecision::cpp_int("0b10011"); // x^4 + x + 1

  Field a = make_field_element(0b1101, base); // x^3 + x^2 + 1
  Field b = make_field_element(0b1011, base); // x^3 + x + 1
  Field expected = make_field_element(
      0b1110, base); // Reduced result from polynomial multiplication

  Field result = a * b;
  EXPECT_EQ(result, expected);
}

// Test subtraction operation
TEST(galois_field_binary_arithmetic, subtraction) {
  auto base = boost::multiprecision::cpp_int("0b10011"); // x^4 + x + 1

  Field a = make_field_element(0b1101, base); // x^3 + x^2 + 1
  Field b = make_field_element(0b1011, base); // x^3 + x + 1
  Field expected =
      make_field_element(0b0110, base); // x^2 + x (same as addition in GF(2))

  Field result = a - b;
  EXPECT_EQ(result, expected);
}

// Test division operation
TEST(galois_field_binary_arithmetic, division) {
  auto base = boost::multiprecision::cpp_int("0b10011"); // x^4 + x + 1

  Field a = make_field_element(0b1101, base);        // x^3 + x^2 + 1
  Field b = make_field_element(0b1011, base);        // x^3 + x + 1
  Field expected = make_field_element(0b1001, base); // Expected result of a / b

  Field result = a / b;
  EXPECT_EQ(result, expected);
}

// Test exponentiation operation
TEST(galois_field_binary_arithmetic, exponentation) {
  auto base = boost::multiprecision::cpp_int("0b10011"); // x^4 + x + 1

  Field a = make_field_element(0b1011, base);        // x^3 + x + 1
  Field expected = make_field_element(0b0010, base); // a^3 reduced modulo base

  Field result = a.exp(3);
  EXPECT_EQ(result, expected);
}

// Test inversion operation
TEST(galois_field_binary_arithmetic, inversion) {
  auto base = boost::multiprecision::cpp_int("0b10011"); // x^4 + x + 1

  Field a = make_field_element(0b1011, base);        // x^3 + x + 1
  Field expected = make_field_element(0b0111, base); // Inverse of a in GF(2^k)

  Field result = a.inverse();
  EXPECT_EQ(result, expected);
}
