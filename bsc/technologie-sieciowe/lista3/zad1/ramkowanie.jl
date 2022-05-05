using CRC32c

function rozpychanie(ramka::String)
    result = ""
    counter = 0
    for letter in ramka
        result *= '1'
        if letter == '1'
            counter += 1
        elseif letter == '0'
            counter = 0
        end
        if counter == 5
            counter = 0
            result *= '0'
        end
    end
    result = "01111110" * result * "01111110"
end

function generateFrame(payload::String, srcAdress::String, destAdress::String, EtherType::String)::String
    frame = ""
    preamble = ""
    for i in 1:8
        preamble *= "10101010"
    end
    frame = preamble * destAdress * srcAdress * EtherType * payload

    index = 1
    bytes = ""
    #=
    println(preamble)
    println(srcAdress)
    println(destAdress)
    println(EtherType)
    println(payload) =#
    while index < length(frame)
        temp = SubString(frame, index, index + 7)
        temp = parse(UInt8, temp, base=2)
        temp = Char(temp)
        bytes *= temp
        index += 8
    end
    controllSum = CRC32c.crc32c(bytes)
    controllSum = bitstring(controllSum)
    frame *= controllSum
    return frame
end

function parseStream(input::String, output::String)::Nothing
    src = ""
    dest = ""
    #preamble
    for i in 1:48
        src *= "1"
        dest *= "0"
    end

    #len parameters
    len = 64
    lengthString = string(len, base=2, pad=16)
    
    input = open(input)
    output = open(output, "w")

    #Reading payload
    index = 0
    payload = ""
    while !eof(input)
        c = read(input, Char)
        payload *= c
        index += 1
        if index == len * 8
            index = 0
            temp = generateFrame(payload, src, dest, lengthString)
            write(output, temp)
            payload = ""
        end
    end

    currentLen = string(div(index, 8), base=2, pad=16) 
    #padding last payload
    while index < len * 8
        payload *= "0"
        index += 1
    end
    temp = generateFrame(payload, src, dest, currentLen)
    temp = rozpychanie(temp)
    write(output, temp)
    close(output)
    close(input)
end


if length(ARGS) < 2
    println("Not enought arguments")
    exit(1)
end
input = ARGS[1]
output = ARGS[2]

parseStream(input, output)


