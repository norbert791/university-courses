with Ada.Text_IO; use Ada.Text_IO;
with Puzzle; use Puzzle;
with Ada.Containers; use Ada.Containers;

procedure main is
  My_Map : Permutation_Set.Set;
  Temp2 : Permutation := (0, 1, 2, 3 ,4 ,5 ,6 ,7, 8, 9 ,10 ,11, 12, 13, 14, 2);
  Temp3 : Permutation := (0, 1, 2, 3 ,4 ,5 ,6 ,7, 8, 9 ,10 ,11, 12, 13, 14, 3);
  Temp4 : Boolean := False;
begin

  Permutation_Set.Insert(My_Map, Temp2);
  Temp4 := Permutation_Set.Contains(My_Map, Temp3);
  Ada.Text_IO.Put_Line(Temp4'Image);

end main;