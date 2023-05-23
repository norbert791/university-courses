import tensorflow as tf
import numpy as np
import matplotlib.pyplot as plt
from keras.datasets import mnist


(train_images, train_labels), (test_images, test_labels) = mnist.load_data()

print(train_images.shape)
print(set(train_labels))
print(len(test_images), len(test_labels))

class_names = ['zero', 'one', 'two', 'three', 'four', 'five', 'six', 'seven', 'eight', 'nine']

train_images = train_images / 255.0

test_images = test_images / 255.0


model = tf.keras.Sequential([
  #images are of size 28x28
  tf.keras.layers.Flatten(input_shape=(28, 28)),
  tf.keras.layers.Dense(128, activation='sigmoid'),
  tf.keras.layers.Dense(128, activation='tanh'),
  tf.keras.layers.Dense(10)
])

optimizer = tf.keras.optimizers.Adagrad(learning_rate=0.01)
model.compile(optimizer=optimizer, loss=tf.keras.losses.SparseCategoricalCrossentropy(from_logits=True), metrics=['accuracy'])

model.fit(train_images, train_labels, epochs=10)

test_loss, test_acc = model.evaluate(test_images,  test_labels, verbose=2)

print('\nTest accuracy:', test_acc)

model.save('Adagrad_lr_0_01_SCCrossEntropy.h5')