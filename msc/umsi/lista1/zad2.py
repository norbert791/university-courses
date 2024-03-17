from pandas import read_csv
from numpy import zeros, linalg, nan_to_num

if __name__ == "__main__":
    data = None
    # read files
    with open("ml-latest-small/ratings.csv", "r") as file:
        data = read_csv(file)

    # Tworzenie macierzy
    data = data.loc[data["movieId"] < 1e4]

    maxUserId = int(data["userId"].max())
    maxMovieId = int(data["movieId"].max())

    arr = zeros((maxUserId, maxMovieId))

    for _, row in data.iterrows():
        arr[int(row["userId"]) - 1, int(row["movieId"]) - 1] = row["rating"]

    # Obliczenie profili
    arr = arr / linalg.norm(arr, axis=0)
    arr = nan_to_num(arr)

    # Wektor z zadania
    my_ratings = zeros((9018, 1))
    my_ratings[2571 - 1] = 5  # patrz movies.csv  2571 - Matrix
    my_ratings[32 - 1] = 4  # 32 - Twelve Monkeys
    my_ratings[260 - 1] = 5  # 260 - Star Wars IV
    my_ratings[1097 - 1] = 4
    my_ratings_norm = my_ratings / linalg.norm(my_ratings)

    # Obliczenie rekomendacji
    result = arr.dot(my_ratings_norm)
    result = result / linalg.norm(result)
    result = arr.T.dot(result)

    data = None
    with open("ml-latest-small/movies.csv", "r") as file:
        data = read_csv(file)
    data = data.loc[data["movieId"] < 1e4]

    data.insert(1, "recommendation", 0.0)

    data["recommendation"] = data.apply(
        lambda row: result[int(row["movieId"] - 1)], axis=1
    )

    data = data[["title", "recommendation"]]
    data.sort_values(by="recommendation", ascending=False, inplace=True)
    print(data.head(10))
