#!/usr/bin/env python3

import numpy as np
import matplotlib.pyplot as plt
import imageio
import os
from IPython.display import Image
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


def runAprox(layers, x, y, testX, testY, funs, ders, plotName):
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
    denormalizeTestY = lambda y: y * lengthTestY + shiftTestY

    normalized_x = np.array(list(map(normalizeX, x)))
    normalized_y = np.array(list(map(normalizeY, y)))
    normalized_testX = np.array(list(map(normalizeTestX, testX)))
    normalized_testY = np.array(list(map(normalizeTestY, testY)))

    normalized_x = np.array(normalized_x).reshape(-1, 1)
    normalized_y = np.array(normalized_y).reshape(-1, 1)
    normalized_testX = np.array(normalized_testX).reshape(-1, 1)
    normalized_testY = np.array(normalized_testY).reshape(-1, 1)

    network = NeuralNetwork(layers, funs, ders, 0.01)
    images = []
    for i in range(20_000 + 1):
        network.train(normalized_x, normalized_y, 1)
        if i % 100 != 0:
            continue
        pX = network.predict(normalized_testX)
        pX = np.array(list(map(lambda x: x[0], pX)))
        acY = np.array(list(map(lambda x: x[0], normalized_testY)))
        err = mse(pX, acY)

        plt.scatter(testX, testY, label="Original data")
        denormalized = np.array(list(map(denormalizeTestY, pX)))
        denormalized = denormalized.reshape(-1)
        plt.scatter(testX, denormalized, label="Predicted data")
        plt.legend()
        plt.title(f"{plotName} (MSE: {np.round(err, 4)}, Epoch: {i})")
        path = f"zad2_plots/{plotName}_{i}.png"
        plt.savefig(path)
        images.append(path)
        plt.close()
    imageio.mimsave(
        f"zad2_plots/{plotName}.gif", [imageio.imread(p) for p in images], duration=0.1
    )

    for i in images:
        os.remove(i)


if __name__ == "__main__":
    x = np.linspace(-50, 50, 26)
    y = x**2
    testX = np.linspace(-50, 50, 101)
    testY = testX**2

    layers = [1, 5, 1]
    funs = [sigmoid, relu]
    ders = [sigmoid_derivative, relu_derivative]
    runAprox(layers, x, y, testX, testY, funs, ders, "x2_sigmoid_relu")
    layers = [1, 10, 5, 1]
    funs = [relu, sigmoid, relu]
    ders = [relu_derivative, sigmoid_derivative, relu_derivative]
    runAprox(layers, x, y, testX, testY, funs, ders, "x2_relu_sigmoid_relu")
    layers = [1, 10, 10, 5, 1]
    funs = [relu, sigmoid, relu, sigmoid]
    ders = [relu_derivative, sigmoid_derivative, relu_derivative, sigmoid_derivative]
    runAprox(layers, x, y, testX, testY, funs, ders, "x2_relu_sigmoid_relu_sigmoid")

    x = np.linspace(0, 2, 26)
    y = np.sin((3 * np.pi / 2) * x)
    testX = np.linspace(0, 2, 161)
    testY = np.sin((3 * np.pi / 2) * testX)

    layers = [1, 5, 1]
    funs = [sigmoid, relu]
    ders = [sigmoid_derivative, relu_derivative]
    runAprox(layers, x, y, testX, testY, funs, ders, "sin_sigmoid_relu")
    layers = [1, 10, 5, 1]
    funs = [sigmoid, tanh, tanh]
    ders = [relu_derivative, tanh_derivative, tanh_derivative]
    runAprox(layers, x, y, testX, testY, funs, ders, "sin_relu_tanh_tanh")
    layers = [1, 10, 10, 5, 1]
    funs = [relu, sigmoid, relu, sigmoid]
    ders = [relu_derivative, sigmoid_derivative, relu_derivative, sigmoid_derivative]
    runAprox(layers, x, y, testX, testY, funs, ders, "sin_relu_sigmoid_relu_sigmoid")

    # Image(filename="zad2_plots/x2_sigmoid_relu.gif")
    # Image(filename="zad2_plots/x2_relu_sigmoid_relu.gif")
    # Image(filename="zad2_plots/x2_relu_sigmoid_relu_sigmoid.gif")
    # Image(filename="zad2_plots/sin_sigmoid_relu.gif")
    # Image(filename="zad2_plots/sin_relu_tanh_tanh.gif")
    # Image(filename="zad2_plots/sin_relu_sigmoid_relu_sigmoid.gif")
