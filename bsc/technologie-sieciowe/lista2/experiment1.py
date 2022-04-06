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
def experiment1():
    file = open("model0.txt", 'rb')
    baseMatrix = pickle.load(file)
    file.close()
    T_max = 0.0003
    mArray = [30 * i for i in range(1, 10)]
    avgPacketSize = [100 *  i for i in range(1, 10)]
    results = {}
    graph = model.myModel(baseMatrix)
   # print(nx.edges(graph))
    
    #print(nx.bidirectional_shortest_path(graph,1,3))
     
    p = 0.5
    for i in mArray:
        for j in avgPacketSize:
            temp = copyMatrix(baseMatrix)
            model.generateModel(temp, i)
            results[(i,j)] = computations.reliability(graph, temp, p, T_max, j, 30)
    return results


results = experiment1()
        
file = open("experminet1.txt", "wb")

pickle.dump(results,file)



