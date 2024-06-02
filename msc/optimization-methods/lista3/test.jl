# Norbert Jaśniewicz

include("gap.jl")
using Test
using .gap

@testset "Loading" begin
  # Note: This test is coupled with the data in data/loadTest.txt
  instances::Vector{Instance{Int64}} = loadInstances(Int64, "loadTest.txt")
  @test length(instances) == 1
  inst = instances[1]
  @test inst.c == [17 21 22; 23 16 21; 16 20 16]
  @test inst.p == [8 15 14; 15 7 23; 21 20 6]
  @test inst.t == [36, 34, 38]
end

@testset "Test" begin
  # Note this test is coupled with the data in data/gapa.txt
  instances::Vector{Instance{Int64}} = loadInstances(Int64, "data/gapa.txt")
  inst = instances[1]
  alg = algorithmMin(inst.c, inst.p, inst.t)
  @assert !isnothing(alg)
  @test length(alg) == 100
  val = solution_value(inst, alg)
  @test val <= 1698
  @test val >= 0
  costs = solution_costs(inst, alg)
  @test all(costs .<= 2 * inst.t)
  @test all(costs .>= 0)
  @test all(alg .>= 1)
  @test all(alg .<= 5)
end