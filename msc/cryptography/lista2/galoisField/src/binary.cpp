#include "binary.hpp"
#include "boost/multiprecision/fwd.hpp"
#include <cstddef>

namespace {
inline size_t bit_width(const boost::multiprecision::cpp_int& x);
} // namespace

namespace galoisfield {
namespace binary {

Field Field::operator+(const Field& f) const {
  return Field(this->val ^ f.val, this->base);
}

Field Field::operator-(const Field& f) const { return *this + f; }

Field Field::operator*(const Field& f) const {
  boost::multiprecision::cpp_int result = 0;
  boost::multiprecision::cpp_int temp_a = this->val;

  for (size_t i = 0; i < bit_width(f.val); ++i) {
    if ((f.val >> i) & 1) {
      result ^= temp_a; // Add (XOR) temp_a if the i-th bit of b is set
    }

    // Shift temp_a (polynomial multiplication) and reduce
    if (temp_a &
        (boost::multiprecision::cpp_int(1) << (bit_width(this->base) - 1))) {
      temp_a = (temp_a << 1) ^ this->base; // Reduce if necessary
    } else {
      temp_a <<= 1;
    }
  }

  return Field(result, this->base);
}

Field Field::operator/(const Field& f) const {
  Field inv = f.inverse();
  return *this * inv;
}

Field Field::inverse() const {
  boost::multiprecision::cpp_int u = this->val, v = this->base;
  boost::multiprecision::cpp_int x1 = 1, x2 = 0;

  while (u != 1) {
    size_t shift = bit_width(u) - bit_width(v);
    if (bit_width(u) >= bit_width(v)) {
      u ^= (v << shift);
      x1 ^= (x2 << shift);
    } else {
      std::swap(u, v);
      std::swap(x1, x2);
    }
  }

  return Field(x1, this->base);
}

Field Field::exp(const boost::multiprecision::cpp_int f) const {
  Field result{1, this->base};
  Field base = *this;
  boost::multiprecision::cpp_int exp = f;

  while (exp > 0) {
    if (exp % 2 == 1) {
      result = result * base;
    }
    exp = exp / 2;
    base = base * base;
  }

  return result;
}

} // namespace binary
} // namespace galoisfield

namespace {
inline size_t bit_width(const boost::multiprecision::cpp_int& x) {
  size_t width = 0;
  boost::multiprecision::cpp_int temp = x;
  while (temp) {
    ++width;
    temp >>= 1;
  }
  return width;
}
} // namespace
