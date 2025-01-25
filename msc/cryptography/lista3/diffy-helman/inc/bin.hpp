#ifndef DIFFY_HELMAN_BINARY_HPP
#define DIFFY_HELMAN_BINARY_HPP

#include "boost/random/mersenne_twister.hpp"
#include "boost/random/uniform_int_distribution.hpp"
#include <binary.hpp>
#include <boost/multiprecision/cpp_int.hpp>
#include <boost/random.hpp>

namespace diffyhelman {
namespace binary {
struct KeyPair {
  galoisfield::binary::Field pubKey;
  boost::multiprecision::cpp_int privateKey;
};

class Protocol {
public:
  Protocol(galoisfield::binary::Field g, boost::multiprecision::cpp_int q)
      : g{g}, q{q}, dist{boost::random::uniform_int_distribution<
                        boost::multiprecision::cpp_int>(0, q)} {}

  KeyPair generate();
  galoisfield::binary::Field
  sharedSecret(boost::multiprecision::cpp_int privKey,
               galoisfield::binary::Field pubKey) const;

private:
  galoisfield::binary::Field g;
  boost::multiprecision::cpp_int q;
  boost::random::mt19937 mt{};
  boost::random::uniform_int_distribution<boost::multiprecision::cpp_int>
      dist{};
};
} // namespace binary
} // namespace diffyhelman

#endif // DIFFY_HELMAN_BINARY_HPP
