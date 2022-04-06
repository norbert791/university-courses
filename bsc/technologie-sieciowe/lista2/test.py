import computations
import networkx
import pickle
import model

file = open("model0.txt", 'rb')

test = pickle.load(file)

model.generateModel(test, 30)

graph = model.myModel(test)




t = computations.cachePaths(graph, 20)
#print(t)




for e in graph.edges:
    print(computations.a(e[0],e[1],graph,test))

"""
for i in range(1,21):
    for j in range(1,21):
        print(computations.a(i,j,graph,test), end=" ")
    print()
"""


