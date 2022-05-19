#include <inttypes.h>
#include "tree.h"
#include "image.h"

typedef struct {
    node* left;
    node* right;
    node* parent;
    pixel point;
    char pad[5]; //padding bits
} node;

typedef struct {
    node* root
} tree;
