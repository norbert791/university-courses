/* author: Norbert Jaśniewicz */

set WeekDays := {'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'};

set GroupNum := 1..4;
set LaunchNum := 1..3;
set TrainingNum := LaunchNum;

set Subject := {'Algebra', 'Analysis', 'Physics', 'Mineral Chemistry', 'Organic Chemistry'};

param groupStart{Subject, GroupNum} >= 0, < 24;
param groupFinish{Subject, GroupNum} >= 0, < 24;
param groupDay{Subject, GroupNum} symbolic in WeekDays;
param groupGrade{Subject, GroupNum} integer >= 0;

param launchStart{WeekDays, LaunchNum} >= 12, <= 14;
param launchFinish{WeekDays, LaunchNum} >= 12, <= 14;
param trainingStart{TrainingNum} >= 0;
param trainingFinish{TrainingNum} >= 0;
param trainingDay{TrainingNum} symbolic in WeekDays;

set conflictingGroups := {
    (s1,g1,s2,g2) in (Subject cross GroupNum cross Subject cross GroupNum) : 
    s1 != s2 and groupDay[s1, g1] = groupDay[s2, g2] and
    groupFinish[s1, g1] > groupStart[s2, g2] and
    groupFinish[s2, g2] > groupStart[s1, g1]
};

set launchConflict := {
    (s, g, w, l) in (Subject cross GroupNum cross WeekDays cross LaunchNum) :
    groupDay[s, g] = w and
    launchFinish[w, l] > groupStart[s, g] and
    groupFinish[s, g] > launchStart[w, l]
};

set trainingConflict := {
    (s, g, n) in (Subject cross GroupNum cross TrainingNum) :
    groupDay[s, g] = trainingDay[n] and
    trainingFinish[n] > groupStart[s, g] and
    groupFinish[s, g] > trainingStart[n]
};

var chosenGroup{Subject, GroupNum} binary;
var chosenLaunch{WeekDays, LaunchNum} binary;
var chosenTraining{TrainingNum} binary;

s.t. GroupChoice{s in Subject}:
    sum{g in GroupNum} chosenGroup[s, g] = 1;

s.t. LaunchChoice{w in WeekDays}:
    sum{n in LaunchNum} chosenLaunch[w, n] = 1;

s.t. TrainingChoice:
    sum{n in TrainingNum} chosenTraining[n] >= 1;

s.t. NoGroupConflicts{(s1, g1, s2, g2) in conflictingGroups}:
    chosenGroup[s1, g1] + chosenGroup[s2, g2] <= 1;

s.t. NoLaunchConflicts{(s, g, w, l) in launchConflict}:
    chosenGroup[s, g] + chosenLaunch[w, l] <= 1;

s.t. NoTrainingConflicts{(s, g, n) in trainingConflict}:
    chosenGroup[s, g] + chosenTraining[n] <= 1;

s.t. MaxDaily{w in WeekDays}:
    sum{g in GroupNum, s in Subject: groupDay[s, g] = w} chosenGroup[s, g] * (groupFinish[s,g] - groupStart[s,g]) <= 4;

s.t. ChosenDays:
    (sum{g in GroupNum, s in Subject: groupDay[s, g] = 'Wednesday' or groupDay[s, g] = 'Friday'} chosenGroup[s, g]) = 0;

s.t. Preferences{g in GroupNum, s in Subject : groupGrade[s, g] < 5}:
    chosenGroup[s, g] = 0;

maximize TotalGrade:
    sum{g in GroupNum, s in Subject} groupGrade[s, g] * chosenGroup[s, g];

solve;

display chosenGroup;
display TotalGrade;

for {s in Subject, g in GroupNum : chosenGroup[s, g] == 1} {
    printf "Group %d for %s\n", g, s;
}

data;

param groupStart : 1 2 3 4 :=
'Algebra' 13 10 10 11
'Analysis' 13 10 11 8
'Physics' 8 10 15 17
'Mineral Chemistry' 8 8 13 13
'Organic Chemistry' 9 10.5 11 13;

param groupFinish : 1 2 3 4 :=
'Algebra' 15 12 12 13
'Analysis' 15 12 13 10
'Physics' 11 13 18 20
'Mineral Chemistry' 10 10 15 15
'Organic Chemistry' 10.5 12 12.5 14.5;

param groupDay : 1 2 3 4 :=
'Algebra' 'Monday' 'Tuesday' 'Wednesday' 'Wednesday'
'Analysis' 'Monday' 'Tuesday' 'Wednesday' 'Thursday'
'Physics' 'Tuesday' 'Tuesday' 'Thursday' 'Thursday'
'Mineral Chemistry' 'Monday' 'Monday' 'Thursday' 'Friday'
'Organic Chemistry' 'Monday' 'Monday' 'Friday' 'Friday';

param groupGrade : 1 2 3 4 :=
'Algebra' 5 4 10 5
'Analysis' 4 4 5 6
'Physics' 3 5 7 8
'Mineral Chemistry' 10 10 7 5
'Organic Chemistry' 0 5 3 4;

param launchStart : 1 2 3 :=
'Monday' 12 12.5 13
'Tuesday' 12 12.5 13
'Wednesday' 12 12.5 13
'Thursday' 12 12.5 13
'Friday' 12 12.5 13;

param launchFinish : 1 2 3 :=
'Monday' 13 13.5 14
'Tuesday' 13 13.5 14
'Wednesday' 13 13.5 14
'Thursday' 13 13.5 14
'Friday' 13 13.5 14;

param trainingStart :=
1 13
2 11
3 13;

param trainingFinish :=
1 15
2 13
3 15;

param trainingDay :=
1 'Monday'
2 'Wednesday'
3 'Wednesday';

end;
