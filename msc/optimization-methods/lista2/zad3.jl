# author: Norbert Jaśniewicz
using JuMP
using Cbc
using DataFrames
using VegaLite

function zad3(execTimes::Matrix{Int64})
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

  @variable(model, s[1:m, 1:n] >= 0, Int)
  @variable(model, p[1:m, 1:m], Bin)
  @constraint(model, c1[i=1:m], sum(p[i, j] for j in 1:m) == 1)
  @constraint(model, c2[i=1:m], sum(p[j, i] for j in 1:m) == 1)
  @constraint(model, c3[i=1:(m-1), j=1:n], s[i, j] + sum(execTimes[k, j] * p[i, k] for k in 1:m) <= s[i+1, j])
  @constraint(model, c4[i=1:m, j=1:(n-1)], s[i, j] + sum(execTimes[k, j] * p[i, k] for k in 1:m) <= s[i, j+1])

  @objective(model, Min, s[m, n] + sum(execTimes[k, n] * p[m, k] for k in 1:m))

  set_silent(model)
  optimize!(model)
  status = termination_status(model)
  if status != MOI.OPTIMAL
    return status, nothing, nothing
  end #if

  perm = value.(p)
  sTimes = value.(s)

  resultStart = []
  resultEnd = []
  taskId = []
  processor = []

  println("perm", perm)
  println("sTimes", sTimes)

  for j in 1:n
    for i in 1:m
      push!(processor, j)
      for k in 1:m
        if Int64(round(perm[i, k])) == 1
          push!(taskId, k)
          push!(resultStart, round(sTimes[i, j]))
          push!(resultEnd, round(sTimes[i, j] + execTimes[k, j]))
          break
        end #if
      end #for
    end #for
  end #for

  return status, taskId, processor, resultStart, resultEnd
end #zad3

function main()
  t = [12 45 36; 11 21 15; 47 15 59; 45 46 36; 15 59 14]
  result = zad3(t)

  if result[1] != MOI.OPTIMAL
    println("No optimal solution found")
    println("Status: ", result[1])
  end #if

  println("Optimal solution found")

  (taskId, processor, start, finish) = (result[2], result[3], result[4], result[5])
  df = DataFrame(TaskID=taskId, Processor=processor, Start=start, Finish=finish)
  p = df |> @vlplot(
        :bar,
        y = "Processor:n",
        x = :Start,
        x2 = :Finish,
        color = {:TaskID, scale = {range = ["#EA98D2", "#659CCA", "#000000", "#230FAC", "#A7A7A7"]}}
      ) |> save("result.png")

end #main

main()