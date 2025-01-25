#include <int.hpp>
#include <integer.hpp>

namespace diffyhelman {
namespace integer {
KeyPair Protocol::generate() {
  boost::multiprecision::cpp_int q = this->dist(this->mt);
  auto pubKey = this->g.exp(q);

  return KeyPair{pubKey, q};
}

galoisfield::integer::Field
Protocol::sharedSecret(boost::multiprecision::cpp_int privKey,
                       galoisfield::integer::Field pubKey) const {
  return pubKey.exp(privKey);
}

} // namespace integer
} // namespace diffyhelman
