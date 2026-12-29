/* author: Norbert Jaśniewicz */

param vipToStandard;

set cities;

param distances{i in cities, j in cities} default 0;

param numOfStandard{i in cities}, integer, default 0;
param numOfVip{i in cities}, integer, default 0;

var moveStandard{i in cities, j in cities}, integer, >= 0;
var moveVIP{i in cities, j in cities}, integer, >= 0;

minimize obj: sum{i in cities, j in cities} (moveStandard[i, j] + moveVIP[i, j] * vipToStandard) * distances[i, j];

s.t. enoughStandard{i in cities}: sum{j in cities} (moveStandard[j, i] + moveVIP[j, i]) - sum{j in cities} (moveStandard[i, j] + moveVIP[i, j]) + numOfStandard[i] + numOfVip[i] >= 0;
s.t. enoughVIP{i in cities}: (sum{j in cities} moveVIP[j, i]) - (sum{j in cities} moveVIP[i, j]) + numOfVip[i] >= 0;
s.t. moveStandardMax{i in cities}: sum{j in cities} moveStandard[i, j] <= max(0, numOfStandard[i]);
s.t. moveVIPMax{i in cities}: sum{j in cities} moveVIP[i, j] <= max(0, numOfVip[i]);

solve;

display moveStandard;
display moveVIP;
display obj;

for {i in cities, j in cities : moveStandard[i, j] > 0} {
  printf "Move %d standard from %s to %s\n", moveStandard[i, j], i, j;
}

for {i in cities, j in cities : moveVIP[i, j] > 0} {
  printf "Move %d VIP from %s to %s\n", moveVIP[i, j], i, j;
}

data;

param vipToStandard := 1.15;
set cities := Warszawa, Gdansk, Szczecin, Wroclaw, Krakow, Berlin, Rostok,
              Lipsk, Praga, Brno, Bratyslawa, Koszyce, Budapeszt;

param numOfStandard := Warszawa 14, Gdansk -20, Szczecin 12, Wroclaw -8, Krakow 10, Berlin -16, Rostok -2,
                      Lipsk -3, Praga 10, Brno -9, Bratyslawa -4, Koszyce -4, Budapeszt -8;

param numOfVip := Warszawa -4, Gdansk 2, Szczecin 4, Wroclaw 10, Krakow -8, Berlin -4, Rostok 4,
                 Lipsk 10, Praga -4, Brno 2, Bratyslawa 8, Koszyce 4, Budapeszt 4;

/* Source: Google Maps*/

param distances : Warszawa Gdansk Szczecin Wroclaw Krakow Berlin Rostok Lipsk Praga Brno Bratyslawa Koszyce Budapeszt :=
  Warszawa 0 340 567 355 292 574 797 727 688 539 661 528 858
  Gdansk 340 0 469 482 606 511 622 726 745 763 885 852 1082
  Szczecin 567 469 0 395 653 150 262 364 500 613 751 896 1024
  Wroclaw 355 482 395 0 276 346 574 374 336 404 412 519 723
  Krakow 292 606 653 276 0 599 827 626 535 333 455 256 395
  Berlin 574 511 150 346 599 0 233 191 352 556 679 846 876
  Rostok 797 622 262 574 827 233 0 382 580 785 908 1075 1104
  Lipsk 727 726 364 374 626 191 382 0 257 454 577 875 773
  Praga 688 745 500 336 535 352 580 257 0 206 328 659 525
  Brno 539 763 613 404 333 556 785 454 206 0 130 458 326
  Bratyslawa 661 885 751 412 455 679 908 577 328 130 0 405 201
  Koszyce 528 852 896 519 256 846 1075 875 659 458 405 0 262
  Budapeszt 858 1082 1024 723 395 876 1104 773 525 326 201 262 0;

end;
