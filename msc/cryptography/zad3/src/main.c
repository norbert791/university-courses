#include "md5.h"
#include <bits.h>
#include <check.h>
#include <limits.h>
#include <md5.h>
#include <omp.h>
#include <pcg_variants.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <time.h>

static void randBytes(unsigned short state[3], uint8_t arr[64]) {
  const size_t size = 64;
  for (size_t i = 0; i < size; i++) {
    arr[i] = nrand48(state) % UINT8_MAX;
  }
}

int main(void) {
  uint32_t words1[16] = {0x02dd31d1U, 0xc4eee6c5U, 0x069a3d69U, 0x5cf9af98U,
                         0x87b5ca2fU, 0xab7e4612U, 0x3e580440U, 0x897ffbb8U,
                         0x0634ad55U, 0x02b3f409U, 0x8388e483U, 0x5a417125U,
                         0xe8255108U, 0x9fc9cdf7U, 0xf2bd1dd9U, 0x5b3c3780U};

  uint32_t words2[16] = {0xd11d0b96U, 0x9c7b41dcU, 0xf497d8e4U, 0xd555655aU,
                         0xc79a7335U, 0x0cfdebf0U, 0x66f12930U, 0x8fb109d1U,
                         0x797f2775U, 0xeb5cd530U, 0xbaade822U, 0x5c15cc79U,
                         0xddcb74edU, 0x6dd3c55fU, 0xd80a9bb1U, 0xe3a7cc35U};

  uint8_t words1Bytes[16 * sizeof(uint32_t)];
  uint8_t words2Bytes[16 * sizeof(uint32_t)];

  bitsCpyWordsLittle(words1Bytes, words1, 16);
  bitsCpyWordsLittle(words2Bytes, words2, 16);

  MD5_CTX ctx1, ctx2;
  md5_init(&ctx1);
  md5_init(&ctx2);
  md5_update(&ctx1, words1Bytes);
  md5_update(&ctx2, words2Bytes);

  srand(time(NULL));

  enum { NUM_THREADS = 8 };

  omp_set_num_threads(NUM_THREADS);
  bool found = false;
  uint8_t hash1[16 * sizeof(uint32_t)];
  uint8_t hash2[16 * sizeof(uint32_t)];

  while (true) {
#pragma omp parallel loop shared(found)
    for (size_t i = 0; i < NUM_THREADS; i++) {
      uint8_t bytes1[16 * sizeof(uint32_t)];
      uint8_t bytes2[16 * sizeof(uint32_t)];
      unsigned short state[3];

      randBytes(state, bytes1);
      MD5_CTX ctx1_ = ctx1;
      md5_update(&ctx1_, bytes1);

      bytes1[4 * 4 + 3] += 0x80;
      bytes1[11 * 4 + 1] -= 0x80;
      bytes1[14 * 4 + 3] += 0x80;

      MD5_CTX ctx2_ = ctx2;
      md5_alter_update(&ctx2_, bytes2);

      if (checkCollision(words1Bytes, bytes1, words2Bytes, bytes2)) {
        puts("collision found");
#pragma omp critical {
        found = true;
        memcpy(hash1, )
      }
    }
  }
}
}
