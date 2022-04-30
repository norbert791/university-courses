import matplotlib.pyplot as plt
import numpy as np
import pandas as pd

df = pd.read_csv("dumps/zad3Dump.csv")



tab = ["5", "7", "9"]

tab2 = ["blue", "green", "red"]

counter = 0

ax = df.plot.scatter(x="Size", y='Comparisons', label="k=3", color="orange")

for l in tab:
    df.plot.scatter(x="Size", y='Comparisons', label=f"l={l}", color=f"{tab2[counter]}", ax=ax)
    counter += 1

fig = ax.get_figure()

ax.set_xlabel("Number of elements")
ax.set_ylabel("Number of comparisons")
ax.set_title(f"Average Comparisons ({dict[l]})")

fig.savefig("plots/plotDump/zad3Comparisons.jpg")
plt.close()

counter = 0

ax = df.plot.scatter(x="Size", y='Swaps', label="k=3", color="orange")

for l in tab:
    df.plot.scatter(x="Size", y='Swaps', label=f"l={l}", color=f"{tab2[counter]}", ax=ax)
    counter += 1

fig = ax.get_figure()

fig.savefig("plots/plotDump/zad3Swaps.jpg")
plt.close()

    