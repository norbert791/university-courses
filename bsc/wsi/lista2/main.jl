include("ticTacAlg.jl")
using .TicTacAlg

function main()
  t = TicTacAlg.mockGame(TicTacAlg.posibleWins, TicTacAlg.posibleWins)
  @show t
end #main

main()