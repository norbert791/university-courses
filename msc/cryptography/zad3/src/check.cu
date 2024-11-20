#include <bits.h>
#include <check.h>
#include <errno.h>
#include <inttypes.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include <md5.h>

static bool VERBOSE = false;

static void printHash(const uint8_t bytes[16]);

static void reverseWord(uint32_t* w) {
  uint8_t data[4];
  memcpy(data, w, sizeof(*w));
  uint8_t temp = data[3];
  data[3] = data[0];
  data[0] = temp;
  temp = data[2];
  data[2] = data[1];
  data[1] = temp;
  memcpy(w, data, sizeof(*w));
}

void messageSetVerbose(bool isVerbose) { VERBOSE = isVerbose; }

static void printHash(const uint8_t bytes[16]) {
  for (size_t i = 0; i < 16; i += 4) {
    uint32_t word = 0;
    memcpy(&word, &bytes[i], sizeof(word));
    reverseWord(&word);
    printf("%" SCNx32 " ", word);
  }
}
