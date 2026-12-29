#!/usr/bin/env python3

from network import (
    NeuralNetwork,
    sigmoid,
    sigmoid_derivative,
    mse,
    relu,
    relu_derivative,
)
from numpy import array, random

# Dodatkowa kolumna to bias


def runXor(layers, funs, ders, eta, desiredErr, maxRuns) -> int:
    x = array([[0, 0, 1], [0, 1, 1], [1, 0, 1], [1, 1, 1]])
    y = array([[0], [1], [1], [0]])
    network = NeuralNetwork(layers, funs, ders, eta)
    for i in range(maxRuns):
        network.train(x, y, 1)
        err = 0
        pX = map(network.predict, x)
        err = mse(array(list(pX)), y)
        if err < desiredErr:
            return i
    return -1


def runAND(layers, funs, ders, eta, desiredErr, maxRuns) -> int:
    x = array([[0, 0, 1], [0, 1, 1], [1, 0, 1], [1, 1, 1]])
    y = array([[0], [1], [1], [0]])
    network = NeuralNetwork(layers, funs, ders, eta)
    for i in range(maxRuns):
        network.train(x, y, 1)
        err = 0
        pX = map(network.predict, x)
        err = mse(array(list(pX)), y)
        if err < desiredErr:
            return i
    return -1


def runOR(layers, funs, ders, eta, desiredErr, maxRuns) -> int:
    x = array([[0, 0, 1], [0, 1, 1], [1, 0, 1], [1, 1, 1]])
    y = array([[0], [1], [1], [0]])
    network = NeuralNetwork(layers, funs, ders, eta)
    for i in range(maxRuns):
        network.train(x, y, 1)
        err = 0
        pX = map(network.predict, x)
        err = mse(array(list(pX)), y)
        if err < desiredErr:
            return i
    return -1


def run(runFunction) -> int:
    sigm = (sigmoid, sigmoid_derivative)
    relU = (relu, relu_derivative)

    fname = {sigm: "sigmoid", relU: "relu"}

    funs = [sigm, relU]

    for f1 in funs:
        for f2 in funs:
            layers = [3, 8, 1]
            r = -1
            while r == -1:
                eta = random.uniform()
                r = runFunction(
                    layers,
                    [f1[0], f2[0]],
                    [f1[1], f2[1]],
                    eta,
                    0.08,
                    10_000,
                )
            print(
                f"layers: {layers}, funs: {fname[f1]}, {fname[f2]}, eta: {eta}, converged in {r} epochs"
            )

    for f1 in funs:
        for f2 in funs:
            for f3 in funs:
                layers = [3, 8, 4, 1]
                r = -1
                while r == -1:
                    eta = random.uniform()
                    r = runFunction(
                        layers,
                        [f1[0], f2[0], f3[0]],
                        [f1[1], f2[1], f3[1]],
                        eta,
                        0.08,
                        10_000,
                    )
                print(
                    f"layers: {layers}, funs: {fname[f1]}, {fname[f2]}, {fname[f3]}, eta: {eta}, converged in {r} epochs"
                )


if __name__ == "__main__":
    print("XOR")
    run(runXor)
    print("AND")
    run(runAND)
    print("OR")
    run(runOR)
