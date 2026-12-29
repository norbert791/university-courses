#!/bin/bash
n=100
k=1

array=(h i m q d)
for temp in ${array[@]}
do
	k=1
	while [ $k -le 100 ]
	do
		n=100
		while [ $n -le 1000 ]
		do
		filename=""
		filename+=$temp
		filename+=File
		filename+=K
		filename+=$k
		filename+=N
		filename+=$n
		filename+=".txt"
		./experiments.sh ./randomStream $n -$temp $k > ./plotDump/$filename
		((n+=100))
		done
		((k*=10))
	done
done
