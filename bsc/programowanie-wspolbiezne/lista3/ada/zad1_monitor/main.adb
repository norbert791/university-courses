with Ada.Numerics.Float_Random;
with Ada.Text_IO;

procedure Main is
  type ForkId is mod 10;
  subtype PhilosopherId is ForkId;

  task type Philosopher is
    entry Start (Left : ForkId; Right : ForkId; Id : PhilosopherId);
  end Philosopher;

  task Printer is
    entry Insert (Id : PhilosopherId);
    entry Remove (Id : PhilosopherId);
  end Printer;

  type ForkArray is array (ForkId) of Boolean;

  protected type Monitor is
    entry Lock (F1, F2 : ForkId);
    entry Unlock (F1, F2 : ForkId);
  private
    entry Lock_Priv;
    entry Unlock_Priv;
    Forks : ForkArray := (others => True);
  end Monitor;

  protected body Monitor is
    entry Lock (F1, F2 : ForkId) when Forks (F1) and Forks (F2) is
    begin
      Forks (F1) := False;
      Forks (F2) := False;
    end Lock;
    entry Unlock (F1, F2 : ForkId) when not Forks (F1) and not Forks (F2 + 1)
    is
    begin
      Forks (F1) := True;
      Forks (F2) := True;
    end Unlock;
  end Monitor;

  Mon : Monitor;

  task body Philosopher is
    Self            : PhilosopherId;
    F1, F2          : ForkId;
    Smaller, Bigger : ForkId;
    Gen             : Ada.Numerics.Float_Random.Generator;
    Flip            : Float;
  begin
    Ada.Numerics.Float_Random.Reset (Gen);
    accept Start (Left : ForkId; Right : ForkId; Id : PhilosopherId) do
      F1   := Left;
      F2   := Right;
      Self := Id;
    end Start;
    loop
      Flip := Ada.Numerics.Float_Random.Random (Gen) + 0.1;
      Flip := Flip * 10.0;
      delay Standard.Duration (Flip);
      Mon.Lock (F1, F2);
      Printer.Insert (Self);
      delay Standard.Duration (Flip);
      Printer.Remove (Self);
      Mon.Unlock (F1, F2);
    end loop;

  end Philosopher;

  task body Printer is
    Philos : array (PhilosopherId) of Boolean := (others => False);
    procedure Print is
    begin
      Ada.Text_IO.Put ("[");
      for I in PhilosopherId'Range loop
        if Philos (I) then
          Ada.Text_IO.Put_Line
           (" (Fork: " & ForkId'Image (I) & ", Phil: " &
            PhilosopherId'Image (I) & "Fork: " & ForkId'Image (I + 1) & ") ");
        end if;
      end loop;
      Ada.Text_IO.Put_Line ("]");
    end Print;
  begin
    loop
      select
        accept Insert (Id : PhilosopherId) do
          Philos (Id) := True;
          Print;
        end Insert;
      or
        accept Remove (Id : PhilosopherId) do
          Philos (Id) := False;
          Print;
        end Remove;
      end select;
    end loop;
  end Printer;

  Philos : array (PhilosopherId) of Philosopher;
begin
  for I in PhilosopherId'Range loop
    Philos (I).Start (ForkId (I), I + 1, I);
  end loop;

end Main;
