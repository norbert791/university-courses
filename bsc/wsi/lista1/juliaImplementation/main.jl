include("puzzle.jl")

using .Puzzle

function main()
  temp = UInt64(0xffff)
  temp = setIndex(temp, UInt8(16), UInt64(15))
  println(temp)
  println(getIndex(temp, UInt8(16)))
  temp = setIndex(temp, UInt8(16), UInt64(0))
  println(getIndex(temp, UInt8(16)))
  println(temp)
end

main()