import pandas as pd
import matplotlib.pyplot as plt
import numpy as np


df = pd.read_csv("zad4.csv")

ax = df.plot.scatter(x="length", y="comparisons", label = "comparisons");

ax.set_title("Average comparisons")
fig = ax.get_figure()
fig.savefig(f"plotDump3/zad4.jpg", dpi=800)
plt.close()