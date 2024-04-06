#!/usr/bin/env python3

from nltk import word_tokenize
from string import punctuation
from random import shuffle
from math import log2


def ngrams(sentence, n) -> list[tuple[str, ...]]:
    # Remove punctuation
    sentence = sentence.lower()
    sentence = sentence.translate(str.maketrans("", "", punctuation))
    # Tokenize the sentence
    tokens = word_tokenize(sentence)
    result = list()
    for i in range(len(tokens) - n + 1):
        result.append(tuple(tokens[i : i + n]))
    return result


class MultinomialNaiveBayes:
    def __init__(self, messages: list[tuple[str, list[tuple[str, ...]]]]) -> None:
        self.hamTokens = dict()
        self.spamTokens = dict()
        self.hamCount = 0
        self.spamCount = 0

        for c, line in messages:
            tokenDict = None
            if c == "ham":
                tokenDict = self.hamTokens
                self.hamCount += 1
            else:
                tokenDict = self.spamTokens
                self.spamCount += 1
            for token in line:
                if token not in tokenDict:
                    tokenDict[token] = 1
                else:
                    tokenDict[token] += 1
        self.tokens = set(self.hamTokens.keys()) | set(self.spamTokens.keys())

    def classify(self, tokens: list[tuple[str, ...]]) -> str:
        alpha = 1
        hamCond = 0
        spamCond = 0
        tokenCount = dict()
        for t in tokens:
            if t not in tokenCount:
                tokenCount[t] = 1
            else:
                tokenCount[t] += 1
        for token in self.tokens:
            hamNum = self.hamTokens.get(token, 0)
            spamNum = self.spamTokens.get(token, 0)
            hamCond += tokenCount.get(token, 0) * log2(
                (hamNum + alpha) / (self.hamCount + alpha * len(self.tokens))
            )
            spamCond += tokenCount.get(token, 0) * log2(
                (spamNum + alpha) / (self.spamCount + alpha * len(self.tokens))
            )

        hamProb = self.hamCount / (self.hamCount + self.spamCount)
        spamProb = self.spamCount / (self.hamCount + self.spamCount)

        if log2(spamProb) + spamCond > log2(hamProb) + hamCond:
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
    for n in range(1, 4):
        data = list(map(lambda x: (x[0], ngrams(x[1], n)), lines))

        trainingDataLen = round(len(data) * 0.7)
        trainingData = data[:trainingDataLen]
        testData = data[trainingDataLen:]
        nb = MultinomialNaiveBayes(trainingData)

        fp = 0
        fn = 0
        tp = 0
        tn = 0

        # Assume that spam is positive and ham is negative

        for c, line in testData:
            res = nb.classify(line)
            if c == "spam" and res == "spam":
                tp += 1
            elif c == "spam" and res == "ham":
                fn += 1
            elif c == "ham" and res == "spam":
                fp += 1
            else:
                tn += 1

        accuracy = (tp + tn) / (tp + tn + fp + fn)
        recall = tp / (tp + fn)
        precision = tp / (tp + fp)
        f1 = 2 * precision * recall / (precision + recall)
        print(
            f"Model for {n}-grams: Accuracy: {accuracy}, Recall: {recall}, Precision: {precision}, F1 score: {f1}"
        )
