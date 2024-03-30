/* author: Norbert Jaśniewicz */

set WeekDays := {'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'};

set GroupNum := 1..4;

set Subject := {'Algebra', 'Analysis', 'Physics', 'Mineral Chemistry', 'Organic Chemistry'}

param GroupStart{Subject, GroupNum} >= 0, < 24;
param GroupFinish{Subject, GroupNum} >= 0, < 24;
param GroupDay{Subject, GroupNum} symbolic in WeekDays;
param GroupGrade{Subject, GroupNum} integer >= 0;

var chosenGroup{Subject, GroupNum} binary;

s.t. GroupChoice{Subject}:
    sum{g in GroupNum} chosenGroup[Subject, g] = 1;

s.t. NoConflicts:
    forall{g1, g2 in GroupNum, s1, s2 in Subject: s1 != s2}:
        (GroupDay[s1, g1] != GroupDay[s2, g2]) or
        (GroupFinish[s1, g1] <= GroupStart[s2, g2]) or
        (GroupFinish[s2, g2] <= GroupStart[s1, g1]) or
        chosenGroup[s1, g1] = 0 or chosenGroup[s2, g2] = 0;

s.t. MaxDaily{w in WeekDays}:
    sum{g in GroupNum, s in Subject: GroupDay[s, g] = w} chosenGroup[s, g] <= 4;

s.t. LaunchTime:
    forall{g in GroupNum, s in Subject}:
      chosenGroup[s, g] = 0 or GroupStart[s, g] <= 12;

maximize TotalGrade:
    sum{g in GroupNum, s in Subject} GroupGrade[s, g] * chosenGroup[s, g];

solve;

data;



end;
