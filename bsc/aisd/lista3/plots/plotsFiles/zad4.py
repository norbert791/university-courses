import matplotlib.pyplot as plt
import numpy as np
import pandas as pd

df = pd.read_csv("dumps/zad4ComparisonsDump.csv")

ax = df.plot.scatter(x="n", y='Left', label="Left", color="orange")
df.plot.scatter(x="n", y="mid", label="Mid", color="blue", ax=ax)
df.plot.scatter(x="n", y="right", label="Right", color="green", ax=ax)
df.plot.scatter(x="n", y="Out of array", label="Out of array", color="red", ax=ax)
df.plot.scatter(x="n", y="random", label="Random", color="magenta", ax=ax)

ax.set_xlabel("Number of elements")
ax.set_ylabel("Number of comparisons")
ax.set_title(f"Average Comparisons")

fig = ax.get_figure()

fig.savefig(f"plots/plotDump/zad4comps.jpg")

plt.close()

df = pd.read_csv("dumps/zad4TimesDump.csv")

ax = df.plot.scatter(x="n", y='Left', label="Left", color="orange")
df.plot.scatter(x="n", y="mid", label="Mid", color="blue", ax=ax)
df.plot.scatter(x="n", y="right", label="Right", color="green", ax=ax)
df.plot.scatter(x="n", y="Out of array", label="Out of array", color="red", ax=ax)
df.plot.scatter(x="n", y="random", label="Random", color="magenta", ax=ax)

ax.set_xlabel("Number of elements")
ax.set_ylabel("Time [ns]")
ax.set_title(f"Average comparisons")

fig = ax.get_figure()

fig.savefig(f"plots/plotDump/zad4time.jpg")
