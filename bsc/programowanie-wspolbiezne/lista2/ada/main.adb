with Ada.Text_IO;
with Ada.Containers.Vectors;
with Ada.Containers.Ordered_Sets;
with Ada.Containers.Ordered_Maps;
with Ada.Numerics.Discrete_Random;
with Ada.Calendar;
with Ada.Numerics.Float_Random;

-- TODO: Change all names to the pascal case.

procedure Main is
    type Optional_Special_Type is (No_Special, Killer, Wild);
    subtype Special_Type is Optional_Special_Type range Killer .. Wild;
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
        Hist    : Move_History.Vector;
        Pos     : Position;
        Dead    : Boolean;
        Running : Boolean;
    end record;

    procedure Move
       (Old_Pos : Position; New_Pos : out Position; Dead : out Boolean);

    task type Special is
        entry Start (Pos : Position);
        entry Die;
        entry Run (spec : in Special_Type);
        entry Lock;
        entry Unlock;
        entry Status (Spec : out Optional_Special_Type);
    end Special;

    task type Field is
        entry Put (Ok : out Boolean; Die : out Boolean);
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
    end Camera;

    task Id_Manager is
        entry Get_Id (Id : out Traveler_Id);
        entry Release_Id (Id : Traveler_Id);
    end Id_Manager;

    task Init;

    Board     : array (Board_Width, Board_Heigth) of Field;
    Travelers : array (Traveler_Id_Index) of Traveler;
    Specials  : array (Board_Width, Board_Heigth) of Special;

    task body Special is
        Locked     : Boolean               := False;
        Spec_Type  : Optional_Special_Type := No_Special;
        Curr_Pos   : Position;
        Dead       : Boolean               := False;
        Start_Time : Ada.Calendar.Time     := Ada.Calendar.Clock;
        use Ada.Calendar;
    begin
        accept Start (Pos : Position) do
            Curr_Pos := Pos;
        end Start;
        loop
            if not Locked and Spec_Type /= No_Special and
               Start_Time + Duration (15.0) < Ada.Calendar.Clock
            then
                Spec_Type := No_Special;
                Board (Curr_Pos.X, Curr_Pos.Y).Clear;
            end if;
            if Dead and not Locked then
                Spec_Type := No_Special;
            end if;
            select when not Locked =>
                accept Lock do
                    Locked := True;
                end Lock;
            or
                accept Die do
                    Dead := True;
                end Die;
            or when Locked =>
                accept Unlock do
                    Locked := False;
                end Unlock;
            or
                accept Status (Spec : out Optional_Special_Type) do
                    Spec := Spec_Type;
                end Status;
            or when not Locked and Spec_Type = No_Special =>
                accept Run (spec : in Special_Type) do
                    Spec_Type  := spec;
                    Dead       := False;
                    Start_Time := Ada.Calendar.Clock;
                end Run;
            or
                delay 15.0;
            end select;
        end loop;
    end Special;

    task body Init is
        Pos : Position;
    begin
        for I in Board_Width'Range loop
            for J in Board_Heigth'Range loop
                Pos.X := I;
                Pos.Y := J;
                Board (I, J).Start (Pos);
                Specials (I, J).Start (Pos);
            end loop;
        end loop;
    end Init;

    task body Field is
        use Ada.Calendar;

        Occupied : Boolean               := False;
        Pos      : Position;
        New_Id   : Traveler_Id           := 0;
        Gen      : Ada.Numerics.Float_Random.Generator;
        Flip     : Ada.Numerics.Float_Random.Uniformly_Distributed;
        Status   : Optional_Special_Type := No_Special;
    begin
        Ada.Numerics.Float_Random.Reset (Gen);
        accept Start (This_Pos : Position) do
            Pos := This_Pos;
        end Start;
        loop
            select when Occupied =>
                accept Clear do
                    Occupied := False;
                    Status   := No_Special;
                end Clear;
            or
                accept Put (Ok : out Boolean; Die : out Boolean) do
                    Ada.Text_IO.Put_Line
                       ("Field " & Pos'Image & " put called");
                    Die := False;
                    Ada.Text_IO.Put_Line
                       ("Field " & Pos'Image & " put status");
                    Specials (Pos.X, Pos.Y).Status (Status);
                    Ada.Text_IO.Put_Line
                       ("Field " & Pos'Image & " put status ended");
                    if Status = Killer then
                        Ok := True;
                        Specials (Pos.X, Pos.Y).Die;
                        Die    := True;
                        Status := No_Special;
                    elsif Occupied then
                        Ok := False;
                    else
                        Occupied := True;
                        Ok       := True;
                    end if;
                    Ada.Text_IO.Put_Line ("Field " & Pos'Image & " put ended");
                end Put;
            or
                delay 8.0;
                Flip := Ada.Numerics.Float_Random.Random (Gen);
                if not Occupied and Flip < 0.1 then
                    --  Ada.Text_IO.Put_Line ("Killer started at " & Pos'Image);
                    Specials (Pos.X, Pos.Y).Run (spec => Killer);
                elsif not Occupied and Flip < 0.2 then
                    --  Ada.Text_IO.Put_Line ("Wild started at " & Pos'Image);
                    Specials (Pos.X, Pos.Y).Run (spec => Wild);
                elsif not Occupied and New_Id = 0 then
                    --  Ada.Text_IO.Put_Line ("Traveler req at " & Pos'Image);
                    Id_Manager.Get_Id (New_Id);
                    --  Ada.Text_IO.Put_Line
                    --     ("Traveler req at " & Pos'Image & " result: " &
                    --      New_Id'Image);
                    if New_Id /= 0 then
                        Travelers (New_Id).Run
                           (Id => New_Id, X => Pos.X, Y => Pos.Y);
                        New_Id   := 0;
                        Occupied := True;
                    end if;
                end if;
            end select;
        end loop;
    end Field;

    task body Traveler is
        Curr_Pos : Position;
        New_Pos  : Position;
        Id_Priv  : Traveler_Id := 0;
        Locked   : Boolean     := False;
        Hist     : Move_History.Vector;
        Dead     : Boolean     := True;
        Running  : Boolean     := False;
    begin
        loop
            select when Dead and not Locked and Running =>
                delay 0.1;
                Ada.Text_IO.Put_Line ("Traveler " & Id_Priv'Image & " died");
                Id_Manager.Release_Id (Id_Priv);
                Running := False;
            or when not Locked and not Running =>
                accept Run
                   (Id : Traveler_Id; X : Board_Width; Y : Board_Heigth)
                do
                    Curr_Pos.X := X;
                    Curr_Pos.Y := Y;
                    Id_Priv    := Id;
                    Locked     := False;
                    Hist.Append (Curr_Pos);
                    Dead    := False;
                    Running := True;
                end Run;
            or when not Locked =>
                accept Lock do
                    Locked := True;
                end Lock;
            or when Locked =>
                accept Unlock do
                    Locked := False;
                end Unlock;
            or
                accept Get_Report (Report : out Traveler_Report) do
                    Report.Pos  := Curr_Pos;
                    Report.Hist := Hist;
                    Report.Dead := Dead;
                    Hist.Clear;
                    Hist.Append (Curr_Pos);
                end Get_Report;
            or when not Locked and Running =>
                delay 1.0;
                Ada.Text_IO.Put_Line
                   ("Traveler " & Id_Priv'Image & " at " & Curr_Pos'Image &
                    " moving ");
                Move (Old_Pos => Curr_Pos, New_Pos => New_Pos, Dead => Dead);
                Ada.Text_IO.Put_Line
                   ("Traveler " & Id_Priv'Image & " at new field" &
                    Curr_Pos'Image & " and " &
                    (if Dead then "dead" else "alive"));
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
        Available_Ids : array (Traveler_Id_Index) of Boolean;
        Previous_Time : Ada.Calendar.Time    := Ada.Calendar.Clock;
        Current_Time  : Ada.Calendar.Time;
        Ready         : Boolean              := False;

        use Ada.Calendar;
    begin
        for I in Traveler_Id_Index'Range loop
            Available_Ids (I) := True;
        end loop;

        loop
            Current_Time := Ada.Calendar.Clock;
            Ready        := Previous_Time + Duration (3.0) < Current_Time;
            --  Ada.Text_IO.Put_Line ("Ready: " & Ready'Image);
            select when Ready =>
                accept Get_Id (Id : out Traveler_Id) do
                    Id := 0;
                    iterate_ids :
                    for I in Traveler_Id_Index'Range loop
                        if Available_Ids (I) then
                            Id                := Traveler_Id (I);
                            Available_Ids (I) := False;
                            Previous_Time     := Current_Time;
                            --  Ada.Text_IO.Put_Line ("Id " & Id'Image & " taken");
                            exit iterate_ids;
                        end if;
                    end loop iterate_ids;
                end Get_Id;
            or
                accept Release_Id (Id : Traveler_Id) do
                    Available_Ids (Id) := True;
                end Release_Id;
            or
                delay 3.0;
            end select;
        end loop;

    end Id_Manager;

    task body Camera is
        Specials_Status :
           array (Board_Width, Board_Heigth) of Optional_Special_Type;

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
            for I in Board_Heigth'Range loop
                for J in Board_Width'Range loop
                    Specials_Status (J, I) := No_Special;
                end loop;
            end loop;
            Ada.Text_IO.Put_Line ("Locking travelers");
            for I in Travelers'Range loop
                Ada.Text_IO.Put_Line ("Locking traveler #" & I'Image);
                Travelers (I).Lock;
            end loop;
            Ada.Text_IO.Put_Line ("Locking Specials");
            for I in Board_Heigth'Range loop
                for J in Board_Width'Range loop
                    Specials (J, I).Lock;
                end loop;
            end loop;
            Ada.Text_IO.Put_Line ("Specials' status");
            for I in Board_Heigth'Range loop
                for J in Board_Width'Range loop
                    Specials (J, I).Status (Specials_Status (J, I));
                end loop;
            end loop;

            for I in Travelers'Range loop
                Travelers (I).Get_Report (Report);
                if Report.Running then
                    Start := 0;
                    Fin   := Natural (Report.Hist.Length);
                    while Start + 1 < Fin loop
                        Edges.Insert
                           ((F => Report.Hist (Start),
                             T => Report.Hist (Start + 1)));
                        Start := Start + 1;
                    end loop;
                    if not Report.Dead then
                        Verts.Insert (Report.Pos, I);
                    end if;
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
                    elsif Specials_Status (J, I) = Killer then
                        Ada.Text_IO.Put ("*");
                    elsif Specials_Status (J, I) = Wild then
                        Ada.Text_IO.Put ("#");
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
                Travelers (I).Unlock;
            end loop;

            for I in Board_Heigth'Range loop
                for J in Board_Width'Range loop
                    Specials (J, I).Unlock;
                end loop;
            end loop;

            delay (5.0);
        end Make_Photo;
    begin
        Make_Photo;
        loop
            delay 2.0;
            Make_Photo;
        end loop;
    end Camera;

    procedure Move
       (Old_Pos : Position; New_Pos : out Position; Dead : out Boolean)
    is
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
        Random.Reset (Rng);
        Dead    := False;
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
            Board (Pos.X, Pos.Y).Put (Ok, Dead);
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
