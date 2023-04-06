include("puzzle.jl")

using .Puzzle

function main()
  hardPerm :: Permutation = Permutation(0x3620451c8a9b7def)
  # temp :: Permutation = Permutation(0xed9cbaf876543210) 
  #temp :: Permutation = randomPuzzle(UInt16(100))
  temp :: Permutation = hardPerm #randomSolvablePuzzle(UInt16(80))
  println("Random puzzle: ")
  showPermutation(temp)
  result, obs :: Observability = AStarAlgorithm(temp, manhatanDistance)
  if isnothing(result)
    println("Permutation unsolvable")
    return
  end #if
  result = map(x -> Int8(x), result)
  println("Manhatan:")
  println("Result: $(result)\nNumber of steps: $(obs.pathLength)\nVisited states: $(obs.visitedNodes)")
  result, obs = AStarAlgorithm(temp, inversionDistance)
  result = map(x -> Int8(x), result)
  println("Inversions:")
  println("Result: $(result)\nNumber of steps: $(obs.pathLength)\nVisited states: $(obs.visitedNodes)")
end

main()