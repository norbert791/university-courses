module GomokuAlg

@enum FieldValue begin
  EMPTY = 0,
  CROSS = 1,
  CIRCLE = 2
end

struct GameState
  nextPlayer::FieldValue
  board::Matrix{FieldValue}
  boardSize::Unsigned
end #GameState

function newState(gameState::GameState, move::Tuple{Unsigned, Unsigned})::GameState
  newNextPlayer = if (gameState.nextPlayer == CROSS) CIRCLE else CROSS
  newBoard = deepcopy(gameState.board)
  newBoard[move] = gameState.nextPlayer
  return GameState(newNextPlayer, newBoard, gameState.boardSize)
end #newState

function buildMinMaxAlgorithm(maxDepth: UInt, heuristic::Function)::Function
  function minMaxHelper(gameState::GameState, depth::UInt, alpha, beta)
    if (depth == maxDepth)
      return heuristic(gameState), (0,0)
    end #if
    
    resultIndex = (1,1)
    result = newState(gameState, resultIndex), 
    resultVal, _ = minMaxHelper(temp, depth + 1, alpha, beta)

    if gameState.nextPlayer == CROSS
      for i in 1:gameState.boardSize
        for j in 1:gameState.boardSize
          temp = newState(gameState, (i,j))
          tempVal, _ = minMaxHelper(temp, depth + 1, alpha, beta)
          if tempVal > resultVal
            result = temp
            resultVal = tempVal
            resultIndex = (i,j)
          end #if
          alpha = max(alpha, resultVal)
          if alpha >= beta
            return resultValm, resultIndex
          end #if
        end #for
      end #for
    end #if

    if gameState.nextPlayer == CIRCLE
      for i in 1:gameState.boardSize
        for j in 1:gameState.boardSize
          temp = newState(gameState, (i,j))
          tempVal, _ = minMaxHelper(temp, depth + 1, alpha, beta)
          if tempVal < resultVal
            result = temp
            resultVal = tempVal
            resultIndex = (i,j)
          end #if
          beta = min(beta, bestVal)
          if alpha >= beta
            return resultValm, resultIndex
          end #if
        end #for
      end #for
    end #if

    return resultVal, resultIndex

  end #minMax

  function minMax(gameState::GameState)
    _, result = minMaxHelper(gameState, 0, -Inf, Inf)
    return result
  end

  return minMax

end #buildMinMaxAlgorithm



end #module