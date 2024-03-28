/* author: Norbert Jaśniewicz */
param n;

set I := 1..n;

param c{i in I} := sum{j in I} 1/(i + j - 1);

param b{i in I} := c[i];

param a{i in I, j in I} := 1/(i + j - 1);

var x{i in I} >= 0;

subject to constraint{i in I}: sum{j in I} a[i,j] * x[j] = b[i];

minimize obj: sum{i in I} c[i] * x[i];

solve;

display x;

data;

param n := 5;

end;
