include("ticTacAlg.jl")
using .TicTacAlg
using ProfileView
using Traceur
using StatProfilerHTML

function main()
  @time TicTacAlg.mockGame(TicTacAlg.possibleWinsSum, TicTacAlg.possibleWinsSum)
  # t = readline()
end #main

main()