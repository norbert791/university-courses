from lib2to3.pgen2.pgen import generate_grammar
from numpy import average
import computations
import model
import pickle
import networkx as nx

def copyMatrix(matrix): #Next time use numpy
    result = []
    for el in matrix:
        result.append(el.copy())
    return result

def experiment2():
    file = open("model0.txt", 'rb')
    baseMatrix = pickle.load(file)
    file.close()
    T_max = 0.0003
    scaleArray = [1 + 0.1 * i for i in range(1, 10)]
    avgPacketSize = [ i for i in range(1, 10)]
    results = {}
    graph = model.myModel(baseMatrix)
    vertixes = [(0,3),(1,4),(2,5),(6,9),(7,10),(8,11),(12,15),(16,19),(13,17),(18,1)]
   # print(nx.edges(graph))
    
    #print(nx.bidirectional_shortest_path(graph,1,3))
    temp = copyMatrix(baseMatrix)
    model.generateModel(temp, 30)
    p = 0.5
    for i in range(10):
        for j in avgPacketSize:
            temp = copyMatrix(baseMatrix)
            graph.add_edge(vertixes[i][0], vertixes[i][1])
            results[(i,j)] = computations.reliability(graph, temp, p, T_max, j, 30)
    return results
 
p = experiment2()


print(p)

file = open("experiment3dump.txt", "wb")

pickle.dump(p, file)

file.close()