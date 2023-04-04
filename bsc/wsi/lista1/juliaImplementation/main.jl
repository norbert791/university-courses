include("puzzle.jl")

using .Puzzle

function main()
  t1 = Permutation(0xfedcba9876543210)
  t2 = Permutation(0xfedcba9876543210)
  # temp :: Permutation = Permutation(0xed9cbaf876543210) 
  temp :: Permutation = randomPuzzle(UInt16(60))
  # println("Random puzzle: $(permutationString(temp))")
  println("Random puzzle: ")
  showPermutation(temp)
  result = AStarAlgorithm(temp, manhatanDistance)
  result = map(x -> permutationString(x), result)
  println("Result: $(result)")
end

main()