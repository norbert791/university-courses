with Ada.Text_IO;
with Ada.Containers.Vectors;
with Ada.Containers.Ordered_Sets;
with Ada.Containers.Ordered_Maps;
with Ada.Numerics.Discrete_Random;
with Ada.Calendar;

-- TODO: Change all names to the pascal case.

procedure Main is
    type Board_Heigth is range 1 .. 15;
    type Board_Width is range 1 .. 20;
    type Traveler_Id is range 0 .. 8;
    subtype Traveler_Id_Index is Traveler_Id range 1 .. Traveler_Id'Last;

    type Position is record
        X : Board_Width;
        Y : Board_Heigth;
    end record;

    function "<" (L, R : Position) return Boolean is
    begin
        return L.X < R.X or else (L.X = R.X and L.Y < R.Y);
    end "<";

    package Move_History is new Ada.Containers.Vectors
       (Index_Type => Natural, Element_Type => Position);

    type Traveler_Report is record
        Hist : Move_History.Vector;
        Pos  : Position;
    end record;

    procedure Move (Old_Pos : Position; New_Pos : out Position);

    task type Field is
        entry Put (Ok : out Boolean);
        entry Clear;
        entry Start (This_Pos : Position);
    end Field;

    task type Traveler is
        entry Run (Id : Traveler_Id; X : Board_Width; Y : Board_Heigth);
        entry Lock;
        entry Unlock;
        entry Get_Report (Report : out Traveler_Report);
    end Traveler;

    task Camera is
        entry Traveler_Start (Id : Traveler_Id);
    end Camera;

    task Id_Manager is
        entry Get_Id (Id : out Traveler_Id; Ids_Available : out Boolean);
    end Id_Manager;

    task InitFields;

    Board     : array (Board_Width, Board_Heigth) of Field;
    Travelers : array (Traveler_Id_Index) of Traveler;

    task body InitFields is
        Pos : Position;
    begin
        for I in Board_Width'Range loop
            for J in Board_Heigth'Range loop
                Pos.X := I;
                Pos.Y := J;
                Board (I, J).Start (Pos);
            end loop;
        end loop;
    end InitFields;

    task body Field is
        use Ada.Calendar;

        Occupied      : Boolean     := False;
        Pos           : Position;
        New_Id        : Traveler_Id := 0;
        Ids_Available : Boolean     := True;
    begin
        accept Start (This_Pos : Position) do
            Pos := This_Pos;
        end Start;
        loop
            select when Occupied =>
                accept Clear do
                    Occupied := False;
                end Clear;
            or
                accept Put (Ok : out Boolean) do
                    if Occupied then
                        Ok := False;
                    else
                        Occupied := True;
                        Ok       := True;
                    end if;
                end Put;
            or when not Occupied and Ids_Available and New_Id = 0 =>
                delay (3.0);
                Id_Manager.Get_Id (New_Id, Ids_Available);
                if New_Id /= 0 then
                    Travelers (New_Id).Run
                       (Id => New_Id, X => Pos.X, Y => Pos.Y);
                    New_Id   := 0;
                    Occupied := True;
                end if;
            end select;
        end loop;
    end Field;

    task body Traveler is
        Curr_Pos : Position;
        New_Pos  : Position;
        Id_Priv  : Traveler_Id;
        Locked   : Boolean := True;
        Hist     : Move_History.Vector;
    begin
        while Locked loop
            select
                accept Run
                   (Id : Traveler_Id; X : Board_Width; Y : Board_Heigth)
                do
                    Curr_Pos.X := X;
                    Curr_Pos.Y := Y;
                    Id_Priv    := Id;
                    Locked     := False;
                end Run;
            end select;
        end loop;

        Hist.Append (Curr_Pos);
        Camera.Traveler_Start (Id => Id_Priv);

        loop
            select when not Locked =>
                accept Lock do
                    Locked := True;
                end Lock;
            or when Locked =>
                accept Unlock do
                    Locked := False;
                end Unlock;
            or when Locked =>
                accept Get_Report (Report : out Traveler_Report) do
                    Report.Pos  := Curr_Pos;
                    Report.Hist := Hist;
                    Hist.Clear;
                    Hist.Append (Curr_Pos);
                end Get_Report;
            or when not Locked =>
                delay 1.0;
                Move (Old_Pos => Curr_Pos, New_Pos => New_Pos);
                if New_Pos /= Curr_Pos then
                    Board (Curr_Pos.X, Curr_Pos.Y).Clear;
                    Curr_Pos := New_Pos;
                    Hist.Append (Curr_Pos);
                end if;
            end select;
        end loop;
    end Traveler;

    task body Id_Manager is
        Limit         : constant Traveler_Id := Traveler_Id'Last;
        Current_Id    : Traveler_Id          := 1;
        Previous_Time : Ada.Calendar.Time    := Ada.Calendar.Clock;
        Current_Time  : Ada.Calendar.Time;
        Ready         : Boolean              := False;

        use Ada.Calendar;
    begin
        while Current_Id < Limit loop
            Current_Time := Ada.Calendar.Clock;
            Ready        := Previous_Time + Duration (3.0) < Current_Time;
            accept Get_Id (Id : out Traveler_Id; Ids_Available : out Boolean)
            do
                Ids_Available := True;
                if Ready then
                    Id            := Current_Id;
                    Current_Id    := Current_Id + 1;
                    Previous_Time := Current_Time;
                else
                    Id := 0;
                end if;
            end Get_Id;
        end loop;

        loop
            accept Get_Id (Id : out Traveler_Id; Ids_Available : out Boolean)
            do
                Id            := 0;
                Ids_Available := False;
            end Get_Id;
        end loop;

    end Id_Manager;

    task body Camera is
        Started_Travelers : array (Traveler_Id_Index) of Boolean :=
           (others => False);

        procedure Make_Photo is
            type Pair is record
                F : Position;
                T : Position;
            end record;

            function "<" (L, R : Pair) return Boolean is
            begin
                return L.F < R.F or else (L.F = R.F and L.T < R.T);
            end "<";

            function "=" (L, R : Pair) return Boolean is
            begin
                return
                   (L.F = R.F and L.T = R.T) or else (L.F = R.T and L.T = R.F);
            end "=";

            package Edge_Set is new Ada.Containers.Ordered_Sets
               (Element_Type => Pair);
            package Vertex_Map is new Ada.Containers.Ordered_Maps
               (Key_Type => Position, Element_Type => Traveler_Id);

            Edges  : Edge_Set.Set;
            Verts  : Vertex_Map.Map;
            Report : Traveler_Report;
            Id     : Traveler_Id;
            Pos    : Position;
            Pos2   : Position;

            Start, Fin : Natural := 0;
        begin
            for I in Travelers'Range loop
                if Started_Travelers (I) then
                    Travelers (I).Lock;
                end if;
            end loop;
            for I in Travelers'Range loop
                if Started_Travelers (I) then
                    Travelers (I).Get_Report (Report);
                    Start := 0;
                    Fin   := Natural (Report.Hist.Length);
                    while Start + 1 < Fin loop
                        Edges.Insert
                           ((F => Report.Hist (Start),
                             T => Report.Hist (Start + 1)));
                        Start := Start + 1;
                    end loop;
                    Verts.Insert (Report.Pos, I);
                end if;
            end loop;

            Ada.Text_IO.Put_Line ("---------------------------------");

            for I in Board_Heigth'Range loop
                for J in Board_Width'Range loop
                    Pos := (X => J, Y => I);
                    if Verts.Contains (Key => Pos) then
                        Id := Verts (Pos);
                        Ada.Text_IO.Put (Id'Image);
                    else
                        Ada.Text_IO.Put ("0");
                    end if;
                    if J < Board_Width'Last then
                        Pos2 := (X => J + 1, Y => I);
                        if Edges.Contains (Item => (F => Pos, T => Pos2)) then
                            Ada.Text_IO.Put ("-");
                        else
                            Ada.Text_IO.Put (" ");
                        end if;
                    end if;
                end loop;
                Ada.Text_IO.New_Line;
                for J in Board_Width'Range loop
                    Pos := (X => J, Y => I);
                    if I < Board_Heigth'Last then
                        Pos2 := (X => J, Y => I + 1);
                        if Edges.Contains (Item => (F => Pos, T => Pos2)) then
                            Ada.Text_IO.Put ("|");
                        else
                            Ada.Text_IO.Put (" ");
                        end if;
                    end if;
                    Ada.Text_IO.Put (" ");
                end loop;
                Ada.Text_IO.New_Line;
            end loop;

            Ada.Text_IO.Put_Line ("---------------------------------");

            for I in Travelers'Range loop
                if Started_Travelers (I) then
                    Travelers (I).Unlock;
                end if;
            end loop;
            delay (5.0);
        end Make_Photo;
    begin
        Make_Photo;
        loop
            select
                accept Traveler_Start (Id : Traveler_Id) do
                    Started_Travelers (Id) := True;
                end Traveler_Start;
            or
                delay 2.0;
                Make_Photo;
            end select;
        end loop;
    end Camera;

    procedure Move (Old_Pos : Position; New_Pos : out Position) is
        type Pos_Arr_Index is range 0 .. 4;
        subtype Pos_Arr_Valid_Index is
           Pos_Arr_Index range Pos_Arr_Index'First .. Pos_Arr_Index'Last - 1;

        package Random is new Ada.Numerics.Discrete_Random
           (Pos_Arr_Valid_Index);

        Pos       : Position;
        Pos_V     : array (Pos_Arr_Index) of Position;
        Rng       : Random.Generator;
        Limit     : Pos_Arr_Index := 0;
        It, Index : Pos_Arr_Index;
        Ok        : Boolean       := False;

    begin
        New_Pos := Old_Pos;
        if New_Pos.X < Board_Width'Last then
            Pos           := Old_Pos;
            Pos.X         := Pos.X + 1;
            Pos_V (Limit) := Pos;
            Limit         := Limit + 1;
            Ok            := True;
        end if;
        if New_Pos.Y < Board_Heigth'Last then
            Pos           := Old_Pos;
            Pos.Y         := Pos.Y + 1;
            Pos_V (Limit) := Pos;
            Limit         := Limit + 1;
            Ok            := True;
        end if;
        if New_Pos.X > Board_Width'First then
            Pos           := Old_Pos;
            Pos.X         := Pos.X - 1;
            Pos_V (Limit) := Pos;
            Limit         := Limit + 1;
            Ok            := True;
        end if;
        if New_Pos.Y > Board_Heigth'First then
            Pos           := Old_Pos;
            Pos.Y         := Pos.Y - 1;
            Pos_V (Limit) := Pos;
            Limit         := Limit + 1;
            Ok            := True;
        end if;

        if not Ok then
            return;
        end if;

        It := Pos_Arr_Index'First;

        while It < Limit loop
            Index         := Random.Random (Rng, It, Pos_Arr_Valid_Index'Last);
            Pos           := Pos_V (Index);
            Pos_V (Index) := Pos_V (It);
            Pos_V (It)    := Pos;
            It            := It + 1;
        end loop;

        New_Pos := Old_Pos;

        It := Pos_Arr_Index'First;

        while It < Limit loop
            Pos := Pos_V (It);
            Board (Pos.X, Pos.Y).Put (Ok);
            if Ok then
                New_Pos := Pos;
                exit;
            end if;
            It := It + 1;
        end loop;
    end Move;
begin
    null;
end Main;
