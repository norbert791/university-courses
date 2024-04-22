import numpy as np
from typing import Callable, List


class NeuralNetwork:
    def __init__(
        self,
        layers: List[Callable],
        activation: List[Callable[[float], float]],
        derivative: List[Callable[[float], float]],
        learning_rate: float = 0.01,
    ):
        if len(layers) < 2:
            raise ValueError("The number of layers must be at least 2")
        if len(activation) != len(layers) - 1:
            raise ValueError(
                "The number of activation functions must be equal to the number of layers minus 1"
            )
        if len(derivative) != len(layers) - 1:
            raise ValueError(
                "The number of derivative functions must be equal to the number of layers minus 1"
            )

        self.layers = layers
        self.activation = activation
        self.derivative = derivative
        self.weights = [
            np.random.rand(layers[i], layers[i + 1]) for i in range(len(layers) - 1)
        ]
        self.learning_rate = learning_rate

    def predict(self, x: np.ndarray) -> np.ndarray:
        a = x
        for i in range(len(self.weights)):
            a = self.activation[i](np.dot(a, self.weights[i]))
        return a

    # Feed forward and backpropagation
    def __teach(self, x: np.ndarray, y: np.ndarray) -> None:
        a = [x]
        z = []
        # Feed forward data. Remember inputs to activation functions and their outputs.
        for i in range(len(self.weights)):
            z.append(np.dot(a[-1], self.weights[i]))
            a.append(self.activation[i](z[-1]))

        deltas = [None] * len(self.weights)
        # Compute the last delta
        deltas[-1] = (y - a[-1]) * self.derivative[-1](a[-1])

        # for i in len(delta) - 2 down to 0: compute the delta
        for i in range(len(deltas) - 2, -1, -1):
            deltas[i] = self.derivative[i](a[i + 1]) * np.dot(
                deltas[i + 1], self.weights[i + 1].T
            )
        for i in range(len(self.weights)):
            self.weights[i] += self.learning_rate * np.dot(a[i].T, deltas[i])

    def train(self, X: np.ndarray, Y: np.ndarray, epochs: int) -> None:
        for _ in range(epochs):
            perm = np.random.permutation(len(X))
            x, y = X[perm], Y[perm]
            self.__teach(x, y)


def sigmoid(x):
    return 1.0 / (1.0 + np.exp(-x))


def sigmoid_derivative(x):
    return x * (1.0 - x)


def relu(x):
    return np.maximum(0, x)


def relu_derivative(x):
    return np.where(x > 0, 1, 0)


def mse(y_true, y_pred):
    diff = y_true - y_pred
    return np.dot(diff.T, diff) / len(y_true)


def tanh(x):
    return np.tanh(x)


def tanh_derivative(x):
    return 1 - np.dot(x, x)
