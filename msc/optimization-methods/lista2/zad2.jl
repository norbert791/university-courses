# author: Norbert Jaśniewicz
using JuMP
using Cbc

function zad2(mem::Matrix{Float64}, time::Matrix{Float64}, funs::Vector{Bool}, maxMem::Float64)
  if size(mem) != size(time) || size(mem, 1) != length(funs)
    throw(ArgumentError("mem and time must have the same size"))
  end #if

  model = Model(Cbc.Optimizer)
  m = size(mem, 1)
  n = size(mem, 2)

  @variable(model, x[1:m, 1:n], Bin)
  # The entire program must not exceed the maximum memory
  @constraint(model, memory_limit, sum(x .* mem) <= maxMem)
  # Each function from the set of functions must be executed at exactly once
  @constraint(model, executed[i=1:m], sum(x[i, j] for j in 1:n) == funs[i])
  # Minimize the total time of the program
  @objective(model, Min, sum(x[i, j] * time[i, j] for i in 1:m, j in 1:n))

  set_silent(model)
  optimize!(model)
  status = termination_status(model)
  if status == MOI.OPTIMAL
    return status, objective_value(model), value.(x), value.(memory_limit)
  else
    return status, nothing, nothing
  end #if
end #zad2

function main()
  mem = [
    1.0 2.0 3.0;
    2.0 3.0 4.0;
    3.0 4.0 5.0;
    4.0 5.0 6.0
  ]

  time = [
    1.0 2.0 3.0;
    2.0 3.0 4.0;
    3.0 4.0 5.0;
    4.0 5.0 6.0
  ]

  funs = [true, true, false, true]
  maxMem = 10.0

  result = zad2(mem, time, funs, maxMem)
  if result[1] == MOI.OPTIMAL
    println("Optimal solution found")
    println("Objective value: ", result[2])
    println("Memory used: ", result[4])
    println("Chosen subprograms: ")
    for i in 1:size(result[3], 1)
      for j in 1:size(result[3], 2)
        if result[3][i, j] == 1
          println("Subprogram ", i, " in function ", j)
        end #if
      end #for
    end #for
  else
    println("No optimal solution found")
    println("Status: ", result[1])
  end

end

main()