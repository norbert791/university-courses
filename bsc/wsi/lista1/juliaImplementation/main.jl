include("puzzle.jl")

using .Puzzle

function main()
  t1 = Permutation(0xfedcba9876543210)
  t2 = Permutation(0xfedcba9876543210)
  # temp :: Permutation = Permutation(0xed9cbaf876543210) 
  #temp :: Permutation = randomPuzzle(UInt16(100))
  # println("Random puzzle: $(permutationString(temp))")
  println("Random puzzle: ")
  showPermutation(temp)
  result, obs::Observability = AStarAlgorithm(temp, manhatanDistance)
  if isnothing(result)
    println("Permutation unsolvable")
    return
  end #if
  result = map(x -> Int8(x), result)
  println("Result: $(result)\nNumber of steps: $(obs.pathLength)\nVisited states: $(obs.visitedNodes)")
end

main()