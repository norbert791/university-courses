import pandas as pd
import matplotlib.pyplot as plt

df = pd.read_csv("dumps/zad5comps.csv")

ax = df.plot.scatter(x="Size", y='QuickSortSelect', label="QuickSortSelect", color="orange")
df.plot.scatter(x="Size", y="DualSelect", label="Dual pivot select", color="blue", ax=ax)
df.plot.scatter(x="Size", y="QuickSort", label="QuickSort", color="red", ax=ax)
df.plot.scatter(x="Size", y="DualPivot", label="DualPivot", color="green", ax=ax)

ax.set_xlabel("Number of elements")
ax.set_ylabel("Number of comparisons")
ax.set_title(f"Average Comparisons")

fig = ax.get_figure()

fig.savefig(f"plots/plotDump/zad5Comps.jpg")

plt.close()

df = pd.read_csv("dumps/zad5swaps.csv")

ax = df.plot.scatter(x="Size", y='QuickSortSelect', label="QuickSortSelect", color="orange")
df.plot.scatter(x="Size", y="DualSelect", label="Dual pivot select", color="blue", ax=ax)
df.plot.scatter(x="Size", y="QuickSort", label="QuickSort", color="red", ax=ax)
df.plot.scatter(x="Size", y="DualPivot", label="DualPivot", color="green", ax=ax)

ax.set_xlabel("Number of elements")
ax.set_ylabel("Number of swaps")
ax.set_title(f"Average swaps")

fig = ax.get_figure()

fig.savefig(f"plots/plotDump/zad5Swaps.jpg")

plt.close()

df = pd.read_csv("dumps/zad5times.csv")

ax = df.plot.scatter(x="Size", y='QuickSortSelect', label="QuickSortSelect", color="orange")
df.plot.scatter(x="Size", y="DualSelect", label="Dual pivot select", color="blue", ax=ax)
df.plot.scatter(x="Size", y="QuickSort", label="QuickSort", color="red", ax=ax)
df.plot.scatter(x="Size", y="DualPivot", label="DualPivot", color="green", ax=ax)

ax.set_xlabel("Number of elements")
ax.set_ylabel("Average time")
ax.set_title(f"Average time [ns]")

fig = ax.get_figure()

fig.savefig(f"plots/plotDump/zad5times.jpg")

plt.close()

df = pd.read_csv("dumps/zad5Qs.csv")

ax = df.plot.scatter(x="Size", y='QS comps', label="QuickSort", color="orange")
df.plot.scatter(x="Size", y="SelSort comps", label="QuickSortSelection", color="blue", ax=ax)

ax.set_xlabel("Number of elements")
ax.set_ylabel("Number of comparisons")
ax.set_title(f"Average Comparisons")

fig = ax.get_figure()

fig.savefig(f"plots/plotDump/zad5QsComps.jpg")

plt.close()

df = pd.read_csv("dumps/zad5Qs.csv")

ax = df.plot.scatter(x="Size", y='QS time', label="QuickSort", color="orange")
df.plot.scatter(x="Size", y="SelSort time", label="QuickSortSelection", color="blue", ax=ax)

ax.set_xlabel("Number of elements")
ax.set_ylabel("Time [ns]")
ax.set_title(f"Average time")

fig = ax.get_figure()

fig.savefig(f"plots/plotDump/zad5QsTime.jpg")

plt.close()