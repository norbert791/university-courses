using DataFrames
using Statistics
import Plots
import CSV

function main()
  experimentFiles = ["expRes25.csv", "expRes50.csv", "expRes.csv", "expRes copy.csv"]
  
  frames = map(x -> CSV.read(x, DataFrame), experimentFiles)
  counter = 0
  
  for df in frames
    df.id = (counter + 1):(size(df, 1) + counter)
    counter += size(df, 1)
  end #for
  
  mergedFrames = reduce((x,y) -> vcat(x, y, cols=:union), frames)

  println(count((row) -> row[:manhatanDistance] > row[:inversionDistance], eachrow(mergedFrames)))

  aggregated = combine(groupby(mergedFrames, :instanceSize)) do df
    (manhatan = mean(df.manhatanDistance), inversion = mean(df.inversionDistance))
  end
  # @show aggegated

  # @show mergedFrames

  t = Plots.scatter(aggregated.instanceSize, aggregated.manhatan, xlabel="Path length", ylabel="Visited states", label="Manhatan", yscale=:log10, legend=:topleft)
  Plots.scatter!(t, aggregated.instanceSize, aggregated.inversion, label="Inversions", yscale=:log10)
  Plots.savefig(t, "plot.png")
end #main

main()