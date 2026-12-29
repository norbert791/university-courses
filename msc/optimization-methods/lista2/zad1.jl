# author: Norbert Jaśniewicz
using JuMP
using Cbc

function zad1(attributes::Matrix{Bool}, times::Vector{Float64})
  if size(attributes, 2) != size(times, 1)
    throw(ArgumentError("Attributes's columns count must be equal to times length"))
  end #if
  m = size(attributes, 1)
  n = size(attributes, 2)
  model = Model(Cbc.Optimizer)
  @variable(model, x[1:n], Bin)
  # Each attribute must be covered by at least one server
  @constraint(model, c[i=1:m], sum(attributes[i, j] * x[j] for j in 1:n) >= 1)
  @objective(model, Min, sum(x[j] * times[j] for j in 1:n))

  set_silent(model)
  optimize!(model)
  status = termination_status(model)
  if status == MOI.OPTIMAL
    return status, objective_value(model), value.(x)
  else
    return status, nothing, nothing
  end #if
end #zad1

function main()
  attributes = [
    1 0 1 0 1;
    0 1 0 1 0;
    1 0 1 0 1;
    0 1 0 1 0;
    1 0 1 0 1;
    0 1 0 1 0;
    1 0 1 0 1;
    0 1 0 1 0;
    1 0 1 0 1;
    0 1 0 1 0
  ]
  times = [1.0, 2.0, 3.0, 4.0, 5.0]

  attributes = convert(Matrix{Bool}, attributes)

  result = zad1(attributes, times)
  if result[1] == MOI.OPTIMAL
    println("Optimal solution found")
    println("Objective value: ", result[2])
    println("x: ", result[3])
  else
    println("No optimal solution found")
    println("Status: ", result[1])
  end
end

main()

# Model