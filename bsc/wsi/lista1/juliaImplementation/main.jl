include("puzzle.jl")

using .Puzzle

function main()
  temp :: Permutation = randomPuzzle(UInt16(20))
  println("Random puzzle: $(permutationString(temp))")
  result = AStarAlgorithm(temp, manhatanDistance)
  result = map(x -> permutationString(x), result)
  println("Result: $(result)")
end

main()