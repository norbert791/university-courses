#include "check.cu"
#include "md5.cu"

#include <bits.h>
#include <check.h>
#include <cuda_runtime.h>
#include <curand_kernel.h>
#include <inttypes.h>
#include <limits.h>
#include <md5.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

enum {
  THREADS_PER_BLOCK = 256,
  BLOCKS = 256,
  THREADS = THREADS_PER_BLOCK * BLOCKS
};

bool checkCollision(uint8_t m1[], uint8_t m2[], uint8_t m3[], uint8_t m4[]) {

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

void printArray(uint8_t arr[16 * sizeof(uint32_t)]) {
  for (size_t i = 0; i < 16 * sizeof(uint32_t); i++) {
    printf("%d", (int)arr[i]);
    if (i % 8 == 0) {
      printf(" ");
    }
  }
}

enum { ITERATIONS = 4000 };

__global__ void findCollision(uint8_t mess1[][64], bool* found, size_t seed,
                              MD5_CTX ctx1, MD5_CTX ctx2) {

  size_t index = blockIdx.x * blockDim.x + threadIdx.x;
  curandState rng;
  curand_init(seed, index, 0, &rng);
  volatile __shared__ bool collisionFound;
  uint8_t m1[64];
  uint8_t m2[64];
  uint8_t discardBuffer[64];
  uint8_t solutionBuffer[64];
  bool localFound = false;

  while (collisionFound) {

    for (size_t i = 0; i < ITERATIONS; i++) {
      for (size_t i = 0; i < 64; i++) {
        m1[i] = curand(&rng);
        m2[i] = m1[i];
      }
      MD5_CTX ctx1_ = ctx1;
      MD5_CTX ctx2_ = ctx2;

      md5_update(&ctx1_, m1);
      m2[4 * 4 + 3] += 0x80;
      m2[11 * 4 + 1] -= 0x80;
      m2[14 * 4 + 3] += 0x80;
      md5_alter_update(&ctx2_, m2);

      bool equal = ctx1_.state[0] == ctx2_.state[0] &&
                   ctx1_.state[1] == ctx2_.state[1] &&
                   ctx1_.state[2] == ctx2_.state[2] &&
                   ctx1_.state[3] == ctx2_.state[3];

      void* const destAddress = equal ? solutionBuffer : discardBuffer;
      localFound = equal;
      memcpy(destAddress, m1, sizeof(m1));
    }
    collisionFound |= localFound;
    __syncthreads();
  }

  void* destBuffer = localFound ? (void*)&mess1[index] : discardBuffer;
  memcpy(destBuffer, solutionBuffer, sizeof(solutionBuffer));
  *found = collisionFound;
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

  uint8_t(*messages)[64] = NULL;
  bool* candFound;

  cudaError_t err = cudaMalloc((void**)&messages, 64 * sizeof(THREADS));
  if (err != cudaSuccess) {
    printf("malloc err: %s\n", cudaGetErrorString(err));
    exit(EXIT_FAILURE);
  }
  err = cudaMalloc(&candFound, sizeof(*candFound));
  if (err != cudaSuccess) {
    printf("malloc err: %s\n", cudaGetErrorString(err));
    exit(EXIT_FAILURE);
  }

  unsigned counter = 0;
  while (true) {
    cudaError_t err;
    err = cudaMemset((void*)messages, 0, 64 * sizeof(THREADS));
    if (err != cudaSuccess) {
      printf("memset err: %s\n", cudaGetErrorString(err));
      exit(EXIT_FAILURE);
    }
    err = cudaMemset((void*)candFound, 0, sizeof(*candFound));
    if (err != cudaSuccess) {
      printf("memset err: %s\n", cudaGetErrorString(err));
      exit(EXIT_FAILURE);
    }

    findCollision<<<BLOCKS, THREADS_PER_BLOCK>>>(messages, candFound,
                                                 time(NULL), ctx1, ctx2);

    err = cudaGetLastError();
    if (err != cudaSuccess) {
      printf("kernel err: %s, err code: %d\n", cudaGetErrorString(err), err);
      exit(EXIT_FAILURE);
    }

    static const uint8_t zeros[64]{};
    counter++;
    if (counter == 10000) {
      counter = 0;
      puts("heartbeat");
    }
    bool found;
    err = cudaMemcpy(&found, candFound, sizeof(found), cudaMemcpyDeviceToHost);

    if (!found) {
      continue;
    }
    if (err != cudaSuccess) {
      printf("memcpy err: %s, err code: %d\n", cudaGetErrorString(err), err);
      exit(EXIT_FAILURE);
    }

    for (size_t i = 0; i < THREADS; i++) {
      uint8_t m1[64];
      uint8_t m2[64];
      cudaError_t err;
      err = cudaMemcpy(m1, &messages[i], sizeof(m1), cudaMemcpyDeviceToHost);
      if (err != cudaSuccess) {
        printf("memcpy err: %s\n", cudaGetErrorString(err));
        exit(EXIT_FAILURE);
      }

      memcpy(m2, m1, sizeof(m2));
      bool found = memcmp(m1, zeros, sizeof(m1));
      if (!found) {
        continue;
      }
      puts("candidate found");
      uint8_t h1[64];
      uint8_t h2[64];
      MD5_CTX ctx1_ = ctx1;
      MD5_CTX ctx2_ = ctx2;
      md5_update(&ctx1_, m1);
      md5_final(&ctx1_, h1);
      m2[4 * 4 + 3] += 0x80;
      m2[11 * 4 + 1] -= 0x80;
      m2[14 * 4 + 3] += 0x80;
      md5_alter_update(&ctx2_, m2);
      md5_final(&ctx2_, m2);

      if (memcmp(h1, h2, sizeof(h1))) {
        puts("Messages found:");
        printArray(h1);
        printArray(h2);
      }
    }
  }

  cudaFree(messages);
}
