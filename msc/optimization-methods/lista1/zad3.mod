
set Materials;
set FirstClassProducts;
set SecondClassProducts;
set Products := FirstClassProducts union SecondClassProducts;


/* Params describing recipies for 1st class products */
param MaterialMinFirst{p in FirstClassProducts, m in Materials} >= 0;
param MaterialMaxFirst{p in FirstClassProducts, m in Materials} <= 1;
param WasteRatio{p in FirstClassProducts, m in Materials} >= 0;

/* Params describing recipies for 2nd class products */
param MaterialMinSecond{p in SecondClassProducts, m in Materials} >= 0;
param MaterialMaxSecond{p in SecondClassProducts, m in Materials} <= 1;
param WasteMinSecond{p in SecondClassProducts, m in Materials} >= 0;
param WasteMaxSecond{p in SecondClassProducts, m in Materials} <= 1;

/* Params describing costs and values */
param MaterialCost{m in Materials} >= 0;
param MaterialMinBuy{m in Materials} >= 0;
param MaterialMaxBuy{m in Materials} >= 0;
param WasteCost{p in Products, m in Materials} >= 0;
param ProductValue{p in Products} >= 0;

/* Decision variables */
var MaterialsFirstUsed{m in Materials, p in Products} >= 0;
var MaterialsSecondUsed{m in Materials, p in Products} >= 0;
var WasteUsed{m in Materials, p in Products} >= 0;
var WasteUtilized{m in Materials} >= 0;

/* Objective function */

maximize TotalProfit: 
    (sum{p in FirstClassProducts}  sum{m in Materials} (1-WasteRatio[p, m]) * MaterialsFirstUsed[m,p] * ProductValue[p])
  + sum{p in SecondClassProducts} (sum{m in Materials} (MaterialsSecondUsed[m,p] + WasteUsed[p, m]) * ProductValue[p])
  - sum{m in Materials, p in FirstClassProducts} MaterialsFirstUsed[m,p] * MaterialCost[m]
  - sum{m in Materials, p in SecondClassProducts} MaterialsSecondUsed[m,p] * MaterialCost[m]
  - sum{m in Materials} (WasteUtilized[m] * WasteCost[m]);

/* Ratios in First class products' recipies */
s.t. MaterialMinFirstTotal{p in FirstClassProducts, m in Materials}:
  MaterialsFirstUsed[m,p] >= MaterialMinFirst[m, p] * sum{n in Materials} MaterialsFirstUsed[n,p];

s.t. MaterialMaxFirstTotal{p in FirstClassProducts, m in Materials}:
  MaterialsFirstUsed[m,p] <= MaterialMaxFirst[p,m] * sum{n in Materials} MaterialsFirstUsed[n,p];

/* Ratios in Second class products' recipies */
s.t. MaterialMinSecondTotal{p in SecondClassProducts, m in Materials}:
  MaterialsSecondUsed[m,p] >= MaterialMinSecond[m, p] * sum{n in Materials} (MaterialsSecondUsed[n,p] + WasteUsed[n,p]);

s.t. MaterialMaxSecondTotal{p in SecondClassProducts, m in Materials}:
  MaterialsSecondUsed[m,p] <= MaterialMaxSecond[p,m] * sum{n in Materials} (MaterialsSecondUsed[n,p] + WasteUsed[n,p]);

/* Material limits */
s.t. MaterialMin{m in Materials}:
  sum{p in Products} (MaterialsFirstUsed[m, p] + MaterialsSecondUsed[m, p]) >= MaterialMinBuy[m];

s.t. MaterialMax{m in Materials}:
  sum{p in Products} (MaterialsFirstUsed[m, p] + MaterialsSecondUsed[m, p]) <= MaterialMaxBuy[m];

/* Waste limits */

s.t. WasteLimits{m in Materials}:
  (sum{p in Products} WasteUsed[p,m]) + WasteUtilized[m] = sum{p in Products} (WasteRatio[p, m] * MaterialsFirstUsed[m,p]);

solve;

data;

set Materials := 1..3;
set FirstClassProducts := A,B;
set SecondClassProducts := C,D;

param MaterialMinFirst :=
  A 1 0.2
  A 2 0.4
  A 3 0.0
  B 1 0.1
  B 2 0.0
  B 3 0.0;

param MaterialMaxFirst :=
  A 1 1.0
  A 2 1.0
  A 3 0.1
  B 1 1.0
  B 2 1.0
  B 3 0.3;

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
  1 0.1
  2 0.2
  3 0.3;

end;
