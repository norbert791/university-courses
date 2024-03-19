// author: Norbert Jaśniewicz
param vipToStandard

set cities

param distances{i in cities, j in cities}

param numOfStandard{i in cities}, integer, default value 0
param numOfVip{i in cities}, integer, default value 0

var moveStandard{i in cities, j in cities}, integer, >= 0;
var moveVIP{i in cities, j in cities}, integer, >= 0;

minimize obj: sum{i in cities, j in cities} (moveStandard[i, j] + moveVIP[i, j] * vipToStandard) * distances[i, j];

s.t. enoughStandard{i in cities}: (sum{j in cities} moveStandard[j, i] + moveVIP[j, i]) - (sum{j in cities} moveStandard[i, j] + moveVIP[i, j]) + numOfStandard[i] + numOfVip[i] >= 0;
s.t. enoughVIP{i in cities}: (sum{j in cities} moveVIP[j, i]) - (sum{j in cities} moveVIP[i, j]) + numOfVip[i] >= 0;

solve;

display moveStandard;
display moveVIP;

data;

param vipToStandard := 0.15;
set cities := Warszawa, Gdanks, Szczecin, Wroclaw, Krakow, Berlin, Rosto,
              Lipsk, Praga, Brno, Bratyslawa, Koszyce, Budapeszt;



end;