with Ada.Numerics.Float_Random;
with Ada.Text_IO;

procedure Main is
  type SemaphoreCounter is new Natural;
  subtype SemaphoreSize is SemaphoreCounter range 1 .. SemaphoreCounter'Last;

  protected type Semaphore is
    procedure Initialize (Val : in SemaphoreSize);
    entry Lock;
    procedure Unlock;
  private
    Size : SemaphoreCounter;
  end Semaphore;

  type ForkId is mod 10;
  subtype PhilosopherId is ForkId;

  type Fork is record
    Sem : Semaphore;
  end record;

  task type Philosopher is
    entry Start (Left : ForkId; Right : ForkId; Id : PhilosopherId);
  end Philosopher;

  task Printer is
    entry Insert (Id : PhilosopherId);
    entry Remove (Id : PhilosopherId);
  end Printer;

  protected body Semaphore is
    procedure Initialize (Val : in SemaphoreSize) is
    begin
      Size := SemaphoreCounter (Val);
    end Initialize;

    entry Lock when Size > 0 is
    begin
      Size := Size - 1;
    end Lock;

    procedure Unlock is
    begin
      Size := Size + 1;
    end Unlock;
  end Semaphore;

  ForksArr : array (ForkId) of Fork;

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

      Smaller := F1;
      Bigger  := F2;
      if F1 > F2 then
        Smaller := F2;
        Bigger  := F1;
      end if;
      ForksArr (Smaller).Sem.Lock;
      ForksArr (Bigger).Sem.Lock;
      Printer.Insert (Self);
      delay Standard.Duration (Flip);
      Printer.Remove (Self);
      ForksArr (Bigger).Sem.Unlock;
      ForksArr (Smaller).Sem.Unlock;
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
  for I in ForkId'Range loop
    ForksArr (I).Sem.Initialize (1);
  end loop;

  for I in PhilosopherId'Range loop
    Philos (I).Start (ForkId (I), I + 1, I);
  end loop;

end Main;
