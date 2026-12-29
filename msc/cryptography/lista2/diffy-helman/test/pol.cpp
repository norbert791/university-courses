#include "integer.hpp"
#include <boost/multiprecision/cpp_int.hpp>
#include <gtest/gtest.h>
#include <pol.hpp>
#include <polynomial.hpp>

TEST(diffyhelman, polynomial) {
  using namespace diffyhelman::polynomial;
  using namespace galoisfield::polynomial;
  using cpp_int = boost::multiprecision::cpp_int;
  using Gf3 = galoisfield::integer::Field;

  std::vector<Gf3> gCoeffs(8,
                           galoisfield::integer::Field{cpp_int{0}, cpp_int{3}});

  gCoeffs[7] = Gf3{cpp_int{1}, cpp_int{3}};
  gCoeffs[1] = Gf3{cpp_int{1}, cpp_int{3}};
  gCoeffs[0] = Gf3{cpp_int{1}, cpp_int{3}};

  Field g{std::vector<Gf3>{{cpp_int{0}, cpp_int{3}}, {cpp_int{1}, cpp_int{3}}},
          gCoeffs};

  Protocol alice{g, boost::multiprecision::cpp_int{5}};

  Protocol bob{g, boost::multiprecision::cpp_int{9}};

  KeyPair aliceKey = alice.generate();
  KeyPair bobKey = bob.generate();

  auto sharedSecret1 = alice.sharedSecret(aliceKey.privateKey, bobKey.pubKey);
  auto sharedSecret2 = bob.sharedSecret(bobKey.privateKey, aliceKey.pubKey);

  EXPECT_EQ(sharedSecret1, sharedSecret2);
}
