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
   # print(nx.edges(graph))
    
    #print(nx.bidirectional_shortest_path(graph,1,3))
     
    p = 0.5
    for i in scaleArray:
        for j in avgPacketSize:
            temp = copyMatrix(baseMatrix)
            model.generateModel(temp, i)
            results[(i,j)] = computations.reliability(graph, temp, p, T_max, j, 30, i)
    return results
 
p = experiment2()

file = open("experiment2dump.txt", "wb")

pickle.dump(p, file)