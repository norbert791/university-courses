# Norbert Jaśniewicz

include("gap.jl")

using .gap

function main()

  exactResultsMax = Dict(
    "gap0-0" => 336, "gap1-0" => 434, "gap2-0" => 580, "gap3-0" => 656,
    "gap0-1" => 327, "gap1-1" => 436, "gap2-1" => 564, "gap3-1" => 644,
    "gap0-2" => 339, "gap1-2" => 420, "gap2-2" => 573, "gap3-2" => 673,
    "gap0-3" => 341, "gap1-3" => 419, "gap2-3" => 570, "gap3-3" => 647,
    "gap0-4" => 326, "gap1-4" => 428, "gap2-4" => 564, "gap3-4" => 664,
    "gap4-0" => 563, "gap5-0" => 761, "gap6-0" => 942, "gap7-0" => 1133,
    "gap4-1" => 558, "gap5-1" => 759, "gap6-1" => 949, "gap7-1" => 1134,
    "gap4-2" => 564, "gap5-2" => 758, "gap6-2" => 968, "gap7-2" => 1141,
    "gap4-3" => 568, "gap5-3" => 752, "gap6-3" => 945, "gap7-3" => 1117,
    "gap4-4" => 559, "gap5-4" => 747, "gap6-4" => 951, "gap7-4" => 1127,
    "gap8-0" => 709, "gap9-0" => 958, "gap10-0" => 1139, "gap11-0" => 1451,
    "gap8-1" => 717, "gap9-1" => 963, "gap10-1" => 1178, "gap11-1" => 1449,
    "gap8-2" => 712, "gap9-2" => 960, "gap10-2" => 1195, "gap11-2" => 1433,
    "gap8-3" => 723, "gap9-3" => 947, "gap10-3" => 1171, "gap11-3" => 1447,
    "gap8-4" => 706, "gap9-4" => 947, "gap10-4" => 1171, "gap11-4" => 1446
  )

  exactResultsMin = Dict(
    "gapa-0" => 1698, "gapa-1" => 3235, "gapa-2" => 1360, "gapa-3" => 2623,
    "gapa-4" => 1158, "gapa-5" => 2339,
    "gapb-0" => 1843, "gapb-1" => 3552, "gapb-2" => 1407, "gapb-3" => 2827,
    "gapb-4" => 1166, "gapb-5" => 2339,
    "gapc-0" => 1931, "gapc-1" => 3456, "gapc-2" => 1402, "gapc-3" => 2806,
    "gapc-4" => 1243, "gapc-5" => 2391,
    "gapd-0" => 6353, "gapd-1" => 12742, "gapd-2" => 6347, "gapd-3" => 12430,
    "gapd-4" => 6185, "gapd-5" => NaN,
  )

  solutionsErrors = Dict{String,Float64}()
  maxCostErrors = Dict{String,Float64}()
  averageCostErrors = Dict{String,Float64}()
  instanceNames = []

  fileNum::Vector{Any} = [i for i in 1:12]
  push!(fileNum, "a", "b", "c", "d")
  for i in fileNum
    instances::Vector{Instance{Int64}} = loadInstances(Int64, "data/gap$i.txt")
    familyName = i in ["a", "b", "c", "d"] ? "gap$i" : "gap$(i-1)"
    for j in eachindex(instances)
      inst = instances[j]
      numOfMachines = size(inst.c, 1)
      instName = "$familyName-$(j-1)"
      println("Processing instance $instName")
      push!(instanceNames, instName)
      alg = i in ["a", "b", "c", "d"] ? algorithmMin(inst.c, inst.p, inst.t) : algorithmMax(inst.c, inst.p, inst.t)
      exactResSet = i in ["a", "b", "c", "d"] ? exactResultsMin : exactResultsMax
      @assert !isnothing(alg)
      val = solution_value(inst, alg)
      costs = solution_costs(inst, alg)

      solutionError = abs(val - exactResSet[instName]) / exactResSet[instName]
      maxCostError = maximum(abs.(costs) ./ inst.t)
      averageCostError = sum(abs.(costs) ./ inst.t) / numOfMachines

      solutionError = round(solutionError, digits=4)
      maxCostError = round(maxCostError, digits=4)
      averageCostError = round(averageCostError, digits=4)

      solutionsErrors[instName] = solutionError
      maxCostErrors[instName] = maxCostError
      averageCostErrors[instName] = averageCostError
    end

    open("results/results-$familyName.csv", "w") do f
      write(f, "Instance,Solution Error,Max Cost Error,Average Cost Error\n")
      for i in eachindex(instances)
        instName = "$familyName-$(i-1)"
        write(f, "$instName,$(solutionsErrors[instName]),$(maxCostErrors[instName]),$(averageCostErrors[instName])\n")
      end
    end
  end

  # Write results to file in csv format
  open("results/results.csv", "w") do f
    write(f, "Instance,Solution Error,Max Cost Error,Average Cost Error\n")
    for instName in instanceNames
      write(f, "$instName,$(solutionsErrors[instName]),$(maxCostErrors[instName]),$(averageCostErrors[instName])\n")
    end
  end

end

main()