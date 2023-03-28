with Ada.Text_IO; use Ada.Text_IO;
with Puzzle; use Puzzle;
with Ada.Containers; use Ada.Containers;

procedure main is
  My_Map : Permutation_Map.My_Map;
  Temp2 : Permutation := (0, 1, 2, 3 ,4 ,5 ,6 ,7, 8, 9 ,10 ,11, 12, 13, 14, 2);
begin

  My_Map.Include(Temp2, True)
  Ada.Text_IO.Put_Line(Temp.Prio'Image);

end main;