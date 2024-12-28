#include <binary.hpp>
#include <boost/multiprecision/cpp_int.hpp>
#include <gtest/gtest.h>

using namespace galoisfield::binary;

// Helper function to create a field element
Field make_field_element(boost::multiprecision::cpp_int value,
                         boost::multiprecision::cpp_int base) {
  return Field(value, base);
}

// Test addition operation
TEST(GaloisFieldBinaryTest, Addition) {
  auto base = boost::multiprecision::cpp_int(0x13); // x^4 + x + 1

  Field a = make_field_element(0xD, base);        // x^3 + x^2 + 1
  Field b = make_field_element(0xB, base);        // x^3 + x + 1
  Field expected = make_field_element(0x6, base); // x^2 + x

  Field result = a + b;
  EXPECT_EQ(result, expected);
}

// Test multiplication operation
TEST(GaloisFieldBinaryTest, Multiplication) {
  auto base = boost::multiprecision::cpp_int(0x13); // x^4 + x + 1

  Field a = make_field_element(0xD, base); // x^3 + x^2 + 1
  Field b = make_field_element(0xB, base); // x^3 + x + 1
  Field expected = make_field_element(
      0x6, base); // Reduced result from polynomial multiplication

  Field result = a * b;
  EXPECT_EQ(result, expected);
}

// Test subtraction operation
TEST(GaloisFieldBinaryTest, Subtraction) {
  auto base = boost::multiprecision::cpp_int(0x13); // x^4 + x + 1

  Field a = make_field_element(0xD, base); // x^3 + x^2 + 1
  Field b = make_field_element(0xB, base); // x^3 + x + 1
  Field expected =
      make_field_element(0x6, base); // x^2 + x (same as addition in GF(2))

  Field result = a - b;
  EXPECT_EQ(result, expected);
}

// Test division operation
TEST(GaloisFieldBinaryTest, Division) {
  auto base = boost::multiprecision::cpp_int(0x13); // x^4 + x + 1

  Field a = make_field_element(0xD, base);        // x^3 + x^2 + 1
  Field b = make_field_element(0xB, base);        // x^3 + x + 1
  Field expected = make_field_element(0xC, base); // Expected result of a / b

  Field result = a / b;
  EXPECT_EQ(result, expected);
}

// Test exponentiation operation
TEST(GaloisFieldBinaryTest, Exponentiation) {
  auto base = boost::multiprecision::cpp_int(0x13); // x^4 + x + 1

  Field a = make_field_element(0xB, base);        // x^3 + x + 1
  Field expected = make_field_element(0xC, base); // a^3 reduced modulo base

  Field result = a.exp(3);
  EXPECT_EQ(result, expected);
}

// Test inversion operation
TEST(GaloisFieldBinaryTest, Inversion) {
  auto base = boost::multiprecision::cpp_int(0x13); // x^4 + x + 1

  Field a = make_field_element(0xB, base);        // x^3 + x + 1
  Field expected = make_field_element(0x5, base); // Inverse of a in GF(2^k)

  Field result = a.inverse();
  EXPECT_EQ(result, expected);
}

int main(int argc, char** argv) {
  ::testing::InitGoogleTest(&argc, argv);
  return RUN_ALL_TESTS();
}
