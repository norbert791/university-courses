import matplotlib.pyplot as plt

basedir="plotDump2/"
output="plotDump3/"

flags = ["d", "h", "m", "q", "t"]#["d", "h", "i", "m", "q", "t"]

K = ["1", "10", "100"]

Ntable = [i for i in range(100,1001,100)]
flagsLookup = {"h":"Hybrid sort", "i": "Insertion sort", "d": "Dual pivot", "m":"Merge sort", "q":"Quick sort", "t":"Heap sort"}

compsDict = {}
swapsDict = {}

for k in K:
    for fl in flags:
        file = open(basedir + fl + "FileK" + k + ".txt", 'r')
        temp = [line for line in file]
        comps=[int(line.split()[0]) for line in temp]
        swaps=[int(line.split()[1]) for line in temp]
        compsDict[(k,fl)] = comps.copy()
        swapsDict[(k,fl)] = swaps.copy()
        file.close()

for k in K:
    for fl in flags:
        plt.scatter(Ntable, compsDict[(k,fl)], label=flagsLookup[fl])
    plt.xlabel("N")
    plt.ylabel("#Comparisons")
    plt.legend(loc="best", title="Algorithms", frameon=False)
    plt.title("Avg comparisons for k = " + k)
    plt.savefig(output + "K" + k + "CompsGraphLess")
    plt.close()
    for fl in flags:
        plt.scatter(Ntable, swapsDict[(k,fl)], label=flagsLookup[fl])
    plt.xlabel("N")
    plt.ylabel("#Swaps")
    plt.legend(loc="best", title="Algorithms", frameon=False)
    plt.title("Avg comparisons for k = " + k)
    plt.savefig(output + "K" + k + "SwapsGraphLess")
    plt.close()
    


#plt.show()