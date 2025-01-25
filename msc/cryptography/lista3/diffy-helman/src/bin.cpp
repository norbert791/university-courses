#include <bin.hpp>

namespace diffyhelman {
namespace binary {
KeyPair Protocol::generate() {
  boost::multiprecision::cpp_int q = this->dist(this->mt);
  auto pubKey = this->g.exp(q);

  return KeyPair{pubKey, q};
}

galoisfield::binary::Field
Protocol::sharedSecret(boost::multiprecision::cpp_int privKey,
                       galoisfield::binary::Field pubKey) const {
  return pubKey.exp(privKey);
}

} // namespace binary
} // namespace diffyhelman
