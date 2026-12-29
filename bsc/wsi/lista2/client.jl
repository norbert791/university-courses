include("ticTacAlg.jl")
using .TicTacAlg
import Sockets

function runClientFor(address, port, player::TicTacAlg.FieldValue, maxDepth::Unsigned)
  algorithm = buildMinMaxAlgorithm(maxDepth, possibleWinsSum)
  messageSize = 16
  buffer::Vector{UInt8} = zeros(UInt8, messageSize)

  # try
    socket::Sockets.TCPSocket = Sockets.connect(address, parse(Int, port))
    @info "Connected successfuly"
    # readbytes!(socket, buffer, messageSize, all=true)
    str = String(readavailable(socket))
    @info "Server message: $str"
    str = player == TicTacAlg.CROSS ? "1" : "2"
    write(socket, str)

    gameFinished::Bool = false
    gameState = GameState(player, 5)

    while !gameFinished
      buffer = zeros(UInt8, messageSize)
      # readbytes!(socket, buffer, messageSize)
      str = String(readavailable(socket))
      @info "Server message $str"
      msg = parse(UInt64, str)
      move = mod(msg, 100)
      msg = div(msg, 100)

      if move != 0
        gameState = newState(gameState, (div(move, 10) |> Unsigned, mod(move, 10) |> Unsigned))
      end #if

      if msg == 0 || msg == 6
        newMove = algorithm(gameState)
        gameState = newState(gameState, newMove)
        translatedMove = newMove[1] * 10 + newMove[2]
        @info "Writing $(string(translatedMove))"
        write(socket, string(translatedMove))
        @info "Write finished"
      else
        gameFinished = true
        v = [
          "You won",
          "You lost",
          "Draw",
          "You won. Opponent error",
          "You lost. Your error"
        ]
        @info v[msg]
      end #if
    end #while
      
    close(socket)
  # catch except
    # showerror(stdout, except)
    # println("\n")
  end
# end

function main()
  if length(ARGS) != 4
    println("Incorrect number of arguments")
  end #if
  address = ARGS[1]
  port = ARGS[2]
  player = ARGS[3] == "1" ? TicTacAlg.CROSS : TicTacAlg.CIRCLE
  maxDepth = parse(UInt, ARGS[4])  
  runClientFor(address, port, player, maxDepth)
end

main()
