#include <pol.hpp>

namespace diffyhelman {
namespace polynomial {
KeyPair Protocol::generate() {
  boost::multiprecision::cpp_int q = this->dist(this->mt);
  auto pubKey = this->g.exp(q);

  return KeyPair{pubKey, q};
}

galoisfield::polynomial::Field
Protocol::sharedSecret(boost::multiprecision::cpp_int privKey,
                       galoisfield::polynomial::Field pubKey) const {
  return pubKey.exp(privKey);
}

} // namespace polynomial
} // namespace diffyhelman
