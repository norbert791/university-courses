#!/usr/bin/env python3

from nltk import word_tokenize
from string import punctuation
from random import shuffle


def tokenize(sentence):
    # Remove punctuation
    sentence = sentence.lower()
    sentence = sentence.translate(str.maketrans("", "", punctuation))
    # Tokenize the sentence
    tokens = word_tokenize(sentence)
    return tokens


class NaiveBayes:
    def __init__(self, messages: list[tuple[str, list[str]]]):
        self.hamTokens = dict()
        self.spamTokens = dict()
        self.hamCount = 0
        self.spamCount = 0

        for line in lines:
            seen = set()
            tokenDict = None
            if line[0] == "ham":
                tokenDict = self.hamTokens
                self.hamCount += 1
            else:
                tokenDict = self.spamTokens
                self.spamCount += 1
            for token in line[1]:
                if token in seen:
                    continue
                seen.add(token)
                if token not in tokenDict:
                    tokenDict[token] = 1
                else:
                    tokenDict[token] += 1

    def classify(self, message: str):
        tokens = tokenize(message)
        tokens = list(filter(lambda x: x in self.hamTokens or x in self.spamTokens, tokens))
        hamProb = 1
        spamProb = 1
        for token in tokens:
            if token in self.hamTokens:
                hamProb *= self.hamTokens[token] / self.hamCount
            if token in self.spamTokens:
                spamProb *= self.spamTokens[token] / self.spamCount
        return "ham" if hamProb > spamProb else "spam"


if __name__ == "__main__":
    lines = []
    with open("./spam/SMSSpamCollection", "r") as file:
        for line in file:
            lines.append(line)
    shuffle(lines)
    lines = list(map(lambda x: x.split("\t"), lines))
    lines = list(map(lambda x: (x[0], tokenize(x[1])), lines))
    hamTokens = dict()
    spamTokens = dict()

    trainingDataLen = round(len(lines) * 0.7)
    trainingData = lines[:trainingDataLen]
    testData = lines[trainingDataLen:]
