#include "integer.hpp"
#include <cstddef>
#include <cstdlib>
#include <iostream>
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

inline void reduce(std::vector<galoisfield::integer::Field>& coeffs,
                   const std::vector<galoisfield::integer::Field>& base);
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
  reduce(coeffs, this->base);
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
  std::vector<integer::Field> s0 = {integer::Field(1, this->base[0].getBase())};
  std::vector<integer::Field> s1 = {integer::Field(0, this->base[0].getBase())};

  while (!r1.empty()) {
    // Handle the case where r1 becomes empty (not invertible)
    if (r1.empty()) {
      break;
    }

    // Normalize r1
    if (r1.back().getValue() == 0) {
      r1.pop_back();
      continue;
    }
    integer::Field leading_inv = r1.back().inverse();
    for (auto& coeff : r1) {
      coeff = coeff * leading_inv;
    }

    std::vector<integer::Field> quotient{};
    std::vector<integer::Field> remainder = r0;

    while (!remainder.empty() &&
           degree(remainder) >= degree(r1)) { // Check for empty remainder FIRST
      integer::Field factor = remainder.back();
      int shift =
          static_cast<int>(degree(remainder)) - static_cast<int>(degree(r1));
      if (shift < 0)
        break;

      std::vector<integer::Field> term(shift + 1,
                                       integer::Field(0, r1[0].getBase()));
      term.back() = factor;

      quotient = add(quotient, term);
      remainder = sub(remainder, mult(term, r1));
      normalize(remainder);
    }

    std::vector<integer::Field> temp_r0 = r0;
    r0 = r1;
    r1 = remainder;

    std::vector<integer::Field> temp_s0 = s0;
    s0 = s1;
    s1 = sub(temp_s0, mult(quotient, s1));
    normalize(s1);
  }

  normalize(s0);

  if (r0.empty()) {
    throw std::invalid_argument("not invertible");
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

Field Field::operator*(const boost::multiprecision::cpp_int n) const {
  std::vector<integer::Field> coeffs = this->val;
  for (auto& coeff : coeffs) {
    coeff = coeff * galoisfield::integer::Field(n, this->base[0].getBase());
  }

  return Field(coeffs, this->base);
}

Field Field::operator-() const {
  std::vector<integer::Field> coeffs = this->val;
  for (auto& coeff : coeffs) {
    coeff = -coeff;
  }

  return Field(coeffs, this->base);
}

} // namespace polynomial
} // namespace galoisfield

namespace {
inline void reduce(std::vector<galoisfield::integer::Field>& coeffs,
                   const std::vector<galoisfield::integer::Field>& base) {
  while (degree(coeffs) >= degree(base)) {
    galoisfield::integer::Field factor = coeffs.back() / base.back();
    const size_t shift = degree(coeffs) - degree(base);

    for (size_t i = 0; i < base.size(); i++) {
      coeffs[shift + i] -= factor * base[i];
    }
    normalize(coeffs);
  }
}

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
