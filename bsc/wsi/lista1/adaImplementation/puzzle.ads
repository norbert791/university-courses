with Ada.Containers.Vectors;
with Ada.Containers.Unbounded_Priority_Queues;
with Ada.Containers.Synchronized_Queue_Interfaces;
with Ada.Containers.Unordered_Sets;

package Puzzle is


type Permutation_Index is new Natural range 0..15;
for Permutation_Index'Size use 4;

type Permutation is array (Permutation_Index) of Permutation_Index;
pragma Pack(Permutation);

package Result_Vector is new
  Ada.Containers.Vectors (
    Index_Type => Natural,
    Element_Type => Permutation_Index
  );

type Puzzle_Result is record
  Result_Val : Result_Vector.Vector;
end record;

type Puzzle_Heuristic is access function(perm : Permutation);

function Taxi_Cab(perm : Permutation);

function Solve_Puzzle(Initial_Perm : Permutation; Heuristic_Used : Puzzle_Heuristic) return Puzzle_Result;

function Permutation_Hash(perm : Permutation) return Ada.Containers.Hash_Type;

package Permutation_Set is new
  Ada.Containers.Unordered_Sets (
    Key_Type        => Permutation,
    Element_Type    => Boolean,
    Hash            => Permutation_Hash,
    Equivalent_Keys => "="
  ); 

---------------------------------Part of the package----------------------------------------------
private 

type Permutation_Queue_Item is record
  Value : Permutation;
  Prio : Natural;
end record;

function Get_Item_Priority(Item : Permutation_Queue_Item) return Natural;
function Compare_Items(Left : Natural; Right : Natural) return Boolean;

package Permutation_Interface is
  new Ada.Containers.Synchronized_Queue_Interfaces(Element_Type => Permutation_Queue_Item);


package Permutation_Queue is
  new Ada.Containers.Unbounded_Priority_Queues (
    Queue_Interfaces => Permutation_Interface,
    Queue_Priority => Natural,
    Get_Priority => Get_Item_Priority,
    Before => Compare_Items
  );



end Puzzle;