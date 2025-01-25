#include <algorithm>
#include <array>
#include <cmath>
#include <tuple>

#include <boost/multiprecision/cpp_int.hpp>
#include <gtest/gtest.h>
#include <integer.hpp>

static const boost::multiprecision::cpp_int primeNumber{
    "134078079299425970995740249982058461274793658205923933777235614437217640"
    "300735469768018742981669034276900318581864860508537538828119465699464336"
    "49006084171"};

namespace {
using cpp_int = boost::multiprecision::cpp_int;
using testcase = std::tuple<cpp_int, cpp_int, cpp_int>;

testcase makeTC(const char* a, const char* b, const char* result) {
  return std::make_tuple(cpp_int{a}, cpp_int{b}, cpp_int{result});
}
} // namespace

TEST(galois_field_integer_arithmetic, addition) {
  using namespace boost::multiprecision;
  using namespace galoisfield::integer;

  std::array<testcase, 2> testcases = {
      makeTC("123456789012345678901234567890", "98765432109876543210987654321",
             "222222221122222222112222222211"),
      makeTC("112233445566778899", "998877665544332211", "1111111111111111110"),

  };

  std::for_each(testcases.begin(), testcases.end(), [](testcase t) {
    const auto& [a, b, r] = t;
    Field af{a, primeNumber};
    Field bf{b, primeNumber};
    Field rf{r, primeNumber};

    EXPECT_EQ(af + bf, rf);
  });
}

TEST(galois_field_integer_arithmetic, subtraction) {
  using namespace boost::multiprecision;
  using namespace galoisfield::integer;

  std::array<testcase, 2> testcases = {
      makeTC("98765432109876543210987654321", "123456789012345678901234567890",
             "13407807929942597099574024998205846127479365820592393377723561443"
             "72176403007354697680187429816690342769003185818648605085375385812"
             "0589667477297958759170602"),
      makeTC("998877665544332211", "112233445566778899", "886644219977553312"),

  };

  std::for_each(testcases.begin(), testcases.end(), [](testcase t) {
    const auto& [a, b, r] = t;
    Field af{a, primeNumber};
    Field bf{b, primeNumber};
    Field rf{r, primeNumber};

    EXPECT_EQ(af - bf, rf);
  });
}

TEST(galois_field_integer_arithmetic, multiplication) {
  using namespace boost::multiprecision;
  using namespace galoisfield::integer;

  std::array<testcase, 2> testcases = {
      makeTC("31415926535897932384626433832795",
             "27182818284590452353602874713526",
             "853973422267356706546355086954637031247909995660108279808885170"),
      makeTC("1298074214633706835075030044377087",
             "1298074214633706835075030044377087",
             "16849966666969148000944788645831559831790922061385176445458506055"
             "69"),

  };

  std::for_each(testcases.begin(), testcases.end(), [](testcase t) {
    const auto& [a, b, r] = t;
    Field af{a, primeNumber};
    Field bf{b, primeNumber};
    Field rf{r, primeNumber};

    EXPECT_EQ(af * bf, rf);
  });
}

TEST(galois_field_integer_arithmetic, division) {
  using namespace boost::multiprecision;
  using namespace galoisfield::integer;

  std::array<testcase, 2> testcases = {
      makeTC("27182818284590452353602874713526",
             "31415926535897932384626433832795",
             "41181530656056163885560325820853505280146052750596479855043812698"
             "40910256462042376169907164060115340745903735486897099851752344299"
             "924832880218286304636174"),
      makeTC("1298074214633706835075030044377087", "112233445566778899",
             "36223109989103360243698064678449119045834448076460499019449492269"
             "69136976440892544124811309535978363351660076498830065290600514701"
             "405417274718770398890165"),

  };

  std::for_each(testcases.begin(), testcases.end(), [](testcase t) {
    const auto& [a, b, r] = t;
    Field af{a, primeNumber};
    Field bf{b, primeNumber};
    Field rf{r, primeNumber};

    EXPECT_EQ(af / bf, rf);
  });
}

TEST(galois_field_integer_arithmetic, exponentation) {
  using namespace boost::multiprecision;
  using namespace galoisfield::integer;

  std::array<testcase, 12> testcases = {
      makeTC("2", "3", "8"),
      makeTC("5", "0", "1"),
      makeTC("7", "1", "7"),
      makeTC("10", "2", "100"),
      makeTC("123456789", "2", "643499475"),
      makeTC("2", "100", "976371285"),
      makeTC("987654321", "123456", "443640203"),
      makeTC("3", "1000000006", "1"),
      makeTC("0", "0", "1"),
      makeTC("0", "10", "0"),
      makeTC("1", "1000000007", "1"),
      makeTC("10", "1000000006", "1")};

  std::for_each(testcases.begin(), testcases.end(), [](testcase t) {
    const auto& [a, b, r] = t;
    Field af{a, cpp_int{"1000000007"}};
    Field rf{r, cpp_int{"1000000007"}};

    EXPECT_EQ(af.exp(b), rf);
  });
}

TEST(galois_field_integer_df, key_exchange) {
  using namespace boost::multiprecision;
  using namespace galoisfield::integer;

  Field g{cpp_int{5}, cpp_int{23}};

  cpp_int alicePrivate{6};
  cpp_int bobPrivate{15};

  Field alicePub = g.exp(alicePrivate);
  Field bobPub = g.exp(bobPrivate);

  Field expectedPubAlice{cpp_int{8}, cpp_int{23}};
  Field expectedPubBob{cpp_int{19}, cpp_int{23}};
  EXPECT_EQ(alicePub, expectedPubAlice);
  EXPECT_EQ(bobPub, expectedPubBob);

  auto sharedSecret1 = alicePub.exp(bobPrivate);
  auto sharedSecret2 = bobPub.exp(alicePrivate);
  Field expectedShared{cpp_int{2}, cpp_int{23}};

  EXPECT_EQ(sharedSecret1, sharedSecret2);
  EXPECT_EQ(sharedSecret1, expectedShared);
}
