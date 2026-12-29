import model
import networkx as nx
import random
import numpy as np

def cachePaths(graph, size):
    result = [[0 for i in range(size)] for j in range(size)]
    paths = nx.shortest_path(graph)
    for i in range(size):
        for j in range(size):
            if i != j:
                temp = paths[i][j]
                for k in range(len(temp) - 1):
                    b = temp[k]
                    e = temp[k+1]
                    result[b][e] += 1
    return result

def a(begin, end, graph, matrix):
    result = 0
    for i in range(len(matrix)):
        for j in range(len(matrix)):
            if i != j:
                temp = nx.bidirectional_shortest_path(graph, i, j)
                for k in range(len(temp) - 1):
                    if (begin == temp[k] and end == temp[k + 1]):
                        result += matrix[i][j]
    return result

def cTransform (a, scale = 1) :
    return a * 8 * 256 * 2 * scale

def c(begin, end, graph, matrix):
    return cTransform(a(begin, end, graph, matrix))

def reliabilityRound(graph, matrix, p, T_max, m, scale = 1):
    T = 0
    G = 0
    for e in nx.edges(graph):
        if random.random() <= p:
            temp = a(e[0],e[1], graph, matrix)
            if cTransform(temp, scale) / m <= temp:
                print(m, temp, e[0],e[1])
                return False
            T += temp/(cTransform(temp)/m - temp)
        G += matrix[e[0]][e[1]] + matrix[e[1]][e[0]]
    #print(T/G)
    return 1/G * T < T_max

def reliability(graph, matrix, p, T_max, m, repeats, scale = 1):
    counter = 0
    for k in  range(repeats):
        if reliabilityRound(graph, matrix, p, T_max, m, scale):
            counter += 1
    return counter / repeats
