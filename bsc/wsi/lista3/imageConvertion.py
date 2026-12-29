from PIL import Image
from os import listdir
from os.path import join

for filename in listdir('data'):
  name = join('data', filename)
  image = Image.open(name)
  image = image.resize((28, 28))
  image = image.convert('L')
  image.save(join('convertedData', filename))