# Norbert Jaśniewicz
include("gap.jl")

using .gap

function main()

  exactResultsMax = Dict(
    "c515-1" => 336, "c520-1" => 434, "c525-1" => 580, "c530-1" => 656,
    "c515-2" => 327, "c520-2" => 436, "c525-2" => 564, "c530-2" => 644,
    "c515-3" => 339, "c520-3" => 420, "c525-3" => 573, "c530-3" => 673,
    "c515-4" => 341, "c520-4" => 419, "c525-4" => 570, "c530-4" => 647,
    "c515-5" => 326, "c520-5" => 428, "c525-5" => 564, "c530-5" => 664,
    "c824-1" => 563, "c832-1" => 761, "c840-1" => 942, "c848-1" => 1133,
    "c824-2" => 558, "c832-2" => 759, "c840-2" => 949, "c848-2" => 1134,
    "c824-3" => 564, "c832-3" => 758, "c840-3" => 968, "c848-3" => 1141,
    "c824-4" => 568, "c832-4" => 752, "c840-4" => 945, "c848-4" => 1117,
    "c824-5" => 559, "c832-5" => 747, "c840-5" => 951, "c848-5" => 1127,
    "c1030-1" => 709, "c1040-1" => 958, "c1050-1" => 1139, "c1060-1" => 1451,
    "c1030-2" => 717, "c1040-2" => 963, "c1050-2" => 1178, "c1060-2" => 1449,
    "c1030-3" => 712, "c1040-3" => 960, "c1050-3" => 1195, "c1060-3" => 1433,
    "c1030-4" => 723, "c1040-4" => 947, "c1050-4" => 1171, "c1060-4" => 1447,
    "c1030-5" => 706, "c1040-5" => 947, "c1050-5" => 1171, "c1060-5" => 1446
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

  fileNum = 1:12
  for i in fileNum
    instances::Vector{Instance{Int64}} = loadInstances(Int64, "data/gap$i.txt")
    familyName = ""
    for j in eachindex(instances)
      inst = instances[j]
      numOfMachines = size(inst.c, 1)
      numOfJobs = size(inst.c, 2)
      familyName = "c$numOfMachines$numOfJobs"
      instName = "$familyName-$j"
      println("Processing instance $instName")
      push!(instanceNames, instName)
      alg = algorithmMax(inst.c, inst.p, inst.t)
      @assert !isnothing(alg)
      val = solution_value(inst, alg)
      costs = solution_costs(inst, alg)

      solutionError = abs(val - exactResultsMax[instName]) / exactResultsMax[instName]
      maxCostError = maximum(abs.(costs) ./ inst.t)
      averageCostError = sum(abs.(costs) ./ inst.t) / numOfMachines

      solutionsErrors[instName] = solutionError
      maxCostErrors[instName] = maxCostError
      averageCostErrors[instName] = averageCostError
    end

    open("results/results-$familyName.csv", "w") do f
      write(f, "Instance,Solution Error,Max Cost Error,Average Cost Error\n")
      for i in eachindex(instances)
        instName = "$familyName-$i"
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