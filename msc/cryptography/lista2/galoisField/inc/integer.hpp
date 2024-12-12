#ifndef GALOIS_FIELD_INTEGER_HPP
#define GALOIS_FIELD_INTEGER_HPP

#include <boost/multiprecision/cpp_int.hpp>
#include <stdexcept>

namespace galoisfield {
namespace integer {
class Field {
public:
  Field(){};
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
    this->val = f.val;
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

  inline Field& operator-=(const Field& f) {
    this->val = this->mod(this->val - f.val);
    return *this;
  }

  inline Field operator/(const Field& f) const {
    auto val = f.inverse();
    return Field(val, this->base);
  }

  inline bool operator==(const Field& f) { return this->val == f.val; }

  inline Field exp(const boost::multiprecision::cpp_int f) const {
    Field result{1, this->base};
    boost::multiprecision::cpp_int exp = f;

    while (f > 0) {
      if (f % 2 == 1) {
        result = result * *this;
      }
      exp = exp / f;
      result = result * result;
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

    cpp_int t = 0, newT = 1, r = this->base, newR = this->base;

    while (newR != 0) {
      cpp_int quotient = r / newR;
      newT -= quotient * t;
      newR -= quotient * r;
      std::swap(t, newT);
      std::swap(r, newR);
    }

    if (r > 1) {
      throw std::invalid_argument("no inverse");
    }

    return this->mod(t);
  }
};
} // namespace integer
} // namespace galoisfield

#endif // GALOIS_FIELD_INTEGER_HPP
