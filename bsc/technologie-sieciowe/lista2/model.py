from math import ceil
import random
import matplotlib.pyplot as plt
import networkx as nx


def randomUnitMatrix(size:int):
    result = []
    for i in range(size):
        temp = []
        for j in range(size):
            if i == j:
                temp.append(0.0)
                continue
            temp.append(round(random.uniform(0.1,1.0),2))
        result.append(temp)
    return result

def generateModel(matrix, m:int):
    for i in range(len(matrix)):
        for j in range(len(matrix)):
            matrix[i][j] *= m
            matrix[i][j] = int(ceil(matrix[i][j]))

def myModel(matrix):
    assert(len(matrix) == 20)
    graph = nx.Graph()
    for i in range(0, 18,2):
        graph.add_edge(i, i + 2)
        graph.add_edge(i, i + 1)
    graph.add_edge(18,19)
    graph.add_edge(18, 0)
    for j in range(1, 19, 2):
        graph.add_edge(j, j + 2)
    return graph