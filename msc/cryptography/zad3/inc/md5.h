/*********************************************************************
 * Filename:   md5.h
 * Author:     Brad Conte (brad AT bradconte.com)
 * Copyright:
 * Disclaimer: This code is presented "as is" without any guarantees.
 * Details:    Defines the API for the corresponding MD5 implementation.
 *********************************************************************/

#ifndef MD5_H
#define MD5_H

/*************************** HEADER FILES ***************************/
#include <cuda_runtime.h>
#include <stddef.h>
/****************************** MACROS ******************************/
#define MD5_BLOCK_SIZE 16 // MD5 outputs a 16 byte digest

#ifdef __cplusplus
extern "C" {
#endif // __cplusplus

/**************************** DATA TYPES
 ****************************/
typedef unsigned char BYTE; // 8-bit byte
typedef unsigned int WORD;  // 32-bit word, change to "long" for 16-bit machines

typedef struct {
  BYTE data[64];
  WORD datalen;
  unsigned long long bitlen;
  WORD state[4];
} MD5_CTX;

/*********************** FUNCTION DECLARATIONS **********************/
__host__ __device__ void md5_init(MD5_CTX* ctx);
__host__ __device__ void md5_update(MD5_CTX* ctx, const BYTE data[64]);
__host__ __device__ void md5_alter_update(MD5_CTX* ctx, const BYTE data[64]);
__host__ __device__ void md5_final(MD5_CTX* ctx, BYTE hash[]);

#ifdef __cplusplus
}
#endif // __cplusplus

#endif // MD5_H
