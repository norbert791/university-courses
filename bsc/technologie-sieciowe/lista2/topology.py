import model
import pickle
import matplotlib.pyplot as plt
import networkx as nx

file = open("model0.txt", "rb")

matrix = pickle.load(file)

model.generateModel(matrix, 30)

file.close()

file = open("startingModel.txt", "wb")

pickle.dump(matrix, file)

file.close()

for i in range(1,20):
    print(i, end=",")
print(20)

i = 1
for row in matrix:
    print(i,end=",")
    for el in range(0,len(row)-1):
        print(row[el], end=",")
    print(row[len(row) - 1])
    i += 1

graph = model.myModel(matrix)
nx.draw_networkx(graph, with_labels=True, pos=nx.spring_layout(graph))
plt.savefig("graph.png", format="PNG")