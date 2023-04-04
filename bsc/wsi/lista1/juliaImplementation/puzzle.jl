module Puzzle

export permutationString, randomPuzzle, manhatanDistance, AStarAlgorithm, Permutation, showPermutation
import  DataStructures


# const UInt64 = UInt64

#=
new Representation:
  map positions in grid to blocks
=#
struct Permutation 
  value :: UInt64
end #Permutation

function generateNeighbourArray() :: Vector{Vector{UInt8}}
  result :: Vector{Vector{UInt8}} = []
  for i in 1:16
    newRes = []
    if i % 4 != 1
      push!(newRes, i - 1)
    end #if

    if i % 4 > 0
      push!(newRes, i + 1)
    end #if

    if i <= 12
      push!(newRes, i + 4)
    end #if

    if i > 4
      push!(newRes, i - 4)
    end #if
    push!(result, newRes)
  end #for

  return result
end #generateNeighbourArray

setterMaskArray :: Vector{UInt64} = [~(UInt64(0xF) << (index * 4)) for index in 0:15]
getterMaskArray :: Vector{UInt64} = [(UInt64(0xF) << (index * 4)) for index in 0:15]
neighbourArray  :: Vector{Vector{UInt8}} = generateNeighbourArray()
# println(neighbourArray)

function setPermAt(perm :: Permutation, index :: UInt8, value :: UInt64) :: Permutation
  
  permVal = perm.value
  value -= 1
  value <<= (index - 1) * 4
  permVal &= setterMaskArray[index]
  permVal |= value
  
  return Permutation(permVal)

end #setPermAt

function getPermAt(perm :: Permutation, index :: UInt8) :: UInt64
  value :: UInt64 = perm.value & getterMaskArray[index]
  value >>= (index - 1) * 4
  return UInt8(value) + UInt8(1)
end #getPermAt

function findEmpty(perm :: Permutation) :: UInt8
  for i::UInt8 in 1:16
    if getPermAt(perm, i) == UInt8(16)
      return i
    end #if
  end #for
  throw(error("dupa"))
  return 0x0
end

function permutationString(perm :: Permutation) :: String
  result :: String = "("
  for i::UInt8 in 1:15
    result *= string(getPermAt(perm, i))
    result *= ", "
  end #for

  result *= string(getPermAt(perm, UInt8(16)))
  result *= ")"

  return result
end #permutationString

function showPermutation(perm :: Permutation)
  grid :: Matrix{UInt8} = zeros(4,4)
  for i::UInt8 in 1:16
    ind = getPermAt(perm, i)
    grid[div(i - 1,  4) + 1, mod1(i, 4)] = ind
  end #for
  temp = map(x -> Int(x), grid)
  println("------------")
  for i in 1:4
    println(temp[i, :])
  end #for
  println("------------")
end

function getNeighbours(perm :: Permutation) :: Vector{Permutation}
  #get Neighbouring fields of the empty one.
  emptyField = findEmpty(perm)
  neighbours = neighbourArray[emptyField]
  # println(map(x -> Int(x), neighbours))
  result :: Vector{Permutation} = []
  #Current position of empty field

  for index in neighbours
    #WARNING: We are utilizing the fact that Permutation is UInt64
    permCopy = perm
    #Swap values in array
    temp = getPermAt(permCopy, index)
    permCopy = setPermAt(permCopy, index, UInt64(16))
    permCopy = setPermAt(permCopy, emptyField, temp)
    push!(result, permCopy)
  end #for    

  return result
end

mutable struct PermutationData
  gCost :: UInt16
  hCost :: UInt16
  predecessor :: Union{Permutation, Nothing}
end #struct

function AStarAlgorithm(perm :: Permutation, heuristic :: Function) :: Vector{Permutation}
  goal :: Permutation = Permutation(0x0)
  for i::UInt8 in 1:16
    goal = setPermAt(goal, i, UInt64(i))
  end #for
  
  fCost(data :: PermutationData) :: UInt16 = data.gCost + data.hCost

  queue :: DataStructures.PriorityQueue{Permutation, UInt16} =
           DataStructures.PriorityQueue{Permutation, UInt16}()
  
  data :: Dict{Permutation, PermutationData} = Dict()

  data[perm] = PermutationData(0, heuristic(perm), nothing)
  DataStructures.enqueue!(queue, perm, 0)

  function generateResult()
    perm = goal
    result = []
    while !isnothing(perm)
      push!(result, perm)
      perm = data[perm].predecessor
    end #while

    return result
  end #generateResult

  while !isempty(queue)
    currentNode = DataStructures.dequeue!(queue)
    neighbours = getNeighbours(perm)
    gCost = data[currentNode].gCost + 1
    
    for node in neighbours
      if node == goal
        data[node] = PermutationData(gCost, 0, currentNode)
        return generateResult()
      end #if
      if haskey(queue, node) && data[node].gCost < gCost
        continue        
      elseif haskey(data, node) && data[node].gCost < gCost
        continue
      elseif !haskey(data, node)
        #Avoid computing heuristic value more than once
        data[node] = PermutationData(gCost, heuristic(node), currentNode)
      else
        data[node].gCost = gCost
        data[node].predecessor = currentNode
      end #if
      if haskey(queue, node)
        delete!(queue, node)
      end #if
      DataStructures.enqueue!(queue, node, fCost(data[node]))
    end #for
  end #while

  return []
end

function randomPuzzle(maxMoves :: UInt16) :: Permutation
  goal :: Permutation = Permutation(0x0)
  for i::UInt8 in 1:16
    goal = setPermAt(goal, i, UInt64(i))
  end #for

  # showPermutation(goal)

  for _ in 1:maxMoves
    moves = getNeighbours(goal)
    # println("Neighbours:")
    # for m in moves
    #   showPermutation(m)
    # end #for
    # println("EOF neighbours")
    goal = rand(moves)
    # showPermutation(goal)
  end #for

  return goal
end #randomPuzzle

function mapCoordinates(num :: UInt8) :: Tuple{UInt8, UInt8}
  x = div(num - 1, 4) + 1
  y = (num - 1) % 4 + 1
  return (x, y)
end #mapCoordinates

distances :: Matrix{UInt16} = zeros(16, 16)

function populateDistances()
  function distance(num1 :: UInt8, num2 :: UInt8) :: UInt16
    x1, y1 = mapCoordinates(num1)
    x2, y2 = mapCoordinates(num2)
    return abs(x1 - x2) + abs(y1 - y2)
  end #distance

  for i::UInt8 in 1:16
    for j::UInt8 in 1:16
      distances[i, j] = distance(i, j)
    end #for
  end #for

end #populateDistances

#Call populateDistances
populateDistances()
#EOF call populateDistances

function manhatanDistance(perm :: Permutation) :: UInt16
  result :: UInt16 = 0
  for i::UInt8 in 1:16
    temp = getPermAt(perm, i)
    result += distances[i, temp]
  end #for
  return result
end #manhatanDistance

end #module