#!/bin/bash
# Generate LaTeX code to include all images in the 'plots' directory

echo '\documentclass{article}'
echo '\usepackage{graphicx}'
echo '\usepackage{pgffor}'
echo '\begin{document}'
echo '\newcommand{\plotdirectory}{plots}'
echo '\newcommand{\includefiles}{'
echo '\foreach \file in {'

for img in plots/*.{png,jpg,jpeg}; do
  basename=$(basename "$img")
  echo "    $basename,"
done

echo '}'
echo '{'
echo '    \includegraphics[width=\linewidth]{\plotdirectory/\file}'
echo '    \clearpage'
echo '}'
echo '}'
echo '\includefiles'
echo '\end{document}'