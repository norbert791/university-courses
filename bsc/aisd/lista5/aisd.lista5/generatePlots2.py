import pandas as pd
import matplotlib.pyplot as plt
import numpy as np


df = pd.read_csv("zad2IDeletions.csv")

ax = df.plot.scatter(x="length", y="comparisons", label = "comparisons");

ax.set_title("Average comparisons")
fig = ax.get_figure()
fig.savefig(f"plotDump3/zad2DeletionComparisons.jpg", dpi=800)
plt.close()


ax = df.plot.scatter(x="length", y="swaps", label = "swaps");

ax.set_title("Average swaps")
fig = ax.get_figure()
fig.savefig(f"plotDump3/zad2DeletionSwaps.jpg", dpi=800)
plt.close()



df = pd.read_csv("zad2Insertions.csv")

ax = df.plot.scatter(x="length", y="comparisons", label = "comparisons");

ax.set_title("Average comparisons")
fig = ax.get_figure()
fig.savefig(f"plotDump3/zad2InsertionComparisons.jpg", dpi=800)
plt.close()


ax = df.plot.scatter(x="length", y="swaps", label = "swaps");

ax.set_title("Average swaps")
fig = ax.get_figure()
fig.savefig(f"plotDump3/zad2InsertionSwaps.jpg", dpi=800)
plt.close()