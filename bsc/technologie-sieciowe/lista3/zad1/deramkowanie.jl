using CRC32c

function parseStream(input::String, output::String)
    input = open(input)
    output = open(output, "w")

    frame = ""
    while !eof(input)
        frame = ""
        #reading preamble
        for i in 1:(8*8)
            temp = read(input, Char)
            frame *= temp
        end
        
       # println(frame)

        #reading mac adresses
        for i in 1:(48 + 48)
            temp = read(input, Char)
            frame *= temp
        end

        #println(frame)

        #reading length
        len = ""
        for i in 1:(2 * 8)
            temp = read(input, Char)
            len *= temp
        end
        frame *= len
        
        len = parse(UInt16, len, base=2)

        #println(len)

        #reading payload
        payload = ""

        padded = 8 * (64-len)

        len *= 8

        while len > 0
            temp = read(input, Char)
            payload *= temp
            len -= 1
        end

       # println(payload)
        frame *= payload

        padload = ""

        while padded > 0
            temp = read(input, Char)
            padload *= temp
            padded -= 1
        end

        frame *= padload

        index = 1
        bytes = ""
              
        #Computing controll sum for recieved frame
        while index < length(frame)
            temp = SubString(frame, index, index + 7)
            temp = parse(UInt8, temp, base=2)
            temp = Char(temp)
            bytes *= temp
            index += 8
        end
        controllSum = CRC32c.crc32c(bytes)
        controllSum = bitstring(controllSum)

        #Reading recieved sum
        recievedSum = ""

        for i in 1:32
            temp = read(input, Char)
            recievedSum *= temp
        end

        if controllSum == recievedSum
            write(output, payload)
        end
    end

    close(input)
    close(output)
end

if length(ARGS) < 2
    println("Not enought arguments")
    exit(1)
end
input = ARGS[1]
output = ARGS[2]

parseStream(input, output)