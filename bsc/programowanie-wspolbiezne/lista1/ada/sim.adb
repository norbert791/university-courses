package body Sim is

task body Field is
    occupied : Bool := False;
    trav_Id : Traveler_Id := 0;
begin
    loop
        select
            when trav_Id = 0 =>
                accept Put (Value : Traveler_Id) do
                    occupied := True;
                    trav_Id := Traveler_Id;
                end Put;
        or
            when trav_id = 0 =>
                accept Move(Value : Traveler_Id) do
                    occupied := True;
                    trav_Id := Traveler_Id;
                end Move;
        end select;
    end loop;
end Field;

end Sim;