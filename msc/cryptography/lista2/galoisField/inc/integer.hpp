#ifndef GALOIS_FIELD_INTEGER_HPP
#define GALOIS_FIELD_INTEGER_HPP

#include <boost/multiprecision/cpp_int.hpp>
#include <iostream>
#include <stdexcept>

namespace galoisfield {
namespace integer {
class Field {
public:
  Field() = default;
  Field(boost::multiprecision::cpp_int val, boost::multiprecision::cpp_int base)
      : val{mod(val, base)}, base{base} {};
  Field(const Field&) = default;
  Field(Field&&) = default;
  Field& operator=(const Field& f) = default;
  Field& operator=(Field&& f) = default;

  inline Field operator+(const Field& f) const {
    auto val = (this->val + f.val) % this->base;
    return Field(val, f.base);
  }

  inline Field& operator+=(const Field& f) {
    this->val = (this->val + f.val) % this->base;
    return *this;
  }

  inline Field operator*(const Field& f) const {
    auto val = (this->val * f.val) % this->base;
    return Field(val, this->base);
  }

  inline Field operator-(const Field& f) const {
    boost::multiprecision::cpp_int v = this->mod(this->val - f.val);
    return Field(v, this->base);
  }

  inline Field operator-() const {
    boost::multiprecision::cpp_int v = this->mod(-this->val);
    return Field(v, this->base);
  }

  inline Field& operator-=(const Field& f) {
    this->val = this->mod(this->val - f.val);
    return *this;
  }

  inline Field operator/(const Field& f) const {
    auto val = f.inverse();
    const auto resVal = this->val * val;
    return Field(resVal, this->base);
  }

  inline bool operator==(const Field& f) const { return this->val == f.val; }

  inline Field exp(const boost::multiprecision::cpp_int f) const {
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

  inline boost::multiprecision::cpp_int getBase() const { return base; }
  inline boost::multiprecision::cpp_int getValue() const { return val; }

private:
  boost::multiprecision::cpp_int val{};
  boost::multiprecision::cpp_int base{};

  inline boost::multiprecision::cpp_int
  mod(const boost::multiprecision::cpp_int& val,
      const boost::multiprecision::cpp_int& base) const {
    boost::multiprecision::cpp_int temp = val % base;
    return temp < 0 ? this->base + temp : temp;
  }

  inline boost::multiprecision::cpp_int
  mod(const boost::multiprecision::cpp_int& res) const {
    return mod(res, this->base);
  }

  inline boost::multiprecision::cpp_int inverse() const {
    using cpp_int = boost::multiprecision::cpp_int;

    cpp_int m = this->base;
    cpp_int x0 = 0, x1 = 1;
    cpp_int a = this->val;

    while (a > 1) {
      if (m < 1) {
        throw std::invalid_argument("no inverse");
      }
      cpp_int q = a / m;
      cpp_int newM = a % m;
      a = m;
      m = newM;
      cpp_int newX0 = x1 - q * x0;
      x1 = x0;
      x0 = newX0;
    }

    return x1 < 0 ? x1 + this->base : x1;
  }
};
} // namespace integer
} // namespace galoisfield

#endif // GALOIS_FIELD_INTEGER_HPP
