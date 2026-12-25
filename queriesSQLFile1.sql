use project_db;

select pa.planType , p.pname,
pa.activationdate from PlanAssignment pa join [Plan] p on pa.planId =p.planId where pa.userId =1
and pa.Pstatus = 'ACTIVE';

select count(*) as assignments from PlanAssignment;
select planId,planType,pname from [Plan];


select p.pname, wp.experienceLevel, wp.goal, wp.trainingDays
from [Plan] p
join WorkoutPlan wp on wp.planId = p.planId
where p.isAvailable = 1
  and wp.goal = (select goal from FitnessProfile where userId = 1)
  and wp.experienceLevel = (select experience_Level from FitnessProfile where userId = 1);

select p.pname, np.goal, np.dailyCalories
from [Plan] p
join NutritionPlan np on np.planId = p.planId
where p.isAvailable = 1
  and np.goal = (select goal from FitnessProfile where userId = 1);

  select m.mealNumber, m.mealName ,sum(mi.quantityGrams / 100.0* f.KcalPer100g) as meealKval from Meal m
  join MealItem mi on mi.mealId = m.mealId 
  join Food f on f.foodId = mi.foodId
  join [Plan] p on p.planId = m.planId where p.pname = 'Cut 2020 Kcal' 
  group by m.mealNumber , m.mealName 
  order by m.mealNumber;


 select p.pname, pa.planType, pa.Pstatus, pa.activationDate, pa.endDate
 from PlanAssignment pa
 join [Plan] p on p.planId = pa.planId
 where pa.userId = 1
 order by pa.activationDate desc;

 begin transaction;

update PlanAssignment
set Pstatus = 'SUPERSEDED', endDate = cast(getdate() as date)
where userId = 1 and planType = 'WORKOUT' and Pstatus = 'ACTIVE';

insert into PlanAssignment (userId, planId, planType, Pstatus, activationDate, endDate)
values (1, 1, 'WORKOUT', 'ACTIVE', cast(getdate() as date), null);

commit;


select distinct p.pname
from [Plan] p
join NutritionPlan np on np.planId = p.planId
join Meal m on m.planId = np.planId
join MealItem mi on mi.mealId = m.mealId
join Food_Allergen fa on fa.foodId = mi.foodId
join UserAllergen ua on ua.allergenId = fa.allergenId
where ua.userId = 1;

select distinct p.pname
from [Plan] p
join NutritionPlan np on np.planId = p.planId
join Meal m on m.planId = np.planId
join MealItem mi on mi.mealId = m.mealId
where not exists (
    select 1 from UserDislikeFood d
    where d.userId = 1 and d.foodId = mi.foodId
);

select recordedOn, weightKg
from WeightRecord
where userId = 1
order by recordedOn;

select e.muscleGroup,
       sum(wl.actualWeightKg * wl.completedSets * wl.completedReps) as volume
from WorkoutLog wl
join Exercise e on e.exerciseId = wl.exerciseId
where wl.userId = 1
group by e.muscleGroup;

select foodId as id, f_name as name from Food where f_name like 'Ch%'
union all
select exerciseId, e_name from Exercise where e_name like 'Ch%';

select top 10 pa.assignmentId, p.pname, pa.planType, pa.Pstatus, pa.activationDate
from PlanAssignment pa
join [Plan] p on p.planId = pa.planId
order by pa.activationDate desc, pa.assignmentId desc;

insert into WeightRecord (userId, weightKg, recordedOn)
values (1, 82.5, '2026-12-01'), (1, 81.2, '2026-12-08');

insert into WorkoutLog (userId, exerciseId, performedOn, actualWeightKg, completedSets, completedReps)
select 1, exerciseId, '2026-12-10', 60, 4, 8
from Exercise where e_name = 'Bench Press';

select count (*) as users from dbo.users;
select top 5 userId , email from dbo.Users;