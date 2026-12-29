import matplotlib.pyplot as plt
import pandas as pd
import numpy as np


numbs = ["2", "4", "6"]
mode = ["sorted", "Unsorted"]
col = ["AverageComparisons","MaxComparisons","AverageGets","MaxGets","AverageSets","MaxSets","AverageHeight","MaxHeight"]
nameDict = {"2" : "BST", "4" : "RedBlackTree", "6" : "SplayTree"}


for num in numbs:
    for m in mode:
        for c in col:
            df = pd.read_csv(f"zad{num + m}.csv")

            ax = df.plot.scatter(x="Length", y=c, label=c)
            ax.set_title(nameDict[num])
            fig = ax.get_figure()
            fig.savefig(f"plotDump/zad{num + m + c}.jpg", dpi=800)
            plt.close()