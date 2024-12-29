#include "integer.hpp"
#include <cstddef>
#include <cstdlib>
#include <polynomial.hpp>
#include <stdexcept>
#include <vector>

namespace {
inline size_t degree(const std::vector<galoisfield::integer::Field>& v);
inline void normalize(std::vector<galoisfield::integer::Field>& v);

inline std::vector<galoisfield::integer::Field>
div(const std::vector<galoisfield::integer::Field>& v1,
    const std::vector<galoisfield::integer::Field>& v2);

inline std::vector<galoisfield::integer::Field>
mult(const std::vector<galoisfield::integer::Field>& v1,
     const std::vector<galoisfield::integer::Field>& v2);

inline std::vector<galoisfield::integer::Field>
sub(const std::vector<galoisfield::integer::Field>& v1,
    const std::vector<galoisfield::integer::Field>& v2);

inline std::vector<galoisfield::integer::Field>
add(const std::vector<galoisfield::integer::Field>& v1,
    const std::vector<galoisfield::integer::Field>& v2);
} // namespace

namespace galoisfield {
namespace polynomial {

Field Field::operator+(const Field& f) const {
  Field result{add(this->val, f.val), this->base};
  normalize(result.val);

  return result;
}

Field Field::operator-(const Field& f) const {
  Field result{sub(this->val, f.val), f.base};
  normalize(result.val);

  return result;
}

Field Field::operator*(const Field& f) const {
  std::vector coeffs = mult(this->val, f.val);
  normalize(coeffs);

  // Compute modulo of the multiplication
  while (degree(coeffs) >= degree(this->base)) {
    integer::Field factor = coeffs.back() / this->base.back();
    const size_t shift = degree(coeffs) - degree(this->base);
    for (size_t i = 0; i < this->base.size(); i++) {
      coeffs[shift + i] -= factor * this->base[i];
    }
    while (!coeffs.empty() &&
           coeffs.back() == integer::Field(0, factor.getBase())) {
      coeffs.pop_back();
    }
  }

  normalize(coeffs);

  return Field(coeffs, this->base);
}

Field Field::operator/(const Field& f) const {
  const auto inv = f.inverse();
  return *this * inv;
}

Field Field::inverse() const {
  std::vector<integer::Field> r0 = this->val;
  std::vector<integer::Field> r1 = this->base;
  std::vector<integer::Field> s0 =
      std::vector<integer::Field>{{integer::Field(1, this->base[0].getBase())}};
  std::vector<integer::Field> s1 =
      std::vector<integer::Field>{{integer::Field(0, this->base[0].getBase())}};
  std::vector<integer::Field> t0 = s1;
  std::vector<integer::Field> t1 = s0;

  while (!r1.empty()) {
    const auto quotient = div(r0, r1);
    const auto oldR0 = r0;
    r0 = r1;
    auto temp = mult(quotient, r1);
    r1 = sub(oldR0, mult(quotient, r1));
    normalize(r1);
    const auto oldS0 = s0;
    s0 = s1;
    s1 = sub(oldS0, mult(quotient, s1));
    normalize(s1);
    const auto oldT0 = t0;
    t0 = t1;
    t1 = sub(oldT0, mult(quotient, t1));
    normalize(t1);
  }

  normalize(s0);

  if (degree(r0) > 0 || r0.empty() || r0[0].getValue() != 1) {
    throw std::invalid_argument("not invertable");
  }

  return Field(s0, this->base);
}

Field Field::exp(const boost::multiprecision::cpp_int f) const {
  if (this->val.size() == 0) {
    if (!f.is_zero()) {
      return Field{{}, this->base};
    } else {
      const boost::multiprecision::cpp_int base = this->base[0].getBase();
      return Field{{integer::Field(1, base)}, this->base};
    }
  }

  Field result{{integer::Field(1, this->base[0].getBase())}, this->base};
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

} // namespace polynomial
} // namespace galoisfield

namespace {
inline size_t degree(const std::vector<galoisfield::integer::Field>& v) {
  return v.size() > 0 ? v.size() - 1 : 0;
}

inline void normalize(std::vector<galoisfield::integer::Field>& v) {
  while (!v.empty() && v.back().getValue() == 0) {
    v.pop_back();
  }
}

inline std::vector<galoisfield::integer::Field>
div(const std::vector<galoisfield::integer::Field>& v1,
    const std::vector<galoisfield::integer::Field>& v2) {
  using namespace galoisfield;

  if (v2.size() == 0 || (degree(v2) == 0 && v2[0].getValue() == 0)) {
    throw std::invalid_argument("division by 0 prohibited");
  }

  if (degree(v2) == 0) {
    std::vector<integer::Field> quotient(v1.size(),
                                         integer::Field(0, v2[0].getBase()));
    for (size_t i = 0; i < v1.size(); ++i) {
      quotient[i] = v1[i] / v2[0];
    }
    return quotient;
  }

  std::vector<integer::Field> quotient{};
  std::vector<integer::Field> remainder = v1;

  while (degree(remainder) >= degree(v2)) {
    integer::Field factor = remainder.back() / v2.back();
    size_t shift = degree(remainder) - degree(v2);

    std::vector<integer::Field> term(shift + 1,
                                     integer::Field(0, v2[0].getBase()));
    term.back() = factor;

    quotient = add(quotient, term);
    remainder = sub(remainder, mult(term, v2));
    normalize(remainder);
  }

  normalize(quotient);
  return quotient;
}

inline std::vector<galoisfield::integer::Field>
mult(const std::vector<galoisfield::integer::Field>& v1,
     const std::vector<galoisfield::integer::Field>& v2) {
  if (v1.size() == 0 || v2.size() == 0) {
    return {};
  }
  boost::multiprecision::cpp_int base = v1[0].getBase();

  std::vector coeffs(v1.size() + v2.size() - 1,
                     galoisfield::integer::Field(0, base));
  for (size_t i = 0; i < v1.size(); i++) {
    for (size_t j = 0; j < v2.size(); j++) {
      coeffs[i + j] += v1[i] * v2[j];
    }
  }

  return coeffs;
}

inline std::vector<galoisfield::integer::Field>
sub(const std::vector<galoisfield::integer::Field>& v1,
    const std::vector<galoisfield::integer::Field>& v2) {

  bool swaped = false;
  if (v1.size() < v2.size()) {
    swaped = true;
  }

  const std::vector<galoisfield::integer::Field>& shorter =
      v1.size() < v2.size() ? v1 : v2;
  const std::vector<galoisfield::integer::Field>& longer =
      v1.size() >= v2.size() ? v1 : v2;

  std::vector<galoisfield::integer::Field> result{longer};
  // TODO: use std::transform?
  for (size_t i = 0; i < shorter.size(); i++) {
    result[i] -= shorter[i];
    result[i] = swaped ? -result[i] : result[i];
  }

  return result;
}

inline std::vector<galoisfield::integer::Field>
add(const std::vector<galoisfield::integer::Field>& v1,
    const std::vector<galoisfield::integer::Field>& v2) {
  const std::vector<galoisfield::integer::Field>& shorter =
      v1.size() < v2.size() ? v1 : v2;
  const std::vector<galoisfield::integer::Field>& longer =
      v1.size() >= v2.size() ? v1 : v2;

  std::vector<galoisfield::integer::Field> result{longer};
  // TODO: use std::transform?
  for (size_t i = 0; i < shorter.size(); i++) {
    result[i] += shorter[i];
  }

  return result;
}

} // namespace
