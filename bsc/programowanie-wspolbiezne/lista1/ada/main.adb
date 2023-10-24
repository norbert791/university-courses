with Ada.Text_IO;
with Ada.Containers.Vectors;
with Ada.Numerics.Discrete_Random;

-- TODO: Change all names to the pascal case.

procedure Main is
    type Board_Heigth is range 1 .. 15;
    type Board_Width is range 1 .. 20;
    type Traveler_Id is range 0 .. 10;
    subtype Traveler_Id_Index is Traveler_Id range 1 .. Traveler_Id'Last;

    type Position is record
        X : Board_Width;
        Y : Board_Heigth;
    end record;

    task type Field is
        entry Put (Id : Traveler_Id; Ok : out Boolean);
        entry Clear;
        entry Get_Status (Id : out Traveler_Id; Status : out Boolean);
    end Field;

    task type Traveler is
        entry Set_Pos (New_Pos : Position);
        entry Run (Id : Traveler_Id; X : Board_Width; Y : Board_Heigth);
    end Traveler;

    task Camera is
        entry Move
           (Id           :     Traveler_Id; Old_Position : Position;
            New_Position : out Position);
        entry Insert (Id : Traveler_Id);
    end Camera;

    task Spawner;

    Board     : array (Board_Width, Board_Heigth) of Field;
    Travelers : array (Traveler_Id_Index) of Traveler;

    task body Field is
        Visited    : Boolean     := False;
        Current_Id : Traveler_Id := 0;
    begin
        loop
            select when Current_Id /= 0 =>
                accept Clear do
                    Visited := False;
                end Clear;
            or
                accept Put (Id : Traveler_Id; Ok : out Boolean) do
                    if Current_Id /= 0 then
                        Ok := False;
                    else
                        Visited    := True;
                        Current_Id := Id;
                        Ok         := True;
                    end if;
                end Put;
            or
                accept Get_Status (Id : out Traveler_Id; Status : out Boolean)
                do
                    Id     := Current_Id;
                    Status := Visited;
                end Get_Status;
            end select;
        end loop;
    end Field;

    task body Traveler is
        Curr_Pos : Position := (X => 1, Y => 1);
        Id_Priv  : Traveler_Id;
    begin
        accept Run (Id : Traveler_Id; X : Board_Width; Y : Board_Heigth) do
            Curr_Pos.X := X;
            Curr_Pos.Y := Y;
            Id_Priv    := Id;
        end Run;
        loop
            select
                accept Set_Pos (New_Pos : Position) do
                    Curr_Pos := New_Pos;
                end Set_Pos;
            or
                delay 1.0;
                Camera.Move (Id_Priv, Curr_Pos, Curr_Pos);
            end select;
        end loop;
    end Traveler;

    task body Spawner is
        Limit      : constant Traveler_Id := Traveler_Id'Last;
        Current_Id : Traveler_Id          := 1;
    begin
        loop
            delay (1.0);
            if Current_Id <= Limit then
                Camera.Insert (Current_Id);
                Current_Id := Current_Id + 1;
            end if;
        end loop;
    end Spawner;

    task body Camera is
        type Pos_Arr_Index is range 0 .. 4;
        package Random is new Ada.Numerics.Discrete_Random (Pos_Arr_Index);

        Insert_Status : Boolean;
        Pos           : Position;
        Pos_V         : array (Pos_Arr_Index) of Position;
        Rng           : Random.Generator;
        Index         : Pos_Arr_Index;
        It            : Pos_Arr_Index;
        Limit         : Pos_Arr_Index := 0;
        Ok            : Boolean;
        Trav_Id       : Traveler_Id;
    begin
        loop
            select
                accept Insert (Id : Traveler_Id) do
                    for I in Board_Heigth'Range loop
                        for J in Board_Width'Range loop
                            Board (J, I).Put (Id, Insert_Status);
                            if Insert_Status then
                                Travelers (Id).Run (Id, J, I);
                                exit;
                            end if;
                            if Insert_Status then
                                exit;
                            end if;
                        end loop;
                    end loop;
                end Insert;
            or
                accept Move
                   (Id           :     Traveler_Id; Old_Position : Position;
                    New_Position : out Position)
                do
                    Limit        := 0;
                    New_Position := Old_Position;
                    if New_Position.X < Board_Width'Last then
                        Pos           := New_Position;
                        Pos.X         := New_Position.X + 1;
                        Pos_V (Limit) := Pos;
                        Limit         := Limit + 1;
                    end if;
                    if New_Position.Y < Board_Heigth'Last then
                        Pos           := New_Position;
                        Pos.Y         := New_Position.Y + 1;
                        Pos_V (Limit) := Pos;
                        Limit         := Limit + 1;
                    end if;
                    if New_Position.X > Board_Width'First then
                        Pos           := New_Position;
                        Pos.X         := New_Position.X - 1;
                        Pos_V (Limit) := Pos;
                        Limit         := Limit + 1;
                    end if;
                    if New_Position.Y > Board_Heigth'First then
                        Pos           := New_Position;
                        Pos.Y         := New_Position.Y - 1;
                        Pos_V (Limit) := Pos;
                        Limit         := Limit + 1;
                    end if;

                    It := Pos_Arr_Index'First;

                    while It < Limit loop
                        Index         := Random.Random (Rng);
                        Pos           := Pos_V (Index);
                        Pos_V (Index) := Pos_V (It);
                        Pos_V (It)    := Pos;
                    end loop;

                    New_Position := Old_Position;

                    It := Pos_Arr_Index'First;

                    while It < Limit loop
                        Pos := Pos_V (It);
                        Board (Pos.X, Pos.Y).Put (Id, Ok);
                        if Ok then
                            Travelers (Id).Set_Pos (Pos);
                            Board (Old_Position.X, Old_Position.Y).Clear;
                            New_Position := Pos;
                            exit;
                        end if;
                    end loop;
                end Move;
            or
                delay (5.0);
                for I in Board_Heigth'Range loop
                    Ada.Text_IO.Put ("|");
                    for J in Board_Width'Range loop
                        Board (J, I).Get_Status (Trav_Id, Ok);
                        if Trav_Id /= 0 then
                            Ada.Text_IO.Put (Trav_Id'Image & "|");
                        elsif Ok then
                            Ada.Text_IO.Put ("--|");
                        else
                            Ada.Text_IO.Put ("  |");
                        end if;
                    end loop;
                    Ada.Text_IO.New_Line;
                end loop;
            end select;
        end loop;
    end Camera;

begin
    Ada.Text_IO.Put_Line ("Starting...");
end Main;
