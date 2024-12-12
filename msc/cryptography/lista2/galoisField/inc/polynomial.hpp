#ifndef GALOIS_FIELD
#define GALOIS_FIELD

#include <cstdint>
#include <stdexcept>
#include <vector>

#include <boost/multiprecision/cpp_int.hpp>

namespace galoisfield {
namespace polynomial {

class Field {
public:
private:
  std::vector<boost::multiprecision::cpp_int> val;
  std::vector<boost::multiprecision::cpp_int> base;
};

} // namespace polynomial
} // namespace galoisfield

#endif // GALOIS_FIELD
