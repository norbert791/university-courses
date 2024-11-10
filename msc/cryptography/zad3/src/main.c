#include "md5.h"
#include <bits.h>
#include <check.h>
#include <inttypes.h>
#include <limits.h>
#include <md5.h>
#include <omp.h>
#include <pcg_variants.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

static void printArray(uint8_t arr[16 * sizeof(uint32_t)]) {
  for (size_t i = 0; i < 16 * sizeof(uint32_t); i++) {
    printf("%d", (int)arr[i]);
    if (i % 8 == 0) {
      printf(" ");
    }
  }
}

static void randBytes(struct pcg_state_128* state, uint8_t arr[64]) {
  const size_t size = 64;
  for (size_t i = 0; i < size; i++) {
    arr[i] = pcg64u_random_r(state) % UINT8_MAX;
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
  static bool foundArr[NUM_THREADS];
  // TODO: unnecessaru zeroing?
  memset(foundArr, 0, sizeof(foundArr));
  static uint8_t msg1[NUM_THREADS][16 * sizeof(uint32_t)];
  static uint8_t msg2[NUM_THREADS][16 * sizeof(uint32_t)];
  static struct pcg_state_128 rngs[NUM_THREADS];
  for (size_t i = 0; i < NUM_THREADS; i++) {
    pcg64u_srandom_r(&rngs[i], time(NULL));
  }

#pragma omp parallel shared(foundArr, msg1, msg2)
  {
    bool found = false;
    while (!found) {
#pragma omp target teams distribute parallel for map(                          \
        tofrom : foundArr[0 : NUM_THREADS], msg1[0 : NUM_THREADS])

      for (size_t i = 0; i < NUM_THREADS; i++) {
        register const int id = omp_get_thread_num();
        for (size_t j = 0; j < 50; j++) {

          uint8_t randMessage[16 * sizeof(uint32_t)];
          uint8_t derivedMessage[16 * sizeof(uint32_t)];

          randBytes(&rngs[id], randMessage);
          memcpy(derivedMessage, randMessage, sizeof(randMessage));
          MD5_CTX ctx1_ = ctx1;
          md5_update(&ctx1_, randMessage);

          derivedMessage[4 * 4 + 3] += 0x80;
          derivedMessage[11 * 4 + 1] -= 0x80;
          derivedMessage[14 * 4 + 3] += 0x80;

          MD5_CTX ctx2_ = ctx2;
          md5_alter_update(&ctx2_, derivedMessage);

          if (checkCollision(words1Bytes, randMessage, words2Bytes,
                             derivedMessage)) {
            foundArr[id] = true;
            memcpy(msg1[id], randMessage, sizeof(randMessage));
            memcpy(msg2[id], derivedMessage, sizeof(derivedMessage));
          }
        }
      }

      for (size_t i = 0; i < NUM_THREADS; i++) {
#pragma omp critical
        found = found || foundArr[i];
      }
    }
  }

  for (size_t i = 0; i < NUM_THREADS; i++) {
    if (foundArr[i]) {
      printf("m1: ");
      printArray(msg1[i]);
      puts("");
      printf("m2: ");
      printArray(msg2[i]);
      puts("");
    }
  }
}
