import model
import pickle

t = model.randomUnitMatrix(20)

file = open("myModel.txt", 'wb')


pickle.dump(t, file)
file.close()

for i in range(1,20):
    print(i, end=",")
print(20)
i = 1
for row in t:
    print(i,end=",")
    for el in range(0,len(row)-1):
        print(row[el], end=",")
    print(row[len(row) - 1])
    i += 1
    print()