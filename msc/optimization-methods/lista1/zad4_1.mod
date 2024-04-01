/* author: Norbert Jaśniewicz */

set WeekDays := {'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'};

set GroupNum := 1..4;

set Subject := {'Algebra', 'Analysis', 'Physics', 'Mineral Chemistry', 'Organic Chemistry'};

param groupStart{Subject, GroupNum} >= 0, < 24;
param groupFinish{Subject, GroupNum} >= 0, < 24;
param groupDay{Subject, GroupNum} symbolic in WeekDays;
param groupGrade{Subject, GroupNum} integer >= 0;

set conflictingGroups := {
    (s1,g1,s2,g2) in (Subject cross GroupNum cross Subject cross GroupNum) : 
    s1 != s2 and groupDay[s1, g1] = groupDay[s2, g2] and
    groupFinish[s1, g1] > groupStart[s2, g2] and
    groupFinish[s2, g2] > groupStart[s1, g1]
};

var chosenGroup{Subject, GroupNum} binary;

s.t. GroupChoice{s in Subject}:
    sum{g in GroupNum} chosenGroup[s, g] = 1;

s.t. NoConflicts{(s1, g1, s2, g2) in conflictingGroups}:
    chosenGroup[s1, g1] + chosenGroup[s2, g2] <= 1;

s.t. MaxDaily{w in WeekDays}:
    sum{g in GroupNum, s in Subject: groupDay[s, g] = w} chosenGroup[s, g] <= 4;

s.t. LaunchTime{w in WeekDays}:
    sum{g in GroupNum, s in Subject: groupDay[s, g] = w and groupStart[s, g] >= 12 and groupFinish[s, g] <= 14} (chosenGroup[s, g] * (groupFinish[s,g] - groupStart[s,g])) +
    sum{g in GroupNum, s in Subject: groupDay[s, g] = w and groupStart[s, g] < 12 and groupFinish[s, g] <= 14} (chosenGroup[s, g] * (groupFinish[s,g] - 12)) +
    sum{g in GroupNum, s in Subject: groupDay[s, g] = w and groupStart[s, g] >= 12 and groupFinish[s, g] > 14} (chosenGroup[s, g] * (14 - groupStart[s,g])) <= 1;

s.t. TrainingTime:
    sum{g in GroupNum, s in Subject: groupDay[s,g] = 'Monday' and ((groupStart[s, g] >= 13 and groupStart[s,g] <= 15) or (groupFinish[s, g] >= 13 and groupFinish[s,g] <= 15))} chosenGroup[s, g] +
    sum{g in GroupNum, s in Subject: groupDay[s,g] = 'Wednesday' and ((groupStart[s, g] >= 11 and groupStart[s,g] <= 13) or (groupFinish[s, g] >= 11 and groupFinish[s,g] <= 13))} chosenGroup[s, g] +
    sum{g in GroupNum, s in Subject: groupDay[s,g] = 'Wednesday' and ((groupStart[s, g] >= 13 and groupStart[s,g] <= 15) or (groupFinish[s, g] >= 13 and groupFinish[s,g] <= 15))} chosenGroup[s, g] <= 2;

maximize TotalGrade:
    sum{g in GroupNum, s in Subject} groupGrade[s, g] * chosenGroup[s, g];

solve;

data;

param groupStart : 'Algebra' 'Analysis' 'Physics' 'Mineral Chemistry' 'Organic Chemistry' :=
1 13 13 8 9 9
2 10 10 10 8 10.5
3 10 11 15 13 11
4 11 8 17 13 13;

param groupFinish : 'Algebra' 'Analysis' 'Physics' 'Mineral Chemistry' 'Organic Chemistry' :=
1 15 15 11 10 10.5
2 12 12 13 10 12
3 12 13 18 15 12.5
4 13 10 20 15 14.5;

param groupDay : 'Algebra' 'Analysis' 'Physics' 'Mineral Chemistry' 'Organic Chemistry' :=
1 'Monday' 'Monday' 'Tuesday' 'Monday' 'Monday'
2 'Tuesday' 'Tuesday' 'Tuesday' 'Monday' 'Monday'
3 'Wednesday' 'Wednesday' 'Thursday' 'Thursday' 'Friday'
4 'Wednesday' 'Thursday' 'Thursday' 'Friday' 'Friday';

param groupGrade : 'Algebra' 'Analysis' 'Physics' 'Mineral Chemistry' 'Organic Chemistry' :=
1 5 4 3 10 0
2 4 4 5 10 5
3 10 5 7 7 3
4 5 6 8 5 4;

end;
