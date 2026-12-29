#include <bin.hpp>
#include <binary.hpp>
#include <boost/multiprecision/cpp_int.hpp>
#include <gtest/gtest.h>

TEST(diffyhelman, binary) {
  using namespace diffyhelman::binary;
  using namespace galoisfield::binary;
  using cpp_int = boost::multiprecision::cpp_int;

  Field g{cpp_int{1}, cpp_int{0x13}};

  Protocol alice{g, boost::multiprecision::cpp_int{7}};

  Protocol bob{g, boost::multiprecision::cpp_int{7}};

  KeyPair aliceKey = alice.generate();
  KeyPair bobKey = bob.generate();

  auto sharedSecret1 = alice.sharedSecret(aliceKey.privateKey, bobKey.pubKey);
  auto sharedSecret2 = bob.sharedSecret(bobKey.privateKey, aliceKey.pubKey);

  EXPECT_EQ(sharedSecret1, sharedSecret2);
};
