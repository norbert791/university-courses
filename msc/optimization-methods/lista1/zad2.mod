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

solve;

display moveStandard;
display moveVIP;

data;

param vipToStandard := 0.15;
set cities := Warszawa, Gdansk, Szczecin, Wroclaw, Krakow, Berlin, Rostok,
              Lipsk, Praga, Brno, Bratyslawa, Koszyce, Budapeszt;

param numOfStandard := Warszawa 14, Gdansk -20, Szczecin 12, Wroclaw -8, Krakow 10, Berlin -16, Rostok -2,
                      Lipsk -3, Praga 10, Brno -9, Bratyslawa -4, Koszyce -4, Budapeszt -8;

param numOfVip := Warszawa -4, Gdansk 2, Szczecin 4, Wroclaw 10, Krakow -8, Berlin -4, Rostok 4,
                 Lipsk 10, Praga -4, Brno 2, Bratyslawa 8, Koszyce 4, Budapeszt 4;

/* Generated with Chat GPT 3.5 */

param distances : Warszawa Gdansk Szczecin Wroclaw Krakow Berlin Rostok Lipsk Praga Brno Bratyslawa Koszyce Budapeszt := 
Warszawa 0 349 497 341 296 574 668 595 516 513 566 607 548
Gdansk 349 0 356 536 644 522 735 684 617 627 646 687 716
Szczecin 497 356 0 473 656 337 364 289 279 338 382 456 680
Wroclaw 341 536 473 0 284 346 504 362 258 191 292 437 574
Krakow 296 644 656 284 0 663 839 694 546 452 550 687 595
Berlin 574 522 337 346 663 0 288 198 277 344 441 577 744
Rostok 668 735 364 504 839 288 0 159 430 512 611 753 924
Lipsk 595 684 289 362 694 198 159 0 341 424 517 648 816
Praga 516 617 279 258 546 277 430 341 0 172 271 411 534
Brno 513 627 338 191 452 344 512 424 172 0 111 276 420
Bratyslawa 566 646 382 292 550 441 611 517 271 111 0 165 314
Koszyce 607 687 456 437 687 577 753 648 411 276 165 0 299
Budapeszt 548 716 680 574 595 744 924 816 534 420 314 299 0;

end;
