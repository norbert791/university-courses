#ifndef GALOIS_FIELD_INTEGER_HPP
#define GALOIS_FIELD_INTEGER_HPP

#include <boost/multiprecision/cpp_int.hpp>
#include <stdexcept>

namespace galoisfield {
namespace integer {
class Field {
public:
  Field(boost::multiprecision::cpp_int val, boost::multiprecision::cpp_int base)
      : val{mod(val, base)}, base{base} {};
  Field(const Field&) = default;
  Field(Field&&) = default;
  Field& operator=(const Field& f) {
    this->val = f.val;
    return *this;
  };
  Field& operator=(const Field&& f) {
    this->val = std::move(f.val);
    return *this;
  }

  inline Field operator+(const Field& f) {
    auto val = (this->val + f.val) % this->base;
    return Field(val, f.base);
  }

  inline Field operator*(const Field& f) {
    auto val = (this->val * f.val) % this->base;
    return Field(val, this->base);
  }

  inline Field operator-(const Field& f) {
    boost::multiprecision::cpp_int v = this->mod(this->val - f.val);
    return Field(v, this->base);
  }

  inline Field& operator-=(const Field& f) {
    this->val = this->mod(this->val - f.val);
    return *this;
  }

  inline Field operator/(const Field& f) {
    auto val = f.inverse();
    return Field(val, this->base);
  }

  inline Field exp(const Field& f) {
    Field result{1, this->base};
    Field exp = f;

    while (exp.val > 0) {
      if (exp.val % 2 == 1) {
        result = result * *this;
      }
      exp = exp / Field(2, this->base);
      result = result * result;
    }

    return result;
  }

private:
  boost::multiprecision::cpp_int val{};
  const boost::multiprecision::cpp_int base{};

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
