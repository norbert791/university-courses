# author: Norbert Jaśniewicz
using JuMP
using Cbc

function zad3(execTimes::Matrix{UInt64})
  for i in 1:size(execTimes, 1)
    for j in 1:size(execTimes, 2)
      if execTimes[i, j] == 0
        throw(ArgumentError("execTimes must be a matrix of positive integers"))
      end #if
    end #for
  end #for

  model = Model(Cbc.Optimizer)
  m = size(execTimes, 1)
  n = size(execTimes, 2)

  @variable(model, b[1:m, 1:n], Bin)
  @variable(model, 1 <= p[1:m] <= m, Int)
  @variable(model, s[1:m, 1:n] >= 0, Int)
  @constraint(model, c3[i=1:m], sum(b[i, j] for j in 1:n) == p[i])
  @constraint(model, c0[i=1:m, j=i:m], p[i] - p[j] != 0)
  @constraint(model, c1[i=1:m, j=1:(n-1)], s[i, j] + execTimes[i, j] <= s[i, j+1])
  @constraint(model, c2[i=1:m, j=1:(n-1)], e[i, j] = s[i, j+1])
  @constraint(model, c4[j=1:n, i=1:m], sum(s[i, j] for i in 1:m) <= 1)

  @objective(model, Min, sum(execTimes[i, x[i]] for i in 1:m))

  set_silent(model)
  optimize!(model)
  status = termination_status(model)
  if status == MOI.OPTIMAL
    return status, objective_value(model), value.(x)
  else
    return status, nothing, nothing
  end #if
end #zad3