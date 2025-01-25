#ifndef DIFFY_HELMAN_BINARY_HPP
#define DIFFY_HELMAN_BINARY_HPP

#include "boost/random/mersenne_twister.hpp"
#include "boost/random/uniform_int_distribution.hpp"
#include <boost/multiprecision/cpp_int.hpp>
#include <boost/random.hpp>
#include <integer.hpp>

namespace diffyhelman {
namespace integer {
struct KeyPair {
  galoisfield::integer::Field pubKey;
  boost::multiprecision::cpp_int privateKey;
};

class Protocol {
public:
  Protocol(galoisfield::integer::Field g, boost::multiprecision::cpp_int q)
      : g{g}, q{q}, dist{boost::random::uniform_int_distribution<
                        boost::multiprecision::cpp_int>(0, q)} {}

  KeyPair generate();
  galoisfield::integer::Field
  sharedSecret(boost::multiprecision::cpp_int privKey,
               galoisfield::integer::Field pubKey) const;

private:
  galoisfield::integer::Field g;
  boost::multiprecision::cpp_int q;
  boost::random::mt19937 mt{};
  boost::random::uniform_int_distribution<boost::multiprecision::cpp_int>
      dist{};
};
} // namespace integer
} // namespace diffyhelman

#endif // DIFFY_HELMAN_BINARY_HPP
