#ifndef DICTIONARY_H
#define DICTIONARY_H

#include "image.h"

typedef dictionary;

int dictionary_add(dictionary* root, pixel element);
dictionary* dictionary_create();
dictionary* dictionary_destroy();

#endif