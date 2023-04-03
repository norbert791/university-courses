include("puzzle.jl")

using .Puzzle

struct Perm
  data :: UInt64
end #Perm



function main()
  t = Perm(UInt64(5))
  w :: UInt64 = UInt64(4)
  println(sizeof(t))
  println(sizeof(w))
  # temp :: UInt64 = randomPuzzle(UInt16(20))
  # println("Random puzzle: $(permutationString(temp))")
  # result = AStarAlgorithm(temp, manhatanDistance)
  # result = map(x -> permutationString(x), result)
  # println("Result: $(result)")
end

main()