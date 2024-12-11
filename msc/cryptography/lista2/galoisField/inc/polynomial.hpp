#ifndef GALOIS_FIELD
#define GALOIS_FIELD

#include <cstdint>
#include <stdexcept>

namespace GaloisField {
namespace Polynomial {
class Field {
public:
  Field(int64_t base) : base{base} {
    if (base < 2) [[unlikely]] {
      throw std::invalid_argument("Base must be greater than 1");
    }
  }

  

private:
  const int64_t base{};

  constexpr int64_t add(int64_t a, int64_t b) { return (a + b) % this->base; }
  constexpr int64_t negate(int64_t a) { return (this->base - a) % this->base; }
  constexpr int64_t sub(int64_t a, int64_t b) { return add(a, negate(b)); }
  constexpr int64_t mult(int64_t a, int64_t b) { return (a * b) % b; }
};
} // namespace Polynomial
} // namespace GaloisField

#endif // GALOIS_FIELD
