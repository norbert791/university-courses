import matplotlib.pyplot as plt
import numpy as np
import pandas as pd


tab = ["0", "1", "2", "3", "4", "t"]
dict = {"0" : "beginning", "1" : "left mid", "2" : "mid", "3" : "right mid", "4" : "end", "t" : "total"}

for l in tab:

    df = pd.read_csv(f'dumps/zad2{l}.csv')

    ax = df.plot.scatter(x="Size", y='Random comparisons', label="Random select", color="orange")
    df.plot.scatter(x="Size", y="Deterministic comparisons", label="Select", color="blue", ax=ax)

    ax.set_xlabel("Number of elements")
    ax.set_ylabel("Number of comparisons")
    ax.set_title(f"Average Comparisons ({dict[l]})")

    fig = ax.get_figure()



    fig.savefig(f"plots/plotDump/zad2{l}Comps.jpg")

    plt.close()

    ax = df.plot.scatter(x="Size", y='Random swaps', label="Random select", color="orange")
    df.plot.scatter(x="Size", y="Deterministic swaps", label="Select", color="blue", ax=ax)

    ax.set_xlabel("Number of elements")
    ax.set_ylabel("Number of swaps")
    ax.set_title(f"Average Swaps ({dict[l]})")

    fig = ax.get_figure()

    fig.savefig(f"plots/plotDump/zad2{l}Swaps.jpg")

    plt.close()