#ifndef GALOIS_FIELD
#define GALOIS_FIELD

#include "integer.hpp"
#include <vector>

#include <boost/multiprecision/cpp_int.hpp>

namespace galoisfield {
namespace polynomial {

class Field {
public:
  Field() = default;
  Field(std::vector<galoisfield::integer::Field> val,
        std::vector<galoisfield::integer::Field> base)
      : val(val), base(base) {}
  Field(const Field&) = default;
  Field(Field&&) = default;
  Field& operator=(const Field&) = default;
  Field& operator=(Field&&) = default;

  Field operator+(const Field&) const;
  Field operator*(const Field&) const;
  Field operator-(const Field&) const;
  Field operator/(const Field&) const;

  Field operator-() const;

  Field operator*(boost::multiprecision::cpp_int) const;

  Field exp(const boost::multiprecision::cpp_int) const;
  Field inverse() const;

  inline bool operator==(const Field& f) const { return f.val == val; }
  inline bool operator!=(const Field& f) const { return f.val != val; }

private:
  std::vector<galoisfield::integer::Field> val;
  std::vector<galoisfield::integer::Field> base;
};

} // namespace polynomial
} // namespace galoisfield

#endif // GALOIS_FIELD
