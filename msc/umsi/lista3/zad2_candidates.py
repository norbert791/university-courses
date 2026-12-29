#!/usr/bin/env python3

import numpy as np
from network import (
    NeuralNetwork,
    sigmoid,
    sigmoid_derivative,
    mse,
    relu,
    relu_derivative,
    tanh,
    tanh_derivative,
)
from itertools import product


def runModel(layers, funs, ders, eta, maxRuns, x, y, testX, testY) -> float:
    network = NeuralNetwork(layers, funs, ders, eta)
    network.train(x, y, maxRuns)
    pX = map(network.predict, testX)
    err = mse(np.array(list(pX)), testY)

    return err


def runAprox(layers, x, y, testX, testY):
    sigm = (sigmoid, sigmoid_derivative)
    relU = (relu, relu_derivative)
    tanhf = (tanh, tanh_derivative)
    fname = {sigm: "sigmoid", relU: "relu", tanhf: "tanh"}
    funs = [sigm, relU, tanhf]
    funsProd = []
    for _ in range(len(layers) - 1):
        funsProd.append(funs)
    funsProd = list(product(*funsProd))

    # Normalize data
    min_x = np.min(x)
    max_x = np.max(x)
    min_y = np.min(y)
    max_y = np.max(y)
    maxTestX = np.max(testX)
    minTestX = np.min(testX)
    maxTestY = np.max(testY)
    minTestY = np.min(testY)

    lengthX = max_x - min_x
    shiftX = min_x
    lengthY = max_y - min_y
    shiftY = min_y
    lengthTestX = maxTestX - minTestX
    shiftTestX = minTestX
    lengthTestY = maxTestY - minTestY
    shiftTestY = minTestY

    normalizeX = lambda x: (x - shiftX) / lengthX
    normalizeY = lambda y: (y - shiftY) / lengthY
    normalizeTestX = lambda x: (x - shiftTestX) / lengthTestX
    normalizeTestY = lambda y: (y - shiftTestY) / lengthTestY

    normalized_x = np.array(list(map(normalizeX, x)))
    normalized_y = np.array(list(map(normalizeY, y)))
    normalized_testX = np.array(list(map(normalizeTestX, testX)))
    normalized_testY = np.array(list(map(normalizeTestY, testY)))

    normalized_x = np.array(normalized_x).reshape(-1, 1)
    normalized_y = np.array(normalized_y).reshape(-1, 1)
    normalized_testX = np.array(normalized_testX).reshape(-1, 1)
    normalized_testY = np.array(normalized_testY).reshape(-1, 1)

    for funs in funsProd:
        err = runModel(
            layers,
            list(map(lambda x: x[0], funs)),
            list(map(lambda x: x[1], funs)),
            0.01,
            10_000,
            normalized_x,
            normalized_y,
            normalized_testX,
            normalized_testY,
        )
        print(
            f"Layers: {layers}, Activation functions: {[fname[x] for x in funs]}, MSE: {err}"
        )


if __name__ == "__main__":
    layers1 = [1, 5, 1]
    layers2 = [1, 10, 5, 1]
    layers3 = [1, 10, 10, 5, 1]

    print("Function: x^2")
    x = np.linspace(-50, 50, 26)
    y = x**2
    testX = np.linspace(-50, 50, 101)
    testY = testX**2
    runAprox(layers1, x, y, testX, testY)
    runAprox(layers2, x, y, testX, testY)
    runAprox(layers3, x, y, testX, testY)

    print("Function: sin(x)")
    x = np.linspace(0, 2, 21)
    y = np.sin(x)
    testX = np.linspace(0, 2, 161)
    testY = np.sin(testX)
    runAprox(layers1, x, y, testX, testY)
    runAprox(layers2, x, y, testX, testY)
    runAprox(layers3, x, y, testX, testY)
