import tensorflow_decision_forests as tfdf
import pandas as pd
from keras.datasets import mnist

(x_train, y_train), (x_test, y_test) = mnist.load_data()

# Reshape the images to a flat vector

x_train = x_train.reshape((x_train.shape[0], -1))
x_test = x_test.reshape((x_test.shape[0], -1))

# Convert the data to a Pandas DataFrame
train_df = pd.DataFrame(x_train, dtype=float)
train_df["label"] = y_train

test_df = pd.DataFrame(x_test, dtype=float)
test_df["label"] = y_test

train_df.columns = list(
    map(lambda x: str(f"atr_{x}" if x != "label" else x), train_df.columns)
)
test_df.columns = list(
    map(lambda x: str(f"atr_{x}" if x != "label" else x), test_df.columns)
)

# Define the model
model = tfdf.keras.RandomForestModel()

# Train the model
train_data = tfdf.keras.pd_dataframe_to_tf_dataset(train_df, label="label")
model.fit(train_data)

test_data = tfdf.keras.pd_dataframe_to_tf_dataset(test_df, label="label")

print("Summary")

model.summary()

print("Evaluation")
# Evaluate the model.
model.compile(metrics=["accuracy"])
ev = model.evaluate(test_data, return_dict=True)
print()
print("Evaluation 2")
for name, value in ev.items():
    print(f"{name}: {value:.4f}")

# Export the model to a SavedModel.
model.save("project/model")
