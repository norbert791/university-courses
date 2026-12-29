import pickle
import matplotlib.pyplot as plt
import numpy

file = open("experiment2dump.txt", 'rb')
t = pickle.load(file)
file.close()
#print(t)

m = [k[0] for k in t]
avg = [k[1] for k in t]

col = [t[k] for k in t]

fig = plt.figure()

plt.scatter(m, avg, s = 50, c = col, alpha=0.8)
plt.ylabel( "Avg packet size")
plt.xlabel("Przepustowość")
plt.colorbar()
plt.show()



#print(m)
#print(avg)