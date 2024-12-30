#ifndef DIFFY_HELMAN_BINARY_HPP
#define DIFFY_HELMAN_BINARY_HPP

#include "boost/random/mersenne_twister.hpp"
#include "boost/random/uniform_int_distribution.hpp"
#include <boost/multiprecision/cpp_int.hpp>
#include <boost/random.hpp>
#include <polynomial.hpp>

namespace diffyhelman {
namespace polynomial {
struct KeyPair {
  galoisfield::polynomial::Field pubKey;
  boost::multiprecision::cpp_int privateKey;
};

class Protocol {
public:
  Protocol(galoisfield::polynomial::Field g, boost::multiprecision::cpp_int q)
      : g{g}, q{q}, dist{boost::random::uniform_int_distribution<
                        boost::multiprecision::cpp_int>(0, q)} {}

  KeyPair generate();
  galoisfield::polynomial::Field
  sharedSecret(boost::multiprecision::cpp_int privKey,
               galoisfield::polynomial::Field pubKey) const;

private:
  galoisfield::polynomial::Field g;
  boost::multiprecision::cpp_int q;
  boost::random::mt19937 mt{};
  boost::random::uniform_int_distribution<boost::multiprecision::cpp_int>
      dist{};
};
} // namespace polynomial
} // namespace diffyhelman

#endif // DIFFY_HELMAN_BINARY_HPP
