/* author: Norbert Jaśniewicz */
/* Note: Unfinished */
set Materials;
set FirstClassProducts;
set SecondClassProducts;
set Products := FirstClassProducts union SecondClassProducts;


/* Params describing recipies for 1st class products */
param MaterialMin{p in Products, m in Materials} >= 0;
param MaterialMax{p in Products, m in Materials} <= 1;
param WasteRatio{p in FirstClassProducts, m in Materials} >= 0;

/* Params describing (waste) recipies for 2nd class products */
param WasteMinSecond{p in SecondClassProducts, m in Materials} >= 0;
param WasteMaxSecond{p in SecondClassProducts, m in Materials} <= 1;

/* Params describing costs and values */
param MaterialCost{m in Materials} >= 0;
param MaterialMinBuy{m in Materials} >= 0;
param MaterialMaxBuy{m in Materials} >= 0;
param WasteCost{p in FirstClassProducts, m in Materials} >= 0;
param ProductValue{p in Products} >= 0;

/* Decision variables */
var MaterialsUsed{m in Materials, p in Products} >= 0;
var WasteUsed{p in SecondClassProducts, m in Materials} >= 0;
var WasteDisposed{p in FirstClassProducts, m in Materials} >= 0;

/* Objective function */

maximize TotalProfit: 
    (sum{p in FirstClassProducts}  sum{m in Materials} (1-WasteRatio[p, m]) * MaterialsUsed[m,p] * ProductValue[p])
  + sum{p in SecondClassProducts} (sum{m in Materials} (MaterialsUsed[m,p] + WasteUsed[p, m]) * ProductValue[p])
  - sum{m in Materials, p in FirstClassProducts} MaterialsUsed[m,p] * MaterialCost[m]
  - sum{m in Materials, p in SecondClassProducts} MaterialsUsed[m,p] * MaterialCost[m]
  - sum{m in Materials, p in FirstClassProducts} (WasteDisposed[p, m] * WasteCost[p, m]);

/* Ratios in First class products' recipies */
s.t. MaterialMinFirstTotal{p in FirstClassProducts, m in Materials}:
  MaterialsUsed[m,p] >= MaterialMin[m, p] * sum{n in Materials} MaterialsUsed[n,p];

s.t. MaterialMaxFirstTotal{p in FirstClassProducts, m in Materials}:
  MaterialsUsed[m,p] <= MaterialMax[p,m] * sum{n in Materials} MaterialsUsed[n,p];

/* Ratios in Second class products' recipies */
s.t. MaterialMinSecondTotal{p in SecondClassProducts, m in Materials}:
  MaterialsUsed[m,p] >= MaterialMin[m, p] * sum{n in Materials} (MaterialsUsed[n,p] + WasteUsed[p,n]);

s.t. MaterialMaxSecondTotal{p in SecondClassProducts, m in Materials}:
  MaterialsUsed[m,p] <= MaterialMax[p,m] * sum{n in Materials} (MaterialsUsed[n,p] + WasteUsed[p,n]);

/* Material limits */
s.t. MaterialMinLim{m in Materials}:
  sum{p in Products} (MaterialsUsed[m, p]) >= MaterialMinBuy[m];

s.t. MaterialMaxLim{m in Materials}:
  sum{p in Products} (MaterialsUsed[m, p]) <= MaterialMaxBuy[m];

/* Waste limits */

s.t. WasteLimits{m in Materials}:
  sum{p in SecondClassProducts} (WasteUsed[p,m]) + sum{p in FirstClassProducts}(WasteDisposed[p, m]) = sum{p in FirstClassProducts} (WasteRatio[p, m] * MaterialsUsed[m,p]);

solve;

data;

set Materials := 1..3;
set FirstClassProducts := A,B;
set SecondClassProducts := C,D;

param MaterialMin :=
  A 1 0.2
  A 2 0.4
  A 3 0.0
  B 1 0.1
  B 2 0.0
  B 3 0.0
  C 1 0.2
  C 2 0.0
  C 3 0.0
  D 1 0.0
  D 2 0.0
  D 3 0.0;

param MaterialMax :=
  A 1 1.0
  A 2 1.0
  A 3 0.1
  B 1 1.0
  B 2 1.0
  B 3 0.3
  C 1 0.2
  C 2 0.0
  C 3 0.0
  D 1 0.0
  D 2 0.0
  D 3 0.0;

param ProductValue  :=
  A 3.0
  B 2.5
  C 0.6
  D 0.5;

param MaterialMinBuy :=
  1 2000
  2 3000
  3 4000;

param MaterialMaxBuy :=
  1 6000
  2 6000
  3 7000;

param MaterialCost :=
  1 2.1
  2 1.6
  3 1.0;

param WasteRatio :=
  A 1 0.1
  A 2 0.2
  A 3 0.4
  B 1 0.2
  B 2 0.2
  B 3 0.5;

param WasteCost :=
  A 1 0.1
  A 2 0.1
  A 3 0.2
  B 1 0.05
  B 2 0.05
  B 3 0.4;


end;
