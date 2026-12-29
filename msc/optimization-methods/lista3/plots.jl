# Norbert Jaśniewicz

using Plots
using DataFrames
using CSV

function main()
  # Import data from results.csv
  for (root, _, files) = walkdir("./results")
    for file in files
      if file == "results.csv"
        continue
      end #if
      data = CSV.read(joinpath(root, file), DataFrame)
      instFamily = split(file, "-")[2]
      instFamily = split(instFamily, ".")[1]
      # Create a scatter plot for each column
      for col in names(data)
        if col != "Instance"
          p = bar(data[!, :Instance], data[!, col], label=col, xlabel="Instance", title=col, size=(800, 400))
          # save plot
          savefig(p, string("plots/$(instFamily)-$(replace(col, " " => "-"))", ".png"))
        end
      end
    end #for
  end #for
end #main

main()