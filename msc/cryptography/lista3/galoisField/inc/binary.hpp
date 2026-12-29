#ifndef GALOIS_FIELD_BINARY_HPP
#define GALOIS_FIELD_BINARY_HPP

#include <boost/multiprecision/cpp_int.hpp>

namespace galoisfield {
namespace binary {
class Field {
public:
  Field(){};
  Field(boost::multiprecision::cpp_int val, boost::multiprecision::cpp_int base)
      : val{val}, base{base} {};

  Field(const Field&) = default;
  Field(Field&&) = default;
  Field& operator=(const Field&) = default;
  Field& operator=(Field&&) = default;

  Field operator+(const Field&) const;
  Field operator*(const Field&) const;
  Field operator-(const Field&) const;
  Field operator/(const Field&) const;

  Field exp(const boost::multiprecision::cpp_int) const;
  Field inverse() const;

  inline boost::multiprecision::cpp_int getValue() const { return val; }

  inline bool operator==(const Field& f) const { return val == f.val; }

private:
  boost::multiprecision::cpp_int val;
  boost::multiprecision::cpp_int base;
};
} // namespace binary

} // namespace galoisfield

#endif // GALOIS_FIELD_BINARY_HPP
