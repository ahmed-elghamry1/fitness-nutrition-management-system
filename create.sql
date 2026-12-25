create database project_db_test;

use project_db_test;


create table Users 
(
	userId int identity (1,1) primary key,
	fullName nvarchar(100) not null ,
	email nvarchar(255) not null,
	passwordHash nvarchar (255) not null ,
	isactive bit not null default 1 ,
	createdAt datetime2 not null default sysdatetime(),

	constraint UQ_Users_Email unique(email)

);

create table FitnessProfile
(
	userId int primary key,
	age smallint null,
	gender varchar(10) null,
	height_Cm decimal(5,2) null,
	current_Weight_Kg decimal(5,2) null,
	activity_Level varchar(20) null,
	experience_Level varchar (15) null,
	goal varchar(30) null,
	available_Days tinyint null,
	updatedAt datetime2 not null default sysdatetime(),

	constraint FK_FP_Users
	foreign key(userId)
	references users(userId) on delete cascade ,

	constraint CK_FP_Gender 
	check (gender in ('Male' , 'Female')),

	constraint CK_FP_Activity
	check(activity_Level in ('Sedentary','Light','Moderate','VeryActive')),

	constraint CK_FP_Goal
	check (goal in ('Weight Loss','Muscle Gain','Body Recomposition' , 'General Fitness')),

	constraint CK_FP_Experience
	check(experience_Level in ('Beginner','Intermediate','Advanced')),

	constraint CK_FP_Age
	check(age between 13 and 65),
	
	constraint CK_FP_Height
	check(height_Cm > 0 ),

	constraint CK_FP_Weight
	check(current_Weight_Kg > 0),

	constraint CK_FP_Days
	check( available_Days between 1 and 7)

);

create table Nutrition_Target
(
	userId int primary key,
	bmrKcal decimal (7,2) not null,
	tdeeKcal decimal(7,2) not null,
	calorieTarget decimal (7,2) not null,
	protein_G decimal (6,2) not null,
	fat_G decimal(6,2) not null,
	carb_G decimal(6,2) not null,
	computedAt datetime2 not null default sysdatetime(),

	constraint FK_NT_Users
	foreign key(userId)
	references users(userId) on delete cascade ,

	constraint CK_NT_Bmr
	check( bmrKcal > 0 ),

	constraint CK_NT_Tdee
	check( tdeeKcal > 0 ),

	constraint CK_NT_Calories
	check( calorieTarget > 0 ),

	constraint CK_NT_Protein
	check( protein_G >= 0 ),

	constraint CK_NT_Fat
	check(fat_G >=0 ),
	
	constraint CK_NT_Carb
	check( carb_G >= 0 )

);

create table [admin]
(
	adminID int identity(1,1) primary key,
	userName nvarchar(50) not null,
	passwordHash nvarchar(255) not null,
	fullName nvarchar (100) not null ,
	isactive bit not null default 1 ,
	createdAt datetime2 not null default sysdatetime(),

	constraint UQ_Admin_Username unique(userName),

	constraint CK_Admin_Username 
	check( len(userName) >= 3)
);

create table Allergen
(

	allergenId int identity (1,1) primary key,
	A_name nvarchar (50) not null,

	constraint UQ_Allergen_Aname unique(A_name)

);


create table Food 
(
	foodId int identity(1,1) primary key ,
	f_name nvarchar (100) not null,
	kcalPer100g decimal(6,2) not null,
	proteinPer100g decimal(5,2) not null , 
	carbsPer100g decimal (5,2)not null,
	fatPer100g decimal (5,2) not null ,
	servingGrams decimal(6,2) not null,

	constraint UQ_Food_f_name unique(f_name),

	constraint CK_Food_Nutrition
	check( kcalPer100g >=0 and proteinPer100g >=0 and carbsPer100g >=0 and fatPer100g >=0),

	constraint CK_Food_Serve
	check(servingGrams >0),

	constraint CK_Food_Name
	check (len(trim(f_name)) > 0)
);

create table Food_Allergen 
(
	/*composet primary key*/
	foodId int not null,
	allergenId int not null ,
	
	constraint PK_Food_Allergen
	primary key (foodId , allergenId),

	constraint FK_FA_Food
	foreign key (foodId)
	references Food (foodId) on delete cascade,

	constraint FK_FA_Allergen
	foreign key (allergenId)
	references Allergen (allergenId) on delete cascade

);

create table Exercise
(
	exerciseId int identity (1,1) primary key,
	e_name nvarchar(100) not null,
	e_description nvarchar(500) null,
	muscleGroup nvarchar(50) not null,
	category nvarchar (50) not null,
	equipment nvarchar(100) not  null,

	constraint UQ_Exercise_e_name unique(e_name),

	constraint CK_Exercise_Category
	check( category in ('STRENGTH','CARDIO','FLEXIBILITY')),

	constraint CK_CK_Exercise_muscleGroup
	check(muscleGroup in('CHEST','BACK','SHOULDERS','BICEPS','TRICEPS','LEGS','ABS','FULL_BODY'))
);


create table [Plan]
(
	planId int identity (1,1) primary key,
	pname nvarchar (100) not null ,
	p_description nvarchar(1000) not null,
	planType nvarchar (10) not null,
	isAvailable bit not null default 1 ,
	createdByAdminId int not null,
	createdAt datetime2 not null default sysdatetime(),

	constraint FK_Plan_admin
	foreign key (createdByAdminId)
	references [admin] (adminID) ,


	constraint UQ_Plan_Pname unique(pname),
	constraint UQ_Plan_idType unique(planId , planType),

	constraint CK_Plan_type 
	check(planType in ('WORKOUT','NUTRITION'))

);

create table PlanAssignment
(
	assignmentId int identity (1,1) primary key ,
	userId int not null,
	planId int not null,
	planType nvarchar(10) not null,
	Pstatus nvarchar(12) not null,
	activationDate date not null,
	endDate date null,

	constraint FK_PlanAssignment_Users
	foreign key ( userId)
	references Users (userId) on delete cascade,

	constraint FK_PlanAssignment_Plan
	foreign key (planId, planType)
	references [Plan](planId, planType),

	constraint CK_PlanAssignment_status
    check (Pstatus in ('ACTIVE','SUPERSEDED','ENDED')),

	constraint CK_PlanAssignment_endDate
    check ((Pstatus = 'ACTIVE' and endDate is null) or (Pstatus in ('SUPERSEDED','ENDED') and endDate is not null)),

	constraint CK_PlanAssignment_dates
    check (endDate is null or endDate >= activationDate)


);

create table WorkoutPlan
(
	planId int not null,
	planType nvarchar(10) not null,
	experienceLevel nvarchar(15) not null,
	goal nvarchar (30) not null , 
	trainingDays tinyint not null ,

	constraint PK_Plan_WorkoutPlan
	primary key (planId),

	constraint FK_WorkoutPlan_Plan
	foreign key (planId , planType)
	references [Plan] (planId , planType) on delete cascade,

	constraint CK_WorkoutPlan_type
	check(planType = 'WORKOUT'),
	
	constraint CK_WorkoutPlan_days 
	check(trainingDays between 1 and 7),

	constraint CK_WorkoutPlan_Experience
	check (experienceLevel in ('Beginner','Intermediate','Advanced')),

	constraint CK_WorkoutPlan_Goal
	check (goal in ('Weight Loss','Muscle Gain','Body Recomposition','General Fitness'))

);

create table WorkoutSession
(
	sessionId int identity (1,1) primary key,
	planId int not null,
	sessionNumber tinyint not null,

	constraint UQ_WorkoutSession_sessionNumber unique(sessionNumber , planId),

	constraint FK_WorkoutSession_Plan
	foreign key (planId)
	references WorkoutPlan (planId) on delete cascade,

	constraint CK_WorkoutSession_number 
	check (sessionNumber between 1 and 7)

);

create table ExerciseEntry
(
	entryId int identity (1,1) primary key,
	sessionId int not null,
	exerciseId int not null,
	exerciseOrder tinyint not null,
	sets tinyint not null,
	reps tinyint not null,
	restSeconds smallint not null,

	constraint UQ_ExerciseEntry_ExerciseOrder unique(exerciseOrder , sessionId),

	
	constraint FK_ExerciseEntry_WorkoutSession
	foreign key (sessionId)
	references  WorkoutSession (sessionId) on delete cascade,

	constraint FK_ExerciseEntry_Exercise
	foreign key (exerciseId)
	references Exercise (exerciseId),

	constraint CK_ExerciseEntry_order 
	check (exerciseOrder between 1 and 50),

	constraint CK_ExerciseEntry_sets 
	check (sets between 1 and 20),

	constraint CK_ExerciseEntry_reps 
	check (reps between 1 and 100),

	constraint CK_ExerciseEntry_rest 
	check (restSeconds between 0 and 600)

);

create table NutritionPlan
(
	planId int not null,
	planType nvarchar(10) not null,
	goal nvarchar(30) not null,
	dailyCalories decimal(7,2) not null,
	proteinG decimal (6,2) not null,
	fatG decimal(6,2) not null,
	carbG decimal (6,2) not null ,
	mealsPerDay tinyint not null,

	constraint FK_NutritionPlan_Plan
	foreign key (planId , planType)
	references  [Plan] ( planId , planType ) on delete cascade,

	constraint PK_NutritionPlan_Plan
	primary key (planId),

	constraint CK_NutritionPlan_proteinG
	check(proteinG >= 0 ),

	constraint CK_NutritionPlan_fatG
	check(fatG >= 0 ),

	constraint CK_NutritionPlan_carbG
	check(carbG >= 0 ),

	constraint CK_NutritionPlan_DailyCalories
	check(dailyCalories  > 0 ),

	constraint CK_NutritionPlan_mealsPerDay
	check(mealsPerDay between 1 and 7 ),

	constraint CK_NutritionPlan_Goal
	check (goal in ('Weight Loss','Muscle Gain','Body Recomposition' , 'General Fitness')),

	constraint CK_NutritionPlan_Type
	check (planType = 'NUTRITION')

);

create table Meal
(

	mealId int identity (1,1) primary key,
	planId int not null,
	mealNumber tinyint not null,
	mealName nvarchar (60) not null,

	constraint UQ_Meal_meal unique(planId, mealNumber),

	constraint FK_Meal_Plan
	foreign key (planId)
	references NutritionPlan (planId) on delete cascade

);

create table MealItem
(
	mealItemId int identity (1,1) primary key,
	mealId int not null,
	foodId int not null,
	quantityGrams decimal (7,2) not null,

	constraint UQ_Meal_Mealitem unique(mealId , foodId),

	constraint FK_MealItem_Meal
	foreign key (mealId)
	references Meal (mealId) on delete cascade,

	constraint FK_MealItem_Food
	foreign key (foodId)
	references Food (foodId ),

	constraint CK_MealItem_Quantity
	check (quantityGrams > 0)

);


create table WorkoutLog
(

	WorkoutLogId int identity(1,1) primary key,
	userId int not null,
	exerciseId int not null,
	performedOn datetime2 not null default sysdatetime(),
	actualWeightKg decimal(6,2) null,
	completedSets tinyint not null,
	completedReps tinyint not null,

	constraint FK_WorkoutLog_User
	foreign key (userId)
	references Users (userId),

	constraint FK_WorkoutLog_Exercise
	foreign key (exerciseId)
	references Exercise(exerciseId ),

	constraint CK_WorkoutLog_Weight
	check (actualWeightKg >= 0),

	constraint CK_WorkoutLog_Sets
	check (completedSets > 0),

	constraint CK_WorkoutLog_Reps
	check (completedReps > 0)

);

create table UserDislikeFood
(
	userId int not null,
	foodId int not null,

	constraint PK_UserDislikeFood_user_food
	primary key (userId, foodId),

	constraint FK_UserDislikeFood_userId
	foreign key (userId)
	references Users (userId) on delete cascade,

	constraint FK_UserDislikeFood_Food
	foreign key (foodID)
	references Food (foodId ) on delete cascade

);

create table ProfileEquipment
(
	userId int not null,
	equipment varchar (50) not null,

	constraint PK_ProfileEquipment_user
	primary key (userId , equipment ),

	constraint FK_ProfileEquipment_user
	foreign key (userId)
	references Users (userId ) on delete cascade


);

create table WeightRecord
(
	weightRecordId int identity (1,1) primary key,
	userId int not null,
	weightKg decimal(5,2) not null,
	recordedOn datetime2 not null default sysdatetime(),

	constraint FK_WeightRecord_user
	foreign key(userId)
	references Users(userId),

   constraint  CK_WeightRecord_weight
   check(weightKg > 0 ) 
)


create table UserAllergen 
(

	userId int not null,
	allergenId int not null,

	constraint PK_UserAllergen_user
	primary key (userId , allergenId),

	constraint FK_UserAllergen_user
	foreign key (userId)
	references Users (userId ) on delete cascade , 

	constraint FK_UserAllergen_allergen
	foreign key (allergenId )
	references Allergen (allergenId ) on delete cascade

);


create unique index
UX_PlanAssignment_Active on PlanAssignment(userId , planType )
where Pstatus = 'ACTIVE';
 