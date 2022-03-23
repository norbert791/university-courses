#!/bin/bash

generator=$1
size=$2
flag=$3
repeats=$4

comparisons=0
swaps=0

while [ $repeats -gt 0 ]
do
	temp=$($generator $size | ./experiment.o $flag)
	temp2=$(echo $temp | awk -F' ' '{print $1}')
	comparisons=$(($comparisons + $temp2))
	temp2=$(echo $temp | awk -F' ' '{print $2}')
	swaps=$(($swaps + $temp2))
	((repeats--))
done

comparisons=$(($comparisons / $4))
swaps=$(($swaps / $4))

echo "$comparisons $swaps"

