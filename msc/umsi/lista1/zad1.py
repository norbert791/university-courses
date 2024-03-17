from pandas import read_csv, merge, DataFrame
from numpy import zeros, linalg
from matplotlib import pyplot as plt

if __name__ == "__main__":
    data = None
    # read files
    with open("ml-latest-small/ratings.csv", "r") as file:
        data = read_csv(file)
    # plot axes
    mVals = [10, 1000, 10000]
    eVals = []
    for m in mVals:
        # Get users
        userData = data.loc[data["movieId"] == 1]
        # Get Toy Story ratings
        yArr = userData["rating"].values
        # Order users
        userData.insert(0, "orderingNum", range(0, len(userData)))
        # Get 'm' movies, exclude Toy Story
        movies = data.loc[data["movieId"] <= m]
        movies = movies.loc[movies["movieId"] != 1]
        # Get users and their order
        userData = userData[["userId", "orderingNum"]]
        # Get users that rated Toy Story and their ratings for other movies
        merged = merge(movies, userData, on="userId", how="inner")

        xArr = zeros((len(userData["userId"].unique()), m - 1))

        for _, row in merged.iterrows():
            xArr[int(row["orderingNum"]), int(row["movieId"]) - 2] = row["rating"]

        result = linalg.lstsq(xArr, yArr, rcond=None)[0]

        computedY = xArr.dot(result)
        e = (abs((yArr - computedY) / yArr)).mean()

        eVals.append(e)

    plt.xlabel("m")
    plt.ylabel("Average relative error [log]")
    plt.yscale("log")
    plt.scatter(mVals, eVals)
    plt.savefig("zad1_plot.png")
    plt.close()

    mVals = [10, 100, 200, 500, 1000, 10000]
    eVals = []
    for m in mVals:
        # Get users
        userData = data.loc[data["movieId"] == 1]
        # Get Toy Story ratings
        yArr = userData["rating"].values
        # Order users
        userData.insert(0, "orderingNum", range(0, len(userData)))
        if len(userData) != 215 or len(yArr) != 215:
            raise "Wrong number of users"

        # Get 'm' movies, exclude Toy Story
        movies = data.loc[data["movieId"] <= m]
        movies = movies.loc[movies["movieId"] != 1]
        # Get users and their order
        userData = userData[["userId", "orderingNum"]]
        # Get users that rated Toy Story and their ratings for other movies
        merged = merge(movies, userData, on="userId", how="inner")

        xArr = zeros((len(userData["userId"].unique()), m - 1))

        for _, row in merged.iterrows():
            xArr[int(row["orderingNum"]), int(row["movieId"]) - 2] = row["rating"]

        result = linalg.lstsq(xArr[:200], yArr[:200], rcond=None)[0]

        computedY = xArr[200:].dot(result)

        print(f"Table for m = {m}")
        frame = DataFrame(columns=["predicted y", "actual y"])
        frame["predicted y"] = computedY
        frame["actual y"] = yArr[200:]
        print(frame)
        print("")
