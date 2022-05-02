using Random

mutable struct device
    sendProb::Float
    socket::Int
    sending::Int
    id::Uint
    port::Uint
    signalLen::Uint
end

mutable struct bus
    devices::Vector{device}
    signalArray::Vector{Int}
    busLength::UInt
    timeUnit::Uint
end

function propagate(platfrom::bus, dev::device, point::UInt, directionRight::Bool)
    if point > size(platfrom.signalArray)[1] || point < size(platfrom.signalArray)[1]
        return false
    if directionRight:
        if platfrom.signalArray[point]
end

function propagate(platform::bus, dev::device)::Bool
    
    result = false

    if platform[dev.port] > 0 && platform[dev.port] != dev.id
        return true
    elseif platform[dev.port]
end

function update(platform::bus)

    for dev in platform.devices
        if platform.signalArray[dev.port] == 0 && Random.rand() <= sendProb
            dev.sending = dev.signalLen
        end
    propagate(platform)
end