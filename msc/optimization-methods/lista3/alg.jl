# Norbert Jaśniewicz
"""
Implementation of Iterative Generalized Assignment Algorithm 
"""
module gap
using JuMP
using Cbc

"""
Solve Linear programming model
"""
function solveModel(c::Matrix{T}, p::Matrix{T}, t::Vector{T}, bannedJobs::Vector{Bool}, bannedMachines::Vector{Bool}, bannedAssignments::Matrix{Bool}) where {T<:Number}
  m = size(c, 1)
  n = size(c, 2)
  model = Model(Cbc.Optimizer)
  @variable(model, x[1:m, 1:n] >= 0)
  @constraint(model, c1[j=1:n], sum(x[i, j] for i in 1:m) == 1 - bannedJobs[j])
  @constraint(model, c2[i=1:m], sum(x[i, j] * p[i, j] for j in 1:n) <= t[i] * (1 - bannedMachines[i]))
  @constraint(model, c3[i=1:m, j=1:n], x[i, j] <= 1 - bannedAssignments[i, j])

  set_silent(model)
  optimize!(model)
  status = termination_status(model)
  if status == MOI.OPTIMAL
    return value.(x)
  else
    return nothing
  end #if
end # SolveModel

function algorithm(c::Matrix{T}, p::Matrix{T}, t::Vector{T}) where {T<:Number}
  m = size(c, 1)
  n = size(c, 2)
  bannedMachines = zeros(Bool, m)
  bannedJobs = zeros(Bool, n)
  bannedAssignments = zeros(Bool, m, n)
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

  jobsLeft = m

  while jobsLeft > 0
    sol = solveModel(c, p, t, bannedJobs, bannedMachines, bannedAssignments)
    if isnothing(sol)
      return nothing
    end #if
    for i in 1:m
      if bannedMachines[i]
        continue
      degree = 0
      weigthSum = 0
      for j in 1:n
        if bannedJobs[j]
          continue
        else 
          degree += 1
        end #if
        if iszero(sol[i, j])
          bannedAssignments[i, j] = true
        elseif isone(sol[i, j])
          result[j] = i
          bannedJobs[j] = true
          jobsLeft -= 1
          t[i] -= p[i, j]
        end #if
        weigthSum += sol[i, j] * p[i, j]
      end #for
      if degree == 1 || (degree == 2 && weigthSum >= 1)
        bannedMachines[i] = true
      end #if
    end #for
  end #while

  return result
end #algorithm



end # module

