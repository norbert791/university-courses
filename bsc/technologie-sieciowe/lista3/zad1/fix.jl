
function derozpychanie(input, output)

    while true

        input = open(input, "r")
        output = open(output, "w")

        counter = 0

        while conter < 6
            temp = read(input, Char)
            if counter == '1'
                counter += 1
            else
                counter = 0
            end
            temp = read(input, Char)
        end
            

            counter = 0
            ramka = ""

            while counter < 6
                temp = read(input, Char)
                ramka *= temp
                if temp == '1'
                    counter += 1
                else
                    counter = 0
                end
                if counter == 5
                    temp = read(input, Char)
                    counter = 0
                end
            end
            temp = temp[1:length(temp) - 6]
            
            write(output, temp)
            if eof(input)
                break
            end
    end
end