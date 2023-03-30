module Puzzle

export Permutation, setIndex, getIndex
import  DataStructures


const Permutation = UInt64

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

    if i + 4 <= 16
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
neighbourArray  :: Vector{Vector{UInt8}}= generateNeighbourArray()
println(neighbourArray)

function setIndex(perm :: Permutation, index :: UInt8, value :: UInt64) :: Permutation
  value <<= (index - 1) * 4
  perm &= setterMaskArray[index]
  perm |= value
  return perm
end #end setIndex

function getIndex(perm :: Permutation, index :: UInt8) :: UInt64
  value :: UInt64 = perm & getterMaskArray[index]
  value >>= (index - 1) * 4
  return UInt8(value)
end

function getNeighbours(perm :: Permutation) :: Vector{Permutation}
  #get Neighbouring fields of the empty one.
  neighbours = neighbourArray[perm[16]]
  result :: Vector{Permutation} = []
  #Current position of empty field
  currentEmpty = getIndex(perm, 16)

  for index in neighbours
    #WARNING: We are utilizing the fact that Permutation is UInt64
    permCopy = Permutation
    #Swap values in array
    temp = getIndex(permCopy, index)
    permCopy = setIndex(permCopy, index, currentEmpty)
    permCopy = setIndex(permCopy, 16, temp)
    push!(result, permCopy)
  end #for    

  return result
end

function AStartAlgorithm(perm :: Permutation, heuristic :: Function) :: Vector{UInt8}
  queue :: DataStructures.PriorityQueue{Permutation, UInt16} =
           DataStructures.PriorityQueue{Permutation, UInt16}()
  push!(queue, perm, )
end

end #module Puzzle