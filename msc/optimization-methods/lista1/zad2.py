#!/usr/bin/env python3

# author: Norbert Jaśniewicz

from pandas import read_csv

if __name__ == "__main__":
    df = read_csv("zad2.csv")

    header = []
    for col in df.columns:
        header.append(col)
    header = header[1:]

    assign = str.join(" ", header)

    print(f"param distances : {assign} := ")

    for city in df.index:
        toPrint = []
        for city2 in df.columns:
            toPrint.append(str(df.loc[city][city2]))
        print(str.join(" ", toPrint))
