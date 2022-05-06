import CRC32c

function upchaj(ramka::String)
    
    result = ""

    ramka = ramka[9:length(ramka)]

    ramka = ramka[1:(length(ramka)) - 8]

    counter = 0

    for letter in ramka
        if counter == 5
            counter = 0
            continue
        end

        result *= letter
        
        if letter == '1'
            counter += 1
        else
            counter = 0
        end
    end
    return result
end

function deramka(ramka::String)

    index = 1
    bytes = ""

    while index < length(ramka) - 31
        temp = SubString(ramka, index, index + 7)
        temp = parse(UInt8, temp, base=2)
        temp = Char(temp)
        bytes *= temp
        index += 8
    end

    controllSum = CRC32c.crc32c(bytes)
    controllSum = bitstring(controllSum)

    if controllSum != ramka[length(ramka) - 31 : length(ramka)]
        return ""
        println("CRC fail")
    end

    ramka = ramka[(8*8 + 1):length(ramka)]
    
    ramka = ramka[97:length(ramka)]

    frameLength = ramka[1:16]

    ramka = ramka[17:length(ramka)]

    frameLength = parse(UInt, frameLength, base=2)

    payload = ramka[1:frameLength * 8]

    return payload
    
end

function dekoduj(input::String, output::String)

    input = open(input)
    output = open(output, "w")

    while !eof(input)
        frame = ""
        counter = 0

        while counter < 6 && !eof(input)
            temp = read(input, Char)
            frame *= temp
            if temp == '1'
                counter += 1
            else 
                counter = 0
            end
        end

        if eof(input)
            return -1
        end

        if length(frame) > 8
            frame = frame[(length(frame) - 7):length(frame)]
        end

        counter = 0
        
        while counter < 6 && !eof(input)
            temp = read(input, Char)
            frame *= temp
            if temp == '1'
                counter += 1
            else
                counter = 0
            end
        end

        frame *= read(input, Char)
        frame = upchaj(frame)
        frame = deramka(frame)
        if frame == ""
            continue
        end
        write(output, frame)
    end 
    return 0
end

input = ARGS[1]
output = ARGS[2]

println(dekoduj(input, output))