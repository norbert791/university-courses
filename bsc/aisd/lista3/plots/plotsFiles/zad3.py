import matplotlib.pyplot as plt
import numpy as np
import pandas as pd


tab = ["0", "1", "2", "3", "4", "r"]
dict = {"0" : "beginning", "1" : "left mid", "2" : "mid", "3" : "right mid", "4" : "end", "r" : "random"}

for l in tab:

    df = pd.read_csv(f'dumps/zad3{l}.csv')

    ax = df.plot.scatter(x="Size", y="k=3 comparisons", label="k=3", color="orange")
    df.plot.scatter(x="Size", y=f"k=5 comparisons", label="k=5", color="blue", ax=ax)
    df.plot.scatter(x="Size", y=f"k=7 comparisons", label="k=7", color="red", ax=ax)
    df.plot.scatter(x="Size", y=f"k=9 comparisons", label="k=9", color="green", ax=ax)

    ax.set_xlabel("Number of elements")
    ax.set_ylabel("Number of comparisons")
    ax.set_title(f"Average Comparisons ({dict[l]})")

    fig = ax.get_figure()



    fig.savefig(f"plots/plotDump/zad3{l}Comps.jpg")

    plt.close()

    ax = df.plot.scatter(x="Size", y=f"k=3 swaps", label="k=3", color="orange")
    df.plot.scatter(x="Size", y=f"k=5 swaps", label="k=5", color="blue", ax=ax)
    df.plot.scatter(x="Size", y=f"k=7 swaps", label="k=7", color="red", ax=ax)
    df.plot.scatter(x="Size", y=f"k=9 swaps", label="k=9", color="green", ax=ax)

    ax.set_xlabel("Number of elements")
    ax.set_ylabel("Number of swaps")
    ax.set_title(f"Average Swaps ({dict[l]})")

    fig = ax.get_figure()

    fig.savefig(f"plots/plotDump/zad3{l}Swaps.jpg")

    plt.close()

    