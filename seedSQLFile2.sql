 /* the end of the main queryies of database*/



 /*tested*/

insert into [admin] (userName, passwordHash, fullName)
values ('admin1', 'hash_admin', 'Admin One');

insert into Users (fullName, email, passwordHash)
values ('Youssef Ibrahim', 'youssef@test.com', 'hash_user');

insert into FitnessProfile
(userId, age, gender, height_Cm, current_Weight_Kg, activity_Level, experience_Level, goal, available_Days)
select userId, 22, 'Male', 178, 82.5, 'Light', 'Intermediate', 'Weight Loss', 4
from Users where email = 'youssef@test.com';

insert into Nutrition_Target (userId, bmrKcal, tdeeKcal, calorieTarget, protein_G, fat_G, carb_G)
select userId, 1833, 2520, 2020, 149, 56, 230
from Users where email = 'youssef@test.com';

insert into Allergen (A_name) values ('Peanuts');

insert into Food (f_name, kcalPer100g, proteinPer100g, carbsPer100g, fatPer100g, servingGrams) values
('Oats', 389, 16.9, 66.3, 6.9, 80),
('Chicken Breast', 165, 31, 0, 3.6, 180),
('Rice', 130, 2.7, 28.2, 0.3, 150),
('Milk', 42, 3.4, 5, 1, 200),
('Peanut Butter', 588, 25, 20, 50, 30);

insert into Exercise (e_name, e_description, muscleGroup, category, equipment) values
('Bench Press', 'Barbell bench press', 'CHEST', 'STRENGTH', 'Barbell'),
('Squat', 'Back squat', 'LEGS', 'STRENGTH', 'Barbell'),
('Running', 'Treadmill run', 'FULL_BODY', 'CARDIO', 'Treadmill');


insert into [Plan] (pname, p_description, planType, createdByAdminId)
select 'Beginner Fat Loss 4-Day', 'Four day beginner strength plan', 'WORKOUT', adminID
from [admin] where userName = 'admin1';

insert into WorkoutPlan (planId, planType, experienceLevel, goal, trainingDays)
select planId, 'WORKOUT', 'Intermediate', 'Weight Loss', 4
from [Plan] where pname = 'Beginner Fat Loss 4-Day';

insert into WorkoutSession (planId, sessionNumber)
select planId, 1 from [Plan] where pname = 'Beginner Fat Loss 4-Day';

insert into WorkoutSession (planId, sessionNumber)
select planId, 2 from [Plan] where pname = 'Beginner Fat Loss 4-Day';

insert into ExerciseEntry (sessionId, exerciseId, exerciseOrder, sets, reps, restSeconds)
select s.sessionId, e.exerciseId, 1, 4, 8, 90
from WorkoutSession s
join [Plan] p on p.planId = s.planId
join Exercise e on e.e_name = 'Bench Press'
where p.pname = 'Beginner Fat Loss 4-Day' and s.sessionNumber = 1;

insert into ExerciseEntry (sessionId, exerciseId, exerciseOrder, sets, reps, restSeconds)
select s.sessionId, e.exerciseId, 2, 3, 12, 60
from WorkoutSession s
join [Plan] p on p.planId = s.planId
join Exercise e on e.e_name = 'Squat'
where p.pname = 'Beginner Fat Loss 4-Day' and s.sessionNumber = 1;

insert into [Plan] (pname, p_description, planType, createdByAdminId)
select 'Cut 2020 kcal', 'Nutrition plan for fat loss', 'NUTRITION', adminID
from [admin] where userName = 'admin1';

insert into NutritionPlan (planId, planType, goal, dailyCalories, proteinG, fatG, carbG, mealsPerDay)
select planId, 'NUTRITION', 'Weight Loss', 2020, 149, 56, 230, 3
from [Plan] where pname = 'Cut 2020 kcal';

insert into Meal (planId, mealNumber, mealName)
select planId, 1, 'Breakfast' from [Plan] where pname = 'Cut 2020 kcal';

insert into Meal (planId, mealNumber, mealName)
select planId, 2, 'Lunch' from [Plan] where pname = 'Cut 2020 kcal';

insert into MealItem (mealId, foodId, quantityGrams)
select m.mealId, f.foodId, 80
from Meal m join [Plan] p on p.planId = m.planId join Food f on f.f_name = 'Oats'
where p.pname = 'Cut 2020 kcal' and m.mealNumber = 1;

insert into MealItem (mealId, foodId, quantityGrams)
select m.mealId, f.foodId, 200
from Meal m join [Plan] p on p.planId = m.planId join Food f on f.f_name = 'Milk'
where p.pname = 'Cut 2020 kcal' and m.mealNumber = 1;

insert into PlanAssignment (userId, planId, planType, Pstatus, activationDate, endDate)
select u.userId, p.planId, p.planType, 'ACTIVE', cast(getdate() as date), null
from Users u join [Plan] p on p.pname = 'Beginner Fat Loss 4-Day'
where u.email = 'youssef@test.com';

insert into PlanAssignment (userId, planId, planType, Pstatus, activationDate, endDate)
select u.userId, p.planId, p.planType, 'ACTIVE', cast(getdate() as date), null
from Users u join [Plan] p on p.pname = 'Cut 2020 kcal'
where u.email = 'youssef@test.com';