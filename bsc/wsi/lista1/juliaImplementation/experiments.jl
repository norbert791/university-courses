include("puzzle.jl")
using .Puzzle

function main()
  numberOfTries = 100
  shuffleSize = 150
  
  open("expRes.csv", "w") do file
    write(file, "instanceSize,manhatanDistance,inversionDistance\n")
  end #open

  for i in 1:numberOfTries
    println("Iteration: $i")
    temp = randomSolvablePuzzle(UInt16(shuffleSize))
    _, obs1 = AStarAlgorithm(temp, manhatanDistance)
    _, obs2 = AStarAlgorithm(temp, inversionDistance)

    if (obs1.pathLength != obs2.pathLength)
      @warn "Different path lengths"
    end #if

    open("expRes.csv", "a") do file
      write(file, "$(obs1.pathLength), $(obs1.visitedNodes), $(obs2.visitedNodes)\n")
    end #open
  end #for

end #main

main()