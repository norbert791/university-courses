include("puzzle.jl")

using .Puzzle

function main()
  temp :: Permutation = Permutation(0x0123456789abcdef) 
  println(inversionDistance(temp))
end

main()