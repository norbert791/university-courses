# Norbert Jaśniewicz

"""
Implementation of Iterative Generalized Assignment Algorithm 
"""
module gap
using JuMP
using GLPK

export Instance, loadInstances, algorithmMin, algorithmMax, solution_value, solution_costs

"""
Solve Linear programming model
"""
function solve_model(problemType::Symbol, c::Matrix{T}, p::Matrix{T}, t::Vector{T}, jobsLeft::Set{Int}, restrictedMachines::Set{Int}, removedEdges::Matrix{Bool}) where {T<:Number}
  m = size(c, 1)
  model = Model(optimizer_with_attributes(GLPK.Optimizer, MOI.Silent() => true))
  @variable(model, x[1:m, jobsLeft] >= 0)
  @constraint(model, c1[j in jobsLeft], sum(x[i, j] for i in 1:m) == 1)
  @constraint(model, c2[i in restrictedMachines], sum(x[i, j] * p[i, j] for j in jobsLeft) <= t[i])
  if problemType == :min
    @objective(model, Min, sum(x[i, j] * c[i, j] for i in 1:m, j in jobsLeft))
  else
    @objective(model, Max, sum(x[i, j] * c[i, j] for i in 1:m, j in jobsLeft))
  end #if

  for i in 1:m, j in 1:size(c, 2)
    if removedEdges[i, j] && j in jobsLeft
      fix(x[i, j], 0.0; force=true)
    end #if
  end #for

  set_silent(model)
  optimize!(model)
  status = termination_status(model)
  if status == MOI.OPTIMAL
    return value.(x)
  else
    return nothing
  end #if
end # SolveModel

function algorithm(problemType::Symbol, c::Matrix{T}, p::Matrix{T}, t::Vector{T}) where {T<:Number}
  # Avoid modifying the input
  t = copy(t)
  delta = 1e-9
  m = size(c, 1)
  n = size(c, 2)
  restrictedMachines = Set(1:m)
  jobsLeft = Set(1:n)
  removedEdges = zeros(Bool, m, n)
  result = zeros(T, n)
  # bound checks
  @boundscheck if size(p) != (m, n) || length(t) != m
    throw(ArgumentError("p must have size (m, n) and t must have length n"))
  end #if
  @boundscheck if any(p .<= 0)
    throw(ArgumentError("p must be positive"))
  end #if
  @boundscheck if any(t .<= 0)
    throw(ArgumentError("t must be positive"))
  end #if
  @boundscheck if any(c .<= 0)
    throw(ArgumentError("c must be positive"))
  end #if

  while length(jobsLeft) > 0
    sol = solve_model(problemType, c, p, t, jobsLeft, restrictedMachines, removedEdges)
    if isnothing(sol)
      return nothing
    end #if
    for i in 1:m
      degree = 0
      jobSum = 0
      for j in 1:n
        if !(j in jobsLeft)
          continue
        end #if
        if isapprox(sol[i, j], 0.0, atol=delta)
          removedEdges[i, j] = true
          continue
        end #if
        if isapprox(sol[i, j], 1.0, atol=delta)
          result[j] = i
          delete!(jobsLeft, j)
          t[i] -= p[i, j]
        else
          degree += 1
          jobSum += sol[i, j]
        end #if
      end #for
      if degree == 1 || (degree == 2 && jobSum >= 1)
        delete!(restrictedMachines, i)
      end #if
    end #for
  end #while

  return result
end #algorithm

function algorithmMin(c::Matrix{T}, p::Matrix{T}, t::Vector{T}) where {T<:Number}
  return algorithm(:min, c, p, t)
end

function algorithmMax(c::Matrix{T}, p::Matrix{T}, t::Vector{T}) where {T<:Number}
  return algorithm(:max, c, p, t)
end

struct Instance{T<:Number}
  "c[i, j] is the cost of assigning job j to machine i"
  c::Matrix{T}
  "p[i, j] is the processing time of job j on machine i"
  p::Matrix{T}
  "t[i] is the time limit for machine i"
  t::Vector{T}
end #struct

function solution_value(s::Instance{T}, solution::Vector{T}) where {T<:Number}
  m = size(s.c, 1)
  n = size(s.c, 2)
  @boundscheck if length(solution) != n
    throw(ArgumentError("Solution must have length n"))
  end #if
  @boundscheck if any(solution .< 1) || any(solution .> m)
    throw(ArgumentError("Solution must be in range [1, m]"))
  end #if
  @boundscheck if any(solution .!= round.(Int, solution))
    throw(ArgumentError("Solution must be integer"))
  end #if
  @boundscheck if any(solution .== 0)
    throw(ArgumentError("Solution must be non-zero"))
  end #if

  totalValue = 0
  for j in 1:n
    totalValue += s.c[convert(Int64, solution[j]), j]
  end #for
  return totalValue
end #value

function solution_costs(s::Instance{T}, solution::Vector{T}) where {T<:Number}
  m = size(s.c, 1)
  n = size(s.c, 2)
  @boundscheck if length(solution) != n
    throw(ArgumentError("Solution must have length n"))
  end #if
  @boundscheck if any(solution .< 1) || any(solution .> m)
    throw(ArgumentError("Solution must be in range [1, m]"))
  end #if
  @boundscheck if any(solution .!= round.(Int, solution))
    throw(ArgumentError("Solution must be integer"))
  end #if
  @boundscheck if any(solution .== 0)
    throw(ArgumentError("Solution must be non-zero"))
  end #if

  costs = zeros(T, m)
  for j in 1:n
    costs[convert(Int64, solution[j])] += s.p[convert(Int64, solution[j]), j]
  end #for
  return costs
end #solution_costs

function loadInstances(type, filename::String)::Vector{Instance{type}}
  result = Vector{Instance{type}}()
  open(filename) do file
    numInstances = parse(Int, readline(file))
    for _ in 1:numInstances
      m, n = parse.(Int, split(readline(file)))
      c = zeros(type, m, n)
      p = zeros(type, m, n)
      t = zeros(type, m)
      for j in 1:m
        l = split(readline(file))
        while length(l) < n
          l = push!(l, split(readline(file))...)
        end #while
        c[j, :] = parse.(type, l)
      end #for
      for j in 1:m
        l = split(readline(file))
        while length(l) < n
          l = push!(l, split(readline(file))...)
        end #while
        p[j, :] = parse.(type, l)
      end #for
      l = split(readline(file))
      while length(l) < m
        l = push!(l, split(readline(file))...)
      end #while
      t = parse.(type, l)
      push!(result, Instance{type}(c, p, t))
    end #for
  end #open

  return result
end #loadInstances

end # module
