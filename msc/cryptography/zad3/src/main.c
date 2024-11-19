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

static inline bool checkCollision(uint8_t m1[], uint8_t m2[], uint8_t m3[],
                                  uint8_t m4[]) {

  uint8_t hash1[16];
  uint8_t hash2[16];

  MD5_CTX ctx;
  md5_init(&ctx);
  md5_update(&ctx, m1);
  md5_update(&ctx, m2);
  md5_final(&ctx, hash1);

  md5_init(&ctx);
  md5_update(&ctx, m3);
  md5_update(&ctx, m4);
  md5_final(&ctx, hash2);

  return memcmp(hash1, hash2, sizeof(hash1)) == 0;
}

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

  enum { NUM_THREADS = 256, NUM_TEAMS = 16 };

  omp_set_num_teams(NUM_TEAMS);
  omp_set_num_threads(NUM_THREADS);
  static bool foundArr[NUM_TEAMS][NUM_THREADS];
  // TODO: unnecessaru zeroing?
  memset(foundArr, 0, sizeof(foundArr));
  static uint8_t msg1[NUM_TEAMS][NUM_THREADS][16 * sizeof(uint32_t)];
  static uint8_t msg2[NUM_TEAMS][NUM_THREADS][16 * sizeof(uint32_t)];
  static struct pcg_state_128 rngs[NUM_TEAMS][NUM_THREADS];
  for (size_t i = 0; i < NUM_TEAMS; i++) {
    for (size_t j = 0; j < NUM_THREADS; j++) {
      pcg64u_srandom_r(&rngs[i][j], time(NULL));
    }
  }

  bool found = false;
  while (!found) {
#pragma omp target teams distribute parallel for map(                          \
        tofrom : foundArr[0 : NUM_TEAMS], msg1[0 : NUM_TEAMS],                 \
            msg2[0 : NUM_TEAMS], rngs[0 : NUM_TEAMS]) collapse(2)
    for (size_t i = 0; i < NUM_TEAMS; i++) {
      for (size_t j = 0; j < NUM_THREADS; j++) {
        const int threadId = omp_get_thread_num();
        const int teamId = omp_get_team_num();
        for (size_t k = 0; k < 50000; k++) {

          uint8_t randMessage[16 * sizeof(uint32_t)];
          uint8_t derivedMessage[16 * sizeof(uint32_t)];

          randBytes(&rngs[teamId][threadId], randMessage);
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
            foundArr[teamId][threadId] = true;
            memcpy(msg1[teamId][threadId], randMessage, sizeof(randMessage));
            memcpy(msg2[teamId][threadId], derivedMessage,
                   sizeof(derivedMessage));
          }
        }
      }
    }

    for (size_t i = 0; i < NUM_TEAMS; i++)
      for (size_t j = 0; j < NUM_THREADS; j++) {
        found = found || foundArr[i][j];
      }
  }

  for (size_t i = 0; i < NUM_THREADS; i++)
    for (size_t j = 0; j < NUM_THREADS; j++) {
      if (foundArr[i][j]) {
        printf("m1: ");
        printArray(msg1[i][j]);
        puts("");
        printf("m2: ");
        printArray(msg2[i][j]);
        puts("");
      }
    }
}
