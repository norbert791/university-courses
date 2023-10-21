with Ada.Text_IO;
with Ada.Containers.Vectors;

-- TODO: Change all names to the pascal case.

procedure Main is
    type Board_Heigth is range 1 .. 15;
    type Board_Width is range 1 .. 20;
    type Traveler_Id is new Natural;

    type Position is record
        X : Board_Width;
        Y : Board_Heigth;
    end record;

    task type Field is 
        entry Put (id : Traveler_Id);
        entry Move(id : Traveler_Id);
        entry Leave;
        entry Photo(id : out Traveler_Id; occupied : out Boolean);
    end Field;

    task type Traveler is
        entry Leave;
    end Traveler;

    type Field_Array is array(Board_Heigth, Board_Width) of Field;
    
    package Traveler_Vector is new Ada.Containers.Vectors(Index_Type => Traveler_Id, Element_Type => Traveler);
    use Traveler_Vector;
    Travelers : Traveler_Vector;

    task Camera is
        entry Lock(success : out Boolean);
        entry Unlock;
    end Camera;

    task Spawner;

    task body Field is
        Visited : Boolean := False;
        Id : Traveler_Id := 0;
        Succ : Boolean := False;
    begin
        loop
            select
                when Id = 0 =>
                accept Put(newId : Traveler_Id) do
                    while not Succ loop
                        select 
                            accept Photo(curr_id : out Traveler_Id; occupied : out Boolean) do
                                curr_id := Id;
                                occupied := Visited;
                            end Photo;
                        or
                            Camera.Lock(Succ);
                        end select;
                    end loop;
                    Id := newId;
                    Visited := True;
                    Camera.Unlock;
                    Succ := False;
                end Put;
            or
                when Id = 0 =>
                accept Move(newId : Traveler_Id) do
                    while not Succ loop
                        select 
                            accept Photo(curr_id : out Traveler_Id; occupied : out Boolean) do
                                curr_id := Id;
                                occupied := Visited;
                            end Photo;
                        or
                            Camera.Lock(Succ);
                        end select;
                    end loop;
                    Travelers(newId).Leave;
                    Id := newId;
                    Visited := True;
                    Camera.Unlock;
                    Succ := False;
                end Move;
            or
                when Id /= 0 =>
                accept Leave do
                    Id := 0;
                end Leave;
            or
                accept Photo(curr_id : out Traveler_Id; occupied : out Boolean) do
                    curr_id := Id;
                    occupied := Visited;
                end Photo;
            end select;
        end loop;
    end Field;

    task body Traveler is
        Id : Traveler_Id := 0;
        Pos : Position;
    begin
        loop
            delay(1.0);

        end loop;
    end Traveler;
begin
    Ada.Text_IO.Put_Line("Hello, world!");
end Main;
