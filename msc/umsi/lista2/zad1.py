#!/usr/bin/env python3

from nltk import word_tokenize
from string import punctuation
from random import shuffle
from math import log2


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

        for c, line in messages:
            seen = set()
            tokenDict = None
            if c == "ham":
                tokenDict = self.hamTokens
                self.hamCount += 1
            else:
                tokenDict = self.spamTokens
                self.spamCount += 1
            for token in line:
                if token in seen:
                    continue
                seen.add(token)
                if token not in tokenDict:
                    tokenDict[token] = 1
                else:
                    tokenDict[token] += 1
        self.tokens = set(self.hamTokens.keys()) | set(self.spamTokens.keys())
        for token in self.tokens:
            if token not in self.hamTokens:
                self.hamTokens[token] = 0
            if token not in self.spamTokens:
                self.spamTokens[token] = 0

    def classify(self, tokens: list[str]) -> str:
        tokenSet = set(
            filter(lambda x: x in self.hamTokens or x in self.spamTokens, tokens)
        )
        hamCond = 0
        spamCond = 0
        alpha = 1 / len(self.tokens)
        for token in self.tokens:
            if token not in tokenSet:
                hamNum = self.hamTokens.get(token, 0)
                spamNum = self.spamTokens.get(token, 0)
                hamCond += log2(1 + alpha - hamNum / (self.hamCount + 1))
                spamCond += log2(1 + alpha - spamNum / (self.spamCount + 1))
            else:
                if token in self.hamTokens:
                    hamCond += log2(alpha + self.hamTokens[token] / (self.hamCount + 1))
                else:
                    hamZero = True
                if token in self.spamTokens:
                    spamCond += log2(
                        alpha + self.spamTokens[token] / (self.spamCount + 1)
                    )
                else:
                    spamZero = True

        hamProb = self.hamCount / (self.hamCount + self.spamCount)
        spamProb = self.spamCount / (self.hamCount + self.spamCount)

        if spamCond + log2(spamProb) > hamCond + log2(hamProb):
            return "spam"
        else:
            return "ham"


if __name__ == "__main__":
    lines = []
    with open("./spam/SMSSpamCollection", "r") as file:
        for line in file:
            lines.append(line)
    shuffle(lines)
    lines = list(map(lambda x: x.split("\t"), lines))
    lines = list(map(lambda x: (x[0], tokenize(x[1])), lines))

    trainingDataLen = round(len(lines) * 0.7)
    trainingData = lines[:trainingDataLen]
    testData = lines[trainingDataLen:]

    nb = NaiveBayes(trainingData)

    fp = 0
    fn = 0
    tp = 0
    tn = 0

    # Assume that spam is positive and ham is negative

    for c, line in testData:
        res = nb.classify(line)
        if res == "spam" and c == "spam":
            tp += 1
        elif res == "spam" and c == "ham":
            fp += 1
        elif res == "ham" and c == "spam":
            fn += 1
        else:
            tn += 1

    accuracy = (tp + tn) / (tp + tn + fp + fn)
    recall = tp / (tp + fn)
    precision = tp / (tp + fp)
    f1 = 2 * precision * recall / (precision + recall)
    print(
        f"Accuracy: {accuracy}, Recall: {recall}, Precision: {precision}, F1 score: {f1}"
    )
