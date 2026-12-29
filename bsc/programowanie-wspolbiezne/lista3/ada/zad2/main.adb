with Ada.Numerics.Float_Random;
with Ada.Text_IO;

procedure Main is
  protected type Condvar is
    entry Wait;
    entry Signal;
  private
    Allow : Boolean := True;
  end Condvar;

  protected type Mutex is
    entry Lock;
    entry Unlock;
  private
    Locked : Boolean := False;
  end Mutex;

  task Printer is
    entry Insert (Id : String);
    entry Remove (Id : String);
  end Printer;

  task type Reader is
    entry Read;
  end Reader;

  task type Writer is
    entry Write;
  end Writer;

  protected type RW_Mutex is
    entry RLock;
    entry RUnlock;
    entry WLock;
    entry WUnlock;
  private
    Readers : Natural := 0;
    Writer : Boolean := False;
    Writers_Waiting : Natural := 0;
    Reader_Cond : Condvar;
    Writer_Cond : Condvar;  
  end RW_Mutex;

  protected body RW_Mutex is
    entry RLock when not Locked is
    begin
      if Writer or Writers_Waiting > 0 then
        Reader_Cond.Wait;
      end if;
      Readers := Readers + 1;
    end RLock;

    entry RUnlock when Readers > 0 is
    begin
      Readers := Readers - 1;
      if Readers = 0 then
        Writer_Cond.Signal;
      end if;
    end RUnlock;

    entry WLock when not Locked is
    begin
      if Readers > 0 or Writer then
        Writer_Cond.Wait;
      end if;
      Locked := True;
    end WLock;

    entry WUnlock when Locked is
    begin
      Locked := False;
      Reader_Cond.Signal;
    end WUnlock;
  end RW_Mutex;

  protected body Condvar is
    entry Wait when not Allow is
    begin
      Allow := False;
    end Wait;

    entry Signal is
    begin
      Allow := True;
    end Signal;
  end Condvar;

  protected body Mutex is
    entry Lock when not Locked is
    begin
      Locked := True;
    end Lock;

    entry Unlock when Locked is
    begin
      Locked := False;
    end Unlock;
  end Mutex;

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
  null;

end Main;
