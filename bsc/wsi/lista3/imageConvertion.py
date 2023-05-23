from PIL import Image
from os import listdir
from os.path import join

for filename in listdir('data'):
  name = join('data', filename)
  image = Image.open(name)  # Replace 'path_to_test_image.jpg' with the actual path to your image
  # Resize the image to match the MNIST dataset image size (28x28)
  image = image.resize((28, 28))

  # Convert the image to grayscale
  image = image.convert('L')

  image.save(join('formatted_data', filename))