using Plots
using DataFrames
using CSV

function main()
  # Import data from results.csv

  familyNames = Dict("c515" => "gap1", "c520" => "gap2", "c525" => "gap3", "c530" => "gap4",
    "c824" => "gap5", "c832" => "gap6", "c840" => "gap7", "c848" => "gap8",
    "c1030" => "gap9", "c1040" => "gap10", "c1050" => "gap11", "c1060" => "gap12")

  for (root, _, files) = walkdir("./results")
    for file in files
      if file == "results.csv"
        continue
      end #if
      data = CSV.read(joinpath(root, file), DataFrame)
      instFamily = data[!, :Instance][1]
      instFamily = split(instFamily, "-")[1]
      # Create a scatter plot for each column
      for col in names(data)
        if col != "Instance"
          p = bar(data[!, :Instance], data[!, col], label=col, xlabel="Instance", title=col, size=(800, 400))
          # save plot
          savefig(p, string("plots/$instFamily-$(replace(col, " " => "-"))", ".png"))
        end
      end
    end #for
  end #for
end #main

main()