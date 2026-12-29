function main()
  @time v::Vector{UInt8} = [0x41, 0x42, 0x42, 0x41]
  s = String(v)
  @show s
end

main()