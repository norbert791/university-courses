with ADa.Containers.Vectors;
package Sim is

type Board_Width is range 0..20;
type Board_Heigth is range 0..15;

type Position is record
  X : Board_Width;
  Y : Board_Heigth;
end record;

type Traveler_Id is new Natural;

task type Field is
  entry Put (Value : in Traveler_Id);
  entry Move(Value : in Traveler_Id);
  entry Camera_Lock(Value : out Traveler_Id; Visited : out Boolean);
end Field;

task type Traveler is
  entry Enter (Id : in Traveler_Id);
  entry Leave;
end Traveler;

type Traveler_Vector is new ADa.Containers.Vectors.Vector(Traveler);
--  type Traveler_Manager is 

task type Camera is 
  entry Lock;
end Camera;

type Board is array (Board_Width, Board_Heigth) of Field;

end Sim;