with Ada.Containers; use Ada.Containers;
with Ada.Text_IO; use Ada.Text_IO;

package body Puzzle is

-- FNV-1 hash implementation
function Permutation_Hash(Perm : Permutation) return Hash_Type is
  FNV_Offset : constant Hash_Type := 2166136261;
  FNV_Prime : constant Hash_Type := 16777619;
  Result : Hash_Type := FNV_Offset;
  Byte : Hash_Type := FNV_Offset;
  Index : Permutation_Index := Permutation_Index'First + 1;
begin

  while Index < Permutation_Index'Last loop
    Byte := Hash_Type(Perm(Index - 1)) * 16 + Hash_Type(Perm(Index));
    Result := Result * FNV_Prime;
    Result := Result xor Byte;
    Index := Index + 2;
  end loop;

  Byte := Hash_Type(Perm(Index - 1)) * 16 + Hash_Type(Perm(Index));
  Result := Result * FNV_Prime;
  Result := Result xor Byte;

  return Result;
end Permutation_Hash;

function Get_Item_Priority(Item : Permutation_Queue_Item) return Natural is
begin
  return Item.Prio;
end Get_Item_Priority;

function Compare_Items(Left : Natural; Right : Natural) return Boolean is
begin
  return Left < Right;
end Compare_Items;

procedure Get_Neighbours(Perm : Permutation; Result : Neighbours) is
   
begin

end Get_Neighbours;

function Solve_Puzzle(Initial_Perm : Permutation; Heuristic_Used : Puzzle_Heuristic) return Puzzle_Result is
  result : Puzzle_Result;
begin
  return result;
end;

end Puzzle;
