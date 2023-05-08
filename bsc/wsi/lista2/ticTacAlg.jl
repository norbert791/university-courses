module TicTacAlg

export buildMinMaxAlgorithm, possibleWinsForFive, GameState, mockGame, newState, possibleWinsSum

@enum FieldValue begin
  EMPTY = 0
  CROSS = 1
  CIRCLE = 2
end

struct GameState
  nextPlayer::FieldValue
  board::Matrix{FieldValue}
  boardSize::Unsigned

  GameState(nextPlayer, board, boardSize) = new(nextPlayer, board, boardSize)
  GameState(nextPlayer, boardSize) = new(nextPlayer, fill(EMPTY, boardSize, boardSize), boardSize)

end #GameState

function newState(gameState::GameState, move::Tuple{Unsigned, Unsigned})::GameState
  newNextPlayer = gameState.nextPlayer == CROSS ? CIRCLE : CROSS
  newBoard = deepcopy(gameState.board)
  newBoard[move[1], move[2]] = gameState.nextPlayer
  return GameState(newNextPlayer, newBoard, gameState.boardSize)
end #newState

function buildMinMaxAlgorithm(maxDepth:: UInt, heuristic::Function)::Function
  function minMaxHelper(gameState::GameState, depth::UInt, alpha::Number, beta::Number)
    if checkWinCon(gameState)
      resultVal = gameState.nextPlayer == CROSS ? -Inf : Inf
      return resultVal, (0,0)
    end
    
    if checkLoseCon(gameState)
      resultVal = gameState.nextPlayer == CROSS ? Inf : -Inf
      return resultVal, (0,0)
    end #if

    if (depth == maxDepth)
      return heuristic(gameState), (0,0)
    end #if

    index::Tuple{Unsigned, Unsigned} = (0,0)
    bestState::GameState = gameState
    bestVal = gameState.nextPlayer == CROSS ? -Inf : Inf

    if gameState.nextPlayer == CROSS
      for i in 1:gameState.boardSize
        for j in 1:gameState.boardSize
          if (gameState.board[i,j] != EMPTY)
            continue
          end #if
          temp = newState(gameState, (i,j))
          tempVal, _ = minMaxHelper(temp, depth + 1, alpha, beta)
          if tempVal >= bestVal
            bestState = temp
            bestVal = tempVal
            index = (i,j)
          end #if
          alpha = max(alpha, bestVal)
          if alpha >= beta
            return bestVal, index
          end #if
        end #for
      end #for
    end #if

    if gameState.nextPlayer == CIRCLE
      for i in 1:gameState.boardSize
        for j in 1:gameState.boardSize
          if (gameState.board[i,j] != EMPTY)
            continue
          end #if
          temp = newState(gameState, (i,j))
          tempVal, _ = minMaxHelper(temp, depth + 1, alpha, beta)
          if tempVal <= bestVal
            bestState = temp
            bestVal = tempVal
            index = (i,j)
          end #if
          beta = min(beta, bestVal)
          if alpha >= beta
            return bestVal, index
          end #if
        end #for
      end #for
    end #if

    return bestVal, index

  end #minMax

  function minMax(gameState::GameState)
    _, move = minMaxHelper(gameState, UInt(0), -Inf, Inf)
    return move
  end

  return minMax

end #buildMinMaxAlgorithm

@inline function checkPotentialWin(fields::Vector{FieldValue}, player::FieldValue)
  oppositePlayer = player == CROSS ? CIRCLE : CROSS
  playerFieldFound = false

  for val in fields
    if val == player
      playerFieldFound = true
    end #if
    if val == oppositePlayer
      return false
    end #if
  end #for
  
  return playerFieldFound
end

@inline function possibleWinsForFive(game::GameState)::Number
  currentPlayer::FieldValue = game.nextPlayer
  previousPlayer::FieldValue = currentPlayer == CROSS ? CIRCLE : CROSS
  prevFound::Bool = false
  currFound::Bool = false
  board::Matrix{FieldValue} = game.board

  result::Number = 0

  for i in 1:5
    #Check rows
    prevFound = previousPlayer in board[i, 2:4]
    currFound = currentPlayer in board[i, 2:4]
    result += ((board[i, 1] == previousPlayer) + (board[i, 5] == previousPlayer)) * (prevFound && !currFound)
    prevFound = previousPlayer in board[2:4, i]
    currFound = previousPlayer in board[2:4, i]
    result += ((board[1, i] == previousPlayer) + (board[5, i] == previousPlayer)) * (prevFound && !currFound)
  end #for

  prevFound = false
  currFound = false

  for i in 2:4
    prevFound = (board[i, i] == previousPlayer) || prevFound
    currFound = (board[i, i] == currentPlayer)  || currFound
  end #for

  result += ((board[1, 1] == previousPlayer) + (board[5, 5] == previousPlayer)) * (prevFound && !currFound)

  prevFound = false
  currFound = false

  for i in 2:4
    prevFound = (board[6 - i, i] == previousPlayer) || prevFound
    currFound = (board[6 - i, i] == currentPlayer)  || currFound
  end #for

  result += ((board[5, 1] == previousPlayer) + (board[1, 5] == previousPlayer)) * (prevFound && !currFound)

  prevFound = false
  currFound = false

  for i in 0:3
    prevFound = (board[2 + i, 1 + i] == previousPlayer) || prevFound
    currFound = (board[2 + i, 1 + i] == currentPlayer)  || currFound
  end #for

  result += (prevFound && !currFound)

  prevFound = false
  currFound = false

  for i in 0:3
    prevFound = (board[1 + i, 2 + i] == previousPlayer) || prevFound
    currFound = (board[1 + i, 2 + i] == currentPlayer)  || currFound
  end #for

  result += (prevFound && !currFound)

  prevFound = false
  currFound = false

  for i in 0:3
    prevFound = (board[4 - i, 1 + i] == previousPlayer) || prevFound
    currFound = (board[4 - i, 1 + i] == currentPlayer)  || currFound
  end #for

  result += (prevFound && !currFound)

  prevFound = false
  currFound = false

  for i in 0:3
    prevFound = (board[5 - i, 2 + i] == previousPlayer) || prevFound
    currFound = (board[5 - i, 2 + i] == currentPlayer)  || currFound
  end #for

  result += (prevFound && !currFound)

  if previousPlayer == CIRCLE
    result = -result
  end #if

  return result
end #possibleWinsForFive


@inline function possibleWinsSum(gameState::GameState)::Number
  player::FieldValue = gameState.nextPlayer
  altState = GameState(player == CROSS ? CIRCLE : CROSS, gameState.board, gameState.boardSize)
  return possibleWinsForFive(gameState) + possibleWinsForFive(altState)
end

function checkWinCon(gameState::GameState)::Bool
  board = gameState.board
  boardSize = gameState.boardSize
  result = 0

  for i in 1:boardSize
    for j in 1:(boardSize - 3)
      arr = @view(board[i, :])
      temp = map(x -> x == CROSS, arr[j:(j + 3)])
      temp2 = map(x -> x == CIRCLE, arr[j:(j + 3)])
      result += all(temp) + all(temp2)
    end #for
  end #for

  for i in 1:(boardSize - 3)
    for j in 1:(boardSize)
      arr = @view(board[:, j])
      temp = map(x -> x == CROSS, arr[i:(i + 3)])
      temp2 = map(x -> x == CIRCLE, arr[i:(i + 3)])
      result += all(temp) + all(temp2)
    end #for
  end #for

  for i in 1:(boardSize - 3)
    for j in 1:(boardSize - 3)
      arr = fill(EMPTY, 4)
      for k in 0:3
        arr[k + 1] = board[i + k, j + k] 
      end #for
      temp = map(x -> x == CROSS, arr)
      temp2 = map(x -> x == CIRCLE, arr)
      result += all(temp) + all(temp2)
    end #for
  end #for

  for i in 4:(boardSize)
    for j in 1:(boardSize - 3)
      arr = fill(EMPTY, 4)
      for k in 0:3
        arr[k + 1] = board[i - k, j + k] 
      end #for
      temp = map(x -> x == CROSS, arr)
      temp2 = map(x -> x == CIRCLE, arr)
      result += all(temp) + all(temp2)
    end #for
  end #for

  return result > 0
end #checkWinCon

function checkLoseCon(gameState::GameState)::Bool
  board = gameState.board
  boardSize = gameState.boardSize
  result = 0

  for i in 1:boardSize
    for j in 1:(boardSize - 2)
      arr = @view(board[i, :])
      temp = map(x -> x == CROSS, arr[j:(j + 2)])
      temp2 = map(x -> x == CIRCLE, arr[j:(j + 2)])
      result += all(temp) + all(temp2)
    end #for
  end #for

  for i in 1:(boardSize - 2)
    for j in 1:(boardSize)
      arr = @view(board[:, j])
      temp = map(x -> x == CROSS, arr[i:(i + 2)])
      temp2 = map(x -> x == CIRCLE, arr[i:(i + 2)])
      result += all(temp) + all(temp2)
    end #for
  end #for

  for i in 1:(boardSize - 2)
    for j in 1:(boardSize - 2)
      arr = fill(EMPTY, 3)
      for k in 0:2
        arr[k + 1] = board[i + k, j + k] 
      end #for
      temp = map(x -> x == CROSS, arr)
      temp2 = map(x -> x == CIRCLE, arr)
      result += all(temp) + all(temp2)
    end #for
  end #for

  for i in 3:(boardSize)
    for j in 1:(boardSize - 2)
      arr = fill(EMPTY, 3)
      for k in 0:2
        arr[k + 1] = board[i - k, j + k] 
      end #for
      temp = map(x -> x == CROSS, arr)
      temp2 = map(x -> x == CIRCLE, arr)
      result += all(temp) + all(temp2)
    end #for
  end #for

  return result > 0
end #checkLoseCon

function checkDraw(gameState::GameState)
  for v in gameState.board
    if v == EMPTY
      return false
    end #if
  end #for
  
  return true
end

function mockGame(cross:: Function, circle:: Function)::FieldValue #returns winner or EMPTY if draw
  gameState = GameState(CROSS, 5)
  depth = 6
  crossMinMax = buildMinMaxAlgorithm(UInt(depth), cross)
  circleMinMax = buildMinMaxAlgorithm(UInt(depth), circle)
  movesDone = Set()
  gameStates = Set()

  while true
    if checkWinCon(gameState)
      return if (gameState == CIRCLE) CROSS else CIRCLE end
    end #if
    
    if checkLoseCon(gameState)
      return if (gameState == CIRCLE) CIRCLE else CROSS end
    end #if
    
    if checkDraw(gameState)
      return EMPTY
    end #if

    
    temp = missing
    if gameState.nextPlayer == CROSS
      temp = crossMinMax(gameState)
      gameState = newState(gameState, temp)
    else
      temp = circleMinMax(gameState)
      gameState = newState(gameState, temp)
    end #if

    @assert !(temp in movesDone)
    @assert !(gameState in gameStates)
    push!(gameStates, temp)
    push!(movesDone, temp)

    @info "Turn done"
    # break #TODO: remove this, addded for debuging purposes
  end #while

  @warn("[mockGame] Invalid value returned")
  return EMPTY
end #mockGame

end #module