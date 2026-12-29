#include <boost/multiprecision/cpp_int.hpp>
#include <gtest/gtest.h>
#include <integer.hpp>

#include <int.hpp>

TEST(diffyhelman, integer) {
  using namespace diffyhelman::integer;
  using namespace galoisfield::integer;

  Protocol alice{Field{boost::multiprecision::cpp_int{5},
                       boost::multiprecision::cpp_int{23}},
                 boost::multiprecision::cpp_int{13}};

  Protocol bob{Field{boost::multiprecision::cpp_int{5},
                     boost::multiprecision::cpp_int{23}},
               boost::multiprecision::cpp_int{13}};

  KeyPair aliceKey = alice.generate();
  KeyPair bobKey = bob.generate();

  auto sharedSecret1 = alice.sharedSecret(aliceKey.privateKey, bobKey.pubKey);
  auto sharedSecret2 = bob.sharedSecret(bobKey.privateKey, aliceKey.pubKey);

  EXPECT_EQ(sharedSecret1, sharedSecret2);
}
