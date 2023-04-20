module Puzzle

export permutationString, randomSolvablePuzzle, randomPuzzle, manhatanDistance, inversionDistance,
       AStarAlgorithm, Permutation, showPermutation, checkIfSolvable, Observability, inversionCount, mapToHorizontal
import  DataStructures, Random


# const UInt64 = UInt64

#=
new Representation:
  map positions in grid to blocks
=#
struct Permutation 
  value :: UInt64
end #Permutation

mutable struct Observability
  visitedNodes :: UInt64
  pathLength :: UInt64
end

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

function AStarAlgorithm(perm :: Permutation, heuristic :: Function) :: Tuple{Union{Vector{UInt8}, Nothing}, Observability}
  observability = Observability(0, 0)
  if !checkIfSolvable(perm)
    return nothing, observability
  end #if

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
    result :: Vector{Permutation} = []
    while !isnothing(perm)
      push!(result, perm)
      perm = data[perm].predecessor
    end #while

    observability.pathLength = length(result) - 1

    return parseResult(result)
  end #generateResult

  while !isempty(queue)
    currentNode = DataStructures.dequeue!(queue)
    observability.visitedNodes += 1
    neighbours = getNeighbours(currentNode)
    if currentNode == goal
      return generateResult(), observability
    end #if
    gCost = data[currentNode].gCost + 1
    
    for node in neighbours
      if !haskey(data, node)
        data[node] = PermutationData(gCost, heuristic(node), currentNode)
        if !haskey(queue, node)
          DataStructures.enqueue!(queue, node, fCost(data[node]))
        end #if
      elseif gCost < data[node].gCost
        data[node].predecessor = currentNode
        data[node].gCost = gCost
        if !haskey(queue, node)
          DataStructures.enqueue!(queue, node, fCost(data[node]))
        end #if
      end #if
    end #for
  end #while

  return [], observability
end

function randomSolvablePuzzle(maxMoves :: UInt16) :: Permutation
  goal :: Permutation = Permutation(0x0)
  visited :: Set{Permutation} = Set{Permutation}()
  push!(visited, goal)

  for i::UInt8 in 1:16
    goal = setPermAt(goal, i, UInt64(i))
  end #for

  for _ in 1:maxMoves
    moves = getNeighbours(goal)
    newMoves = filter(x -> !(x in visited), moves)
    if length(newMoves) > 0
      goal = rand(newMoves)
    else
      goal = rand(moves)
    end #if
  end #for

  return goal
end #randomPuzzle

function randomSolvablePuzzle() :: Permutation
  result = randomPuzzle()
  while (!checkIfSolvable(result))
    result = randomPuzzle()
  end #while

  return result
end #randomSolvablePuzzle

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
    s1 = max(x1, x2) - min(x1, x2)
    s2 = max(y1, y2) - min(y1, y2)
    return s1 + s2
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
    if temp != 16
      result += distances[i, temp]
    end #if
  end #for
  return result
end #manhatanDistance

function inversionCount(perm :: Permutation) :: UInt16
  result :: UInt16 = 0
  for i::UInt8 in 1:16
    for j::UInt8 in (i + 1):16
      left = getPermAt(perm, i)
      right = getPermAt(perm, j)
      if left == 16 || right == 16
        continue
      end #if
      result += left > right
    end #for
  end #for

  return result
end #inversionCount

horizontalMap::Vector{UInt64} = [1, 5, 9, 13, 2, 6, 10, 14, 3, 7, 11, 15, 4, 8, 12, 16] 

function mapToHorizontal(perm :: Permutation) :: Permutation
  result::Permutation = Permutation(UInt64(0))
  for i::UInt8 in 1:16
    x,y = mapCoordinates(i)
    x,y = y,x
    newInd = (x - 1) * 4 + y
    temp = getPermAt(perm, i)
    result = setPermAt(result, UInt8(newInd), horizontalMap[temp])
  end #for

  return result
end

function inversionDistance(perm :: Permutation) :: UInt16
  vertical :: UInt16 = inversionCount(perm)
  vertical = div(vertical, 3) + vertical % 3
  horizontal :: UInt16 = inversionCount(mapToHorizontal(perm))
  horizontal = div(horizontal, 3) + horizontal % 3
  
  return vertical + horizontal
end #inversionDistance

function checkIfSolvable(perm :: Permutation) :: Bool
  index::UInt8 = 1
  
  while getPermAt(perm, index) != 16
    index += 1
  end #while

  if (index in 13:16 || index in 4:8) && inversionCount(perm) % 2 == 0
    return true
  end #if
  if (index in 9:12 || index in 1:4) && inversionCount(perm) % 2 == 1
    return true
  end #if

  return false
end #inversionDistance

function randomPuzzle() :: Permutation
  temp = Random.randperm(15)
  result :: Permutation = Permutation(0)

  for i::UInt8 in 1:15
    result = setPermAt(result, i, UInt64(temp[i]))
  end #for

  result = setPermAt(result, UInt8(16), UInt64(16))

  return result
end #gerRandomPuzzle

function parseResult(res :: Vector{Permutation}) :: Vector{UInt8}
 
  result::Vector{UInt8} = []

  for index in (length(res)):-1:2
    prev = res[index]
    current = res[index - 1]
    for i::UInt8 in 1:16
      prevEl = getPermAt(prev, i)
      currEl = getPermAt(current, i)
      if prevEl == 16
        push!(result, currEl)
        break
      end #if
      if currEl == 16
        push!(result, prevEl)
        break
      end #if
    end #for
  end #while

  return result
end

end #module