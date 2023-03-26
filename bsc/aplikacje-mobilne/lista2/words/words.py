from nltk.corpus import words
from random import sample
wordList = words.words()

temp = sample(wordList, 1000)

with open("words.txt", "w") as file:
  for word in temp:
    file.write(f"<item>{word}</item>\n")