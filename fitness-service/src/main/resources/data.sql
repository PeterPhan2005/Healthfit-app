-- ============================================================
-- EXERCISE SEED DATA - Basic exercises for testing
-- ============================================================

-- Clear existing data
DELETE FROM exercises;

-- Reset sequence
ALTER SEQUENCE exercises_id_seq RESTART WITH 1;

-- ============================================================
-- CHEST EXERCISES (6 exercises: ID 1-6)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level, 
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(1, 'Push-ups', 'push-ups', 'CHEST', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","WRIST"]', 3, 8, 15, NULL, 60, 0.5, 'Classic bodyweight chest exercise', NOW(), NOW()),
(2, 'Dumbbell Bench Press', 'dumbbell bench press', 'CHEST', 'COMPOUND', '["DUMBBELL","BENCH"]', 'BEGINNER', '["SHOULDER"]', 3, 8, 12, 20.0, 90, 0.8, 'Build chest with dumbbells', NOW(), NOW()),
(3, 'Barbell Bench Press', 'barbell bench press', 'CHEST', 'COMPOUND', '["BARBELL","BENCH"]', 'INTERMEDIATE', '["SHOULDER"]', 4, 6, 10, 60.0, 120, 1.0, 'King of chest exercises', NOW(), NOW()),
(4, 'Incline Barbell Press', 'incline barbell press', 'CHEST', 'COMPOUND', '["BARBELL","BENCH"]', 'INTERMEDIATE', '["SHOULDER"]', 4, 6, 10, 50.0, 120, 1.0, 'Target upper chest', NOW(), NOW()),
(5, 'Dumbbell Flyes', 'dumbbell flyes', 'CHEST', 'ISOLATION', '["DUMBBELL","BENCH"]', 'BEGINNER', '["SHOULDER"]', 3, 10, 15, 12.0, 60, 0.5, 'Isolate chest muscles', NOW(), NOW()),
(6, 'Cable Crossover', 'cable crossover', 'CHEST', 'ISOLATION', '["CABLE_MACHINE"]', 'BEGINNER', '["SHOULDER"]', 3, 12, 15, 15.0, 60, 0.4, 'Constant tension on chest', NOW(), NOW());

-- ============================================================
-- BACK EXERCISES (6 exercises: ID 7-12)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(7, 'Pull-ups', 'pull-ups', 'BACK', 'COMPOUND', '["PULL_UP_BAR"]', 'BEGINNER', '["SHOULDER","ELBOW"]', 3, 5, 10, NULL, 90, 0.8, 'Classic back builder', NOW(), NOW()),
(8, 'Dumbbell Rows', 'dumbbell rows', 'BACK', 'COMPOUND', '["DUMBBELL","BENCH"]', 'BEGINNER', '["LOWER_BACK"]', 3, 8, 12, 20.0, 90, 0.7, 'Unilateral back work', NOW(), NOW()),
(9, 'Barbell Rows', 'barbell rows', 'BACK', 'COMPOUND', '["BARBELL"]', 'INTERMEDIATE', '["LOWER_BACK"]', 4, 6, 10, 60.0, 120, 1.0, 'Mass builder for back', NOW(), NOW()),
(10, 'Deadlifts', 'deadlifts', 'BACK', 'COMPOUND', '["BARBELL"]', 'ADVANCED', '["LOWER_BACK"]', 4, 3, 6, 100.0, 180, 1.5, 'King of all exercises', NOW(), NOW()),
(11, 'Lat Pulldown', 'lat pulldown', 'BACK', 'ISOLATION', '["CABLE_MACHINE"]', 'BEGINNER', '["SHOULDER"]', 3, 10, 15, 40.0, 60, 0.5, 'Lat isolation exercise', NOW(), NOW()),
(12, 'Seated Cable Rows', 'seated cable rows', 'BACK', 'ISOLATION', '["CABLE_MACHINE"]', 'BEGINNER', '["LOWER_BACK"]', 3, 10, 15, 40.0, 60, 0.6, 'Mid-back focus', NOW(), NOW());

-- ============================================================
-- LEGS EXERCISES (6 exercises: ID 13-18)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(13, 'Bodyweight Squats', 'bodyweight squats', 'LEGS', 'COMPOUND', '[]', 'BEGINNER', '["KNEE"]', 3, 10, 20, NULL, 60, 0.5, 'Basic squat movement', NOW(), NOW()),
(14, 'Goblet Squats', 'goblet squats', 'LEGS', 'COMPOUND', '["DUMBBELL"]', 'BEGINNER', '["KNEE","LOWER_BACK"]', 3, 8, 15, 16.0, 90, 0.8, 'Beginner-friendly squat', NOW(), NOW()),
(15, 'Barbell Squats', 'barbell squats', 'LEGS', 'COMPOUND', '["BARBELL","SQUAT_RACK"]', 'INTERMEDIATE', '["KNEE","LOWER_BACK"]', 4, 6, 10, 80.0, 120, 1.2, 'King of leg exercises', NOW(), NOW()),
(16, 'Leg Press', 'leg press', 'LEGS', 'COMPOUND', '["MACHINE"]', 'INTERMEDIATE', '["KNEE"]', 4, 8, 12, 100.0, 90, 1.0, 'Machine leg builder', NOW(), NOW()),
(17, 'Leg Extensions', 'leg extensions', 'LEGS', 'ISOLATION', '["MACHINE"]', 'BEGINNER', '["KNEE"]', 3, 12, 15, 30.0, 60, 0.4, 'Quad isolation', NOW(), NOW()),
(18, 'Leg Curls', 'leg curls', 'LEGS', 'ISOLATION', '["MACHINE"]', 'BEGINNER', '["KNEE"]', 3, 12, 15, 30.0, 60, 0.4, 'Hamstring isolation', NOW(), NOW());

-- ============================================================
-- SHOULDERS EXERCISES (5 exercises: ID 19-23)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(19, 'Dumbbell Shoulder Press', 'dumbbell shoulder press', 'SHOULDERS', 'COMPOUND', '["DUMBBELL"]', 'BEGINNER', '["SHOULDER"]', 3, 8, 12, 12.0, 90, 0.7, 'Build shoulder mass', NOW(), NOW()),
(20, 'Pike Push-ups', 'pike push-ups', 'SHOULDERS', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","WRIST"]', 3, 8, 15, NULL, 60, 0.5, 'Bodyweight shoulder press', NOW(), NOW()),
(21, 'Barbell Overhead Press', 'barbell overhead press', 'SHOULDERS', 'COMPOUND', '["BARBELL"]', 'INTERMEDIATE', '["SHOULDER","LOWER_BACK"]', 4, 6, 10, 40.0, 120, 1.0, 'King of shoulder exercises', NOW(), NOW()),
(22, 'Lateral Raises', 'lateral raises', 'SHOULDERS', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["SHOULDER"]', 3, 12, 15, 8.0, 60, 0.3, 'Side delt isolation', NOW(), NOW()),
(23, 'Front Raises', 'front raises', 'SHOULDERS', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["SHOULDER"]', 3, 12, 15, 8.0, 60, 0.3, 'Front delt isolation', NOW(), NOW());

-- ============================================================
-- ARMS EXERCISES (5 exercises: ID 24-28)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(24, 'Close Grip Push-ups', 'close grip push-ups', 'ARMS', 'COMPOUND', '[]', 'BEGINNER', '["ELBOW","WRIST"]', 3, 8, 15, NULL, 60, 0.5, 'Tricep-focused push-ups', NOW(), NOW()),
(25, 'Dips', 'dips', 'ARMS', 'COMPOUND', '["PARALLEL_BARS"]', 'BEGINNER', '["SHOULDER","ELBOW"]', 3, 6, 12, NULL, 90, 0.8, 'Tricep mass builder', NOW(), NOW()),
(26, 'Barbell Curls', 'barbell curls', 'ARMS', 'COMPOUND', '["BARBELL"]', 'INTERMEDIATE', '["ELBOW"]', 3, 8, 12, 20.0, 60, 0.6, 'Classic bicep exercise', NOW(), NOW()),
(27, 'Dumbbell Curls', 'dumbbell curls', 'ARMS', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["ELBOW"]', 3, 10, 15, 10.0, 60, 0.4, 'Basic bicep curl', NOW(), NOW()),
(28, 'Tricep Pushdowns', 'tricep pushdowns', 'ARMS', 'ISOLATION', '["CABLE_MACHINE"]', 'BEGINNER', '["ELBOW"]', 3, 12, 15, 20.0, 60, 0.4, 'Cable tricep isolation', NOW(), NOW());

-- ============================================================
-- ABS EXERCISES (5 exercises: ID 29-33)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(29, 'Crunches', 'crunches', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK","NECK"]', 3, 15, 25, NULL, 45, 0.3, 'Basic ab exercise', NOW(), NOW()),
(30, 'Plank', 'plank', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 30, 60, NULL, 60, 0.2, 'Core stability hold', NOW(), NOW()),
(31, 'Mountain Climbers', 'mountain climbers', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 15, 30, NULL, 45, 0.5, 'Dynamic core exercise', NOW(), NOW()),
(32, 'Leg Raises', 'leg raises', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 10, 20, NULL, 45, 0.4, 'Lower ab isolation', NOW(), NOW()),
(33, 'Russian Twists', 'russian twists', 'ABS', 'ISOLATION', '[]', 'INTERMEDIATE', '["LOWER_BACK"]', 3, 20, 40, NULL, 45, 0.3, 'Oblique focus', NOW(), NOW());

-- ============================================================
-- GLUTES EXERCISES (3 exercises: ID 34-36)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(34, 'Glute Bridges', 'glute bridges', 'GLUTES', 'COMPOUND', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 12, 20, NULL, 60, 0.5, 'Basic glute activation', NOW(), NOW()),
(35, 'Hip Thrusts', 'hip thrusts', 'GLUTES', 'COMPOUND', '["BARBELL","BENCH"]', 'INTERMEDIATE', '["LOWER_BACK"]', 4, 8, 12, 60.0, 90, 0.9, 'Glute mass builder', NOW(), NOW()),
(36, 'Cable Kickbacks', 'cable kickbacks', 'GLUTES', 'ISOLATION', '["CABLE_MACHINE"]', 'BEGINNER', '["LOWER_BACK"]', 3, 12, 15, 15.0, 60, 0.4, 'Glute isolation', NOW(), NOW());

-- ============================================================
-- CARDIO EXERCISES (4 exercises: ID 37-40)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_duration_minutes, recommended_distance_km, recommended_pace, 
    calories_per_minute, description, created_at, updated_at) VALUES
(37, 'Running', 'running', 'CARDIO', 'CARDIO', '[]', 'BEGINNER', '[]', 20, 3.0, 'moderate', 10.0, 'Outdoor or treadmill running', NOW(), NOW()),
(38, 'Cycling', 'cycling', 'CARDIO', 'CARDIO', '["BIKE"]', 'BEGINNER', '["KNEE"]', 30, 10.0, 'moderate', 8.0, 'Stationary or outdoor cycling', NOW(), NOW()),
(39, 'Jump Rope', 'jump rope', 'CARDIO', 'CARDIO', '["JUMP_ROPE"]', 'INTERMEDIATE', '["KNEE","ANKLE"]', 15, NULL, 'high intensity', 12.0, 'High intensity cardio', NOW(), NOW());

-- ============================================================
-- FULL BODY / PLYOMETRIC (1 exercise: ID 40)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(40, 'Burpees', 'burpees', 'FULL_BODY', 'PLYOMETRIC', '[]', 'INTERMEDIATE', '["KNEE","WRIST"]', 3, 10, 20, NULL, 60, 0.8, 'Full body explosive exercise', NOW(), NOW());

-- Update sequence to next value
SELECT setval('exercises_id_seq', 40, true);

-- ============================================================
-- ADDITIONAL CHEST EXERCISES (10 more: ID 41-50)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(41, 'Wide Push-ups', 'wide push-ups', 'CHEST', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","WRIST"]', 3, 8, 15, NULL, 60, 0.5, 'Wide grip push-ups for outer chest', NOW(), NOW()),
(42, 'Diamond Push-ups', 'diamond push-ups', 'CHEST', 'COMPOUND', '[]', 'INTERMEDIATE', '["ELBOW","WRIST"]', 3, 6, 12, NULL, 60, 0.6, 'Close grip for triceps and inner chest', NOW(), NOW()),
(43, 'Decline Push-ups', 'decline push-ups', 'CHEST', 'COMPOUND', '[]', 'INTERMEDIATE', '["SHOULDER","WRIST"]', 3, 8, 15, NULL, 60, 0.6, 'Feet elevated push-ups', NOW(), NOW()),
(44, 'Archer Push-ups', 'archer push-ups', 'CHEST', 'COMPOUND', '[]', 'ADVANCED', '["SHOULDER","WRIST"]', 3, 5, 10, NULL, 90, 0.8, 'Unilateral push-up variation', NOW(), NOW()),
(45, 'Incline Dumbbell Press', 'incline dumbbell press', 'CHEST', 'COMPOUND', '["DUMBBELL","BENCH"]', 'INTERMEDIATE', '["SHOULDER"]', 4, 8, 12, 25.0, 90, 0.9, 'Upper chest focus with dumbbells', NOW(), NOW()),
(46, 'Decline Barbell Press', 'decline barbell press', 'CHEST', 'COMPOUND', '["BARBELL","BENCH"]', 'ADVANCED', '["SHOULDER"]', 4, 6, 10, 70.0, 120, 1.1, 'Lower chest emphasis', NOW(), NOW()),
(47, 'Chest Dips', 'chest dips', 'CHEST', 'COMPOUND', '["PARALLEL_BARS"]', 'INTERMEDIATE', '["SHOULDER","ELBOW"]', 3, 6, 12, NULL, 90, 0.8, 'Lean forward for chest focus', NOW(), NOW()),
(48, 'Incline Cable Flyes', 'incline cable flyes', 'CHEST', 'ISOLATION', '["CABLE_MACHINE"]', 'INTERMEDIATE', '["SHOULDER"]', 3, 12, 15, 10.0, 60, 0.4, 'Upper chest isolation', NOW(), NOW()),
(49, 'Pec Deck Machine', 'pec deck machine', 'CHEST', 'ISOLATION', '["MACHINE"]', 'BEGINNER', '["SHOULDER"]', 3, 12, 15, 35.0, 60, 0.4, 'Machine chest fly', NOW(), NOW()),
(50, 'Svend Press', 'svend press', 'CHEST', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["SHOULDER"]', 3, 15, 20, 5.0, 45, 0.3, 'Squeeze press for inner chest', NOW(), NOW());

-- ============================================================
-- ADDITIONAL BACK EXERCISES (10 more: ID 51-60)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(51, 'Inverted Rows', 'inverted rows', 'BACK', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER"]', 3, 8, 15, NULL, 60, 0.6, 'Bodyweight horizontal pull', NOW(), NOW()),
(52, 'Superman Holds', 'superman holds', 'BACK', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 20, 30, NULL, 45, 0.3, 'Lower back strengthening', NOW(), NOW()),
(53, 'Chin-ups', 'chin-ups', 'BACK', 'COMPOUND', '["PULL_UP_BAR"]', 'INTERMEDIATE', '["SHOULDER","ELBOW"]', 3, 5, 10, NULL, 90, 0.8, 'Underhand grip pull-up', NOW(), NOW()),
(54, 'Wide Grip Pull-ups', 'wide grip pull-ups', 'BACK', 'COMPOUND', '["PULL_UP_BAR"]', 'ADVANCED', '["SHOULDER"]', 3, 4, 8, NULL, 120, 0.9, 'Lat width builder', NOW(), NOW()),
(55, 'T-Bar Rows', 'tbar rows', 'BACK', 'COMPOUND', '["BARBELL"]', 'INTERMEDIATE', '["LOWER_BACK"]', 4, 8, 12, 50.0, 90, 0.9, 'Thick back developer', NOW(), NOW()),
(56, 'Single Arm Dumbbell Row', 'single arm dumbbell row', 'BACK', 'COMPOUND', '["DUMBBELL","BENCH"]', 'BEGINNER', '["LOWER_BACK"]', 3, 10, 15, 15.0, 60, 0.6, 'Unilateral back work', NOW(), NOW()),
(57, 'Face Pulls', 'face pulls', 'BACK', 'ISOLATION', '["CABLE_MACHINE"]', 'BEGINNER', '[]', 3, 15, 20, 15.0, 45, 0.3, 'Rear delt and upper back', NOW(), NOW()),
(58, 'Straight Arm Pulldown', 'straight arm pulldown', 'BACK', 'ISOLATION', '["CABLE_MACHINE"]', 'INTERMEDIATE', '["SHOULDER"]', 3, 12, 15, 25.0, 60, 0.5, 'Lat isolation', NOW(), NOW()),
(59, 'Hyperextensions', 'hyperextensions', 'BACK', 'ISOLATION', '["MACHINE"]', 'BEGINNER', '["LOWER_BACK"]', 3, 12, 20, NULL, 60, 0.4, 'Lower back and glutes', NOW(), NOW()),
(60, 'Rack Pulls', 'rack pulls', 'BACK', 'COMPOUND', '["BARBELL"]', 'ADVANCED', '["LOWER_BACK"]', 4, 4, 8, 120.0, 180, 1.4, 'Partial deadlift for upper back', NOW(), NOW());

-- ============================================================
-- ADDITIONAL LEGS EXERCISES (10 more: ID 61-70)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(61, 'Lunges', 'lunges', 'LEGS', 'COMPOUND', '[]', 'BEGINNER', '["KNEE"]', 3, 10, 15, NULL, 60, 0.6, 'Walking or stationary lunges', NOW(), NOW()),
(62, 'Jump Squats', 'jump squats', 'LEGS', 'PLYOMETRIC', '[]', 'INTERMEDIATE', '["KNEE","ANKLE"]', 3, 8, 15, NULL, 90, 0.8, 'Explosive leg power', NOW(), NOW()),
(63, 'Bulgarian Split Squats', 'bulgarian split squats', 'LEGS', 'COMPOUND', '[]', 'INTERMEDIATE', '["KNEE"]', 3, 8, 12, NULL, 90, 0.7, 'Single leg squat variation', NOW(), NOW()),
(64, 'Pistol Squats', 'pistol squats', 'LEGS', 'COMPOUND', '[]', 'ADVANCED', '["KNEE"]', 3, 3, 8, NULL, 120, 0.9, 'Single leg squat', NOW(), NOW()),
(65, 'Front Squats', 'front squats', 'LEGS', 'COMPOUND', '["BARBELL","SQUAT_RACK"]', 'ADVANCED', '["KNEE","LOWER_BACK"]', 4, 5, 8, 70.0, 120, 1.3, 'Quad-focused squat', NOW(), NOW()),
(66, 'Romanian Deadlifts', 'romanian deadlifts', 'LEGS', 'COMPOUND', '["BARBELL"]', 'INTERMEDIATE', '["LOWER_BACK"]', 4, 8, 12, 60.0, 90, 1.0, 'Hamstring and glute focus', NOW(), NOW()),
(67, 'Walking Lunges', 'walking lunges', 'LEGS', 'COMPOUND', '["DUMBBELL"]', 'BEGINNER', '["KNEE"]', 3, 10, 15, 10.0, 60, 0.7, 'Dynamic lunge variation', NOW(), NOW()),
(68, 'Box Jumps', 'box jumps', 'LEGS', 'PLYOMETRIC', '[]', 'INTERMEDIATE', '["KNEE","ANKLE"]', 3, 8, 12, NULL, 90, 0.7, 'Explosive jumping exercise', NOW(), NOW()),
(69, 'Sissy Squats', 'sissy squats', 'LEGS', 'ISOLATION', '[]', 'ADVANCED', '["KNEE"]', 3, 8, 12, NULL, 60, 0.6, 'Quad isolation and stretch', NOW(), NOW()),
(70, 'Calf Raises', 'calf raises', 'LEGS', 'ISOLATION', '[]', 'BEGINNER', '["ANKLE"]', 3, 15, 25, NULL, 45, 0.3, 'Standing calf raises', NOW(), NOW());

-- ============================================================
-- ADDITIONAL SHOULDERS EXERCISES (10 more: ID 71-80)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(71, 'Handstand Push-ups', 'handstand push-ups', 'SHOULDERS', 'COMPOUND', '[]', 'ADVANCED', '["SHOULDER","WRIST"]', 3, 3, 8, NULL, 120, 1.0, 'Advanced bodyweight shoulder press', NOW(), NOW()),
(72, 'Pike Push-ups Advanced', 'pike push-ups advanced', 'SHOULDERS', 'COMPOUND', '[]', 'INTERMEDIATE', '["SHOULDER","WRIST"]', 3, 8, 15, NULL, 60, 0.6, 'Elevated pike push-ups', NOW(), NOW()),
(73, 'Arnold Press', 'arnold press', 'SHOULDERS', 'COMPOUND', '["DUMBBELL"]', 'INTERMEDIATE', '["SHOULDER"]', 3, 8, 12, 15.0, 90, 0.7, 'Rotating shoulder press', NOW(), NOW()),
(74, 'Military Press', 'military press', 'SHOULDERS', 'COMPOUND', '["BARBELL"]', 'ADVANCED', '["SHOULDER","LOWER_BACK"]', 4, 5, 8, 50.0, 120, 1.1, 'Strict overhead press', NOW(), NOW()),
(75, 'Seated Dumbbell Press', 'seated dumbbell press', 'SHOULDERS', 'COMPOUND', '["DUMBBELL","BENCH"]', 'BEGINNER', '["SHOULDER"]', 3, 8, 12, 12.0, 90, 0.7, 'Seated shoulder press', NOW(), NOW()),
(76, 'Rear Delt Flyes', 'rear delt flyes', 'SHOULDERS', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["SHOULDER"]', 3, 12, 15, 6.0, 60, 0.3, 'Rear deltoid isolation', NOW(), NOW()),
(77, 'Cable Lateral Raises', 'cable lateral raises', 'SHOULDERS', 'ISOLATION', '["CABLE_MACHINE"]', 'INTERMEDIATE', '["SHOULDER"]', 3, 12, 15, 8.0, 60, 0.4, 'Constant tension laterals', NOW(), NOW()),
(78, 'Upright Rows', 'upright rows', 'SHOULDERS', 'COMPOUND', '["BARBELL"]', 'INTERMEDIATE', '["SHOULDER"]', 3, 10, 12, 30.0, 60, 0.6, 'Trap and shoulder builder', NOW(), NOW()),
(79, 'Landmine Press', 'landmine press', 'SHOULDERS', 'COMPOUND', '["BARBELL"]', 'INTERMEDIATE', '["SHOULDER"]', 3, 8, 12, 25.0, 90, 0.8, 'Shoulder-friendly press', NOW(), NOW()),
(80, 'Y-Raises', 'yraises', 'SHOULDERS', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["SHOULDER"]', 3, 12, 20, 4.0, 45, 0.3, 'Upper trap and rear delt', NOW(), NOW());

-- ============================================================
-- ADDITIONAL ARMS EXERCISES (10 more: ID 81-90)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(81, 'Tricep Dips', 'tricep dips', 'ARMS', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","ELBOW"]', 3, 8, 15, NULL, 60, 0.6, 'Bodyweight tricep exercise', NOW(), NOW()),
(82, 'Bench Dips', 'bench dips', 'ARMS', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","ELBOW"]', 3, 10, 20, NULL, 60, 0.5, 'Tricep dips on bench', NOW(), NOW()),
(83, 'EZ Bar Curls', 'ez bar curls', 'ARMS', 'COMPOUND', '["BARBELL"]', 'INTERMEDIATE', '["ELBOW"]', 3, 8, 12, 25.0, 60, 0.6, 'Bicep mass builder', NOW(), NOW()),
(84, 'Hammer Curls', 'hammer curls', 'ARMS', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["ELBOW"]', 3, 10, 15, 12.0, 60, 0.4, 'Brachialis focus', NOW(), NOW()),
(85, 'Concentration Curls', 'concentration curls', 'ARMS', 'ISOLATION', '["DUMBBELL"]', 'INTERMEDIATE', '["ELBOW"]', 3, 10, 12, 10.0, 60, 0.5, 'Peak bicep contraction', NOW(), NOW()),
(86, 'Overhead Tricep Extension', 'overhead tricep extension', 'ARMS', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["ELBOW","SHOULDER"]', 3, 10, 15, 12.0, 60, 0.5, 'Long head tricep focus', NOW(), NOW()),
(87, 'Skull Crushers', 'skull crushers', 'ARMS', 'ISOLATION', '["BARBELL","BENCH"]', 'INTERMEDIATE', '["ELBOW"]', 3, 10, 12, 20.0, 60, 0.5, 'Lying tricep extension', NOW(), NOW()),
(88, 'Cable Curls', 'cable curls', 'ARMS', 'ISOLATION', '["CABLE_MACHINE"]', 'INTERMEDIATE', '["ELBOW"]', 3, 12, 15, 20.0, 60, 0.4, 'Constant tension curls', NOW(), NOW()),
(89, 'Preacher Curls', 'preacher curls', 'ARMS', 'ISOLATION', '["BARBELL","BENCH"]', 'INTERMEDIATE', '["ELBOW"]', 3, 10, 12, 20.0, 60, 0.5, 'Strict bicep curl', NOW(), NOW()),
(90, 'Kickbacks', 'kickbacks', 'ARMS', 'ISOLATION', '["DUMBBELL"]', 'BEGINNER', '["ELBOW"]', 3, 12, 15, 6.0, 60, 0.3, 'Tricep isolation', NOW(), NOW());

-- ============================================================
-- ADDITIONAL ABS EXERCISES (10 more: ID 91-100)
-- ============================================================
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(91, 'Bicycle Crunches', 'bicycle crunches', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK","NECK"]', 3, 20, 30, NULL, 45, 0.4, 'Oblique activation', NOW(), NOW()),
(92, 'Side Plank', 'side plank', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '[]', 3, 30, 60, NULL, 60, 0.3, 'Oblique stability', NOW(), NOW()),
(93, 'Hanging Leg Raises', 'hanging leg raises', 'ABS', 'ISOLATION', '["PULL_UP_BAR"]', 'ADVANCED', '["LOWER_BACK"]', 3, 8, 15, NULL, 90, 0.7, 'Lower ab focus', NOW(), NOW()),
(94, 'Ab Wheel Rollouts', 'ab wheel rollouts', 'ABS', 'ISOLATION', '[]', 'ADVANCED', '["LOWER_BACK"]', 3, 8, 15, NULL, 90, 0.8, 'Advanced core strength', NOW(), NOW()),
(95, 'Dead Bug', 'dead bug', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 10, 20, NULL, 45, 0.3, 'Core coordination', NOW(), NOW()),
(96, 'Reverse Crunches', 'reverse crunches', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 15, 25, NULL, 45, 0.4, 'Lower ab crunch', NOW(), NOW()),
(97, 'Cable Crunches', 'cable crunches', 'ABS', 'ISOLATION', '["CABLE_MACHINE"]', 'INTERMEDIATE', '["LOWER_BACK"]', 3, 15, 20, 30.0, 60, 0.5, 'Weighted ab work', NOW(), NOW()),
(98, 'V-Ups', 'vups', 'ABS', 'ISOLATION', '[]', 'INTERMEDIATE', '["LOWER_BACK"]', 3, 10, 20, NULL, 60, 0.5, 'Full ab contraction', NOW(), NOW()),
(99, 'Oblique Crunches', 'oblique crunches', 'ABS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 15, 25, NULL, 45, 0.3, 'Side ab focus', NOW(), NOW()),
(100, 'Pallof Press', 'pallof press', 'ABS', 'ISOLATION', '["CABLE_MACHINE"]', 'INTERMEDIATE', '[]', 3, 10, 15, 15.0, 60, 0.4, 'Anti-rotation core', NOW(), NOW());

-- Update sequence to next value
SELECT setval('exercises_id_seq', 100, true);

-- ============================================================
-- ADDITIONAL BODYWEIGHT EXERCISES (No equipment needed)
-- For users with equipmentAvailable: []
-- ID 101-150
-- ============================================================

-- CHEST BODYWEIGHT (10 exercises: ID 101-110)
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(101, 'Incline Push-ups', 'incline push-ups', 'CHEST', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","WRIST"]', 3, 10, 20, NULL, 60, 0.4, 'Easier push-up variation', NOW(), NOW()),
(102, 'Knee Push-ups', 'knee push-ups', 'CHEST', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","WRIST"]', 3, 10, 20, NULL, 60, 0.3, 'Modified push-ups for beginners', NOW(), NOW()),
(103, 'Pseudo Planche Push-ups', 'pseudo planche push-ups', 'CHEST', 'COMPOUND', '[]', 'ADVANCED', '["SHOULDER","WRIST"]', 3, 5, 10, NULL, 90, 0.9, 'Advanced push-up variation', NOW(), NOW()),
(104, 'Clap Push-ups', 'clap push-ups', 'CHEST', 'COMPOUND', '[]', 'ADVANCED', '["SHOULDER","WRIST"]', 3, 5, 10, NULL, 90, 0.8, 'Explosive push-up', NOW(), NOW()),
(105, 'Wall Push-ups', 'wall push-ups', 'CHEST', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 15, 25, NULL, 45, 0.2, 'Very easy chest exercise', NOW(), NOW()),
(106, 'Floor Press Hold', 'floor press hold', 'CHEST', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 20, 30, NULL, 45, 0.3, 'Isometric chest hold', NOW(), NOW()),
(107, 'Chest Squeeze', 'chest squeeze', 'CHEST', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 15, 20, NULL, 45, 0.2, 'Isometric chest contraction', NOW(), NOW()),
(108, 'Hindu Push-ups', 'hindu push-ups', 'CHEST', 'COMPOUND', '[]', 'INTERMEDIATE', '["SHOULDER","WRIST"]', 3, 8, 15, NULL, 60, 0.6, 'Dynamic push-up variation', NOW(), NOW()),
(109, 'Spiderman Push-ups', 'spiderman push-ups', 'CHEST', 'COMPOUND', '[]', 'INTERMEDIATE', '["SHOULDER","WRIST"]', 3, 8, 12, NULL, 60, 0.6, 'Push-up with knee drive', NOW(), NOW()),
(110, 'T Push-ups', 't push-ups', 'CHEST', 'COMPOUND', '[]', 'INTERMEDIATE', '["SHOULDER","WRIST"]', 3, 8, 12, NULL, 60, 0.7, 'Push-up with rotation', NOW(), NOW());

-- BACK BODYWEIGHT (10 exercises: ID 111-120)
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(111, 'Australian Pull-ups', 'australian pull-ups', 'BACK', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER"]', 3, 8, 15, NULL, 60, 0.5, 'Horizontal bodyweight row', NOW(), NOW()),
(112, 'Scapular Pull-ups', 'scapular pull-ups', 'BACK', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 10, 15, NULL, 45, 0.3, 'Scapula retraction exercise', NOW(), NOW()),
(113, 'Negative Pull-ups', 'negative pull-ups', 'BACK', 'COMPOUND', '[]', 'INTERMEDIATE', '["SHOULDER"]', 3, 5, 8, NULL, 90, 0.7, 'Eccentric pull-up training', NOW(), NOW()),
(114, 'Commando Pull-ups', 'commando pull-ups', 'BACK', 'COMPOUND', '[]', 'ADVANCED', '["SHOULDER"]', 3, 5, 10, NULL, 90, 0.9, 'Alternating grip pull-up', NOW(), NOW()),
(115, 'Back Extensions', 'back extensions', 'BACK', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 12, 20, NULL, 45, 0.4, 'Lower back strengthening', NOW(), NOW()),
(116, 'Prone Y Raises', 'prone y raises', 'BACK', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 12, 20, NULL, 45, 0.3, 'Upper back activation', NOW(), NOW()),
(117, 'Prone T Raises', 'prone t raises', 'BACK', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 12, 20, NULL, 45, 0.3, 'Mid back activation', NOW(), NOW()),
(118, 'Prone W Raises', 'prone w raises', 'BACK', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 12, 20, NULL, 45, 0.3, 'Rear delt and upper back', NOW(), NOW()),
(119, 'Wall Angels', 'wall angels', 'BACK', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 15, 20, NULL, 45, 0.2, 'Posture correction exercise', NOW(), NOW()),
(120, 'Reverse Snow Angels', 'reverse snow angels', 'BACK', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 15, 20, NULL, 45, 0.3, 'Upper back and rear delt', NOW(), NOW());

-- LEGS BODYWEIGHT (10 exercises: ID 121-130)
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(121, 'Wall Sit', 'wall sit', 'LEGS', 'ISOLATION', '[]', 'BEGINNER', '["KNEE"]', 3, 30, 60, NULL, 60, 0.3, 'Isometric quad exercise', NOW(), NOW()),
(122, 'Step-ups', 'step-ups', 'LEGS', 'COMPOUND', '[]', 'BEGINNER', '["KNEE"]', 3, 10, 15, NULL, 60, 0.6, 'Single leg step exercise', NOW(), NOW()),
(123, 'Reverse Lunges', 'reverse lunges', 'LEGS', 'COMPOUND', '[]', 'BEGINNER', '["KNEE"]', 3, 10, 15, NULL, 60, 0.6, 'Backward lunge variation', NOW(), NOW()),
(124, 'Side Lunges', 'side lunges', 'LEGS', 'COMPOUND', '[]', 'BEGINNER', '["KNEE"]', 3, 10, 15, NULL, 60, 0.6, 'Lateral lunge movement', NOW(), NOW()),
(125, 'Curtsy Lunges', 'curtsy lunges', 'LEGS', 'COMPOUND', '[]', 'INTERMEDIATE', '["KNEE"]', 3, 10, 15, NULL, 60, 0.6, 'Diagonal lunge pattern', NOW(), NOW()),
(126, 'Single Leg Deadlift', 'single leg deadlift', 'LEGS', 'COMPOUND', '[]', 'INTERMEDIATE', '["KNEE","LOWER_BACK"]', 3, 8, 12, NULL, 60, 0.7, 'Balance and hamstring exercise', NOW(), NOW()),
(127, 'Glute Kickbacks', 'glute kickbacks', 'LEGS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 15, 20, NULL, 45, 0.3, 'Glute isolation exercise', NOW(), NOW()),
(128, 'Fire Hydrants', 'fire hydrants', 'LEGS', 'ISOLATION', '[]', 'BEGINNER', '["HIP"]', 3, 15, 20, NULL, 45, 0.3, 'Hip abduction exercise', NOW(), NOW()),
(129, 'Donkey Kicks', 'donkey kicks', 'LEGS', 'ISOLATION', '[]', 'BEGINNER', '["LOWER_BACK"]', 3, 15, 20, NULL, 45, 0.3, 'Glute activation', NOW(), NOW()),
(130, 'Sumo Squats', 'sumo squats', 'LEGS', 'COMPOUND', '[]', 'BEGINNER', '["KNEE"]', 3, 12, 20, NULL, 60, 0.5, 'Wide stance squat', NOW(), NOW());

-- SHOULDERS BODYWEIGHT (10 exercises: ID 131-140)
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(131, 'Wall Handstand Hold', 'wall handstand hold', 'SHOULDERS', 'COMPOUND', '[]', 'ADVANCED', '["SHOULDER","WRIST"]', 3, 20, 60, NULL, 90, 0.5, 'Inverted shoulder hold', NOW(), NOW()),
(132, 'Pike Hold', 'pike hold', 'SHOULDERS', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 20, 45, NULL, 45, 0.3, 'Shoulder stability hold', NOW(), NOW()),
(133, 'Shoulder Taps', 'shoulder taps', 'SHOULDERS', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER","WRIST"]', 3, 15, 25, NULL, 45, 0.3, 'Plank with shoulder touch', NOW(), NOW()),
(134, 'Arm Circles', 'arm circles', 'SHOULDERS', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 20, 30, NULL, 30, 0.2, 'Shoulder endurance exercise', NOW(), NOW()),
(135, 'Plank to Down Dog', 'plank to down dog', 'SHOULDERS', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","WRIST"]', 3, 10, 15, NULL, 45, 0.4, 'Dynamic shoulder movement', NOW(), NOW()),
(136, 'Bear Crawl', 'bear crawl', 'SHOULDERS', 'COMPOUND', '[]', 'INTERMEDIATE', '["SHOULDER","WRIST"]', 3, 30, 60, NULL, 60, 0.5, 'Full body crawling movement', NOW(), NOW()),
(137, 'Crab Walk', 'crab walk', 'SHOULDERS', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","WRIST"]', 3, 30, 60, NULL, 60, 0.4, 'Reverse crawling movement', NOW(), NOW()),
(138, 'Inchworm', 'inchworm', 'SHOULDERS', 'COMPOUND', '[]', 'BEGINNER', '["SHOULDER","LOWER_BACK"]', 3, 10, 15, NULL, 45, 0.5, 'Walking plank exercise', NOW(), NOW()),
(139, 'Scapular Push-ups', 'scapular push-ups', 'SHOULDERS', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 12, 20, NULL, 45, 0.3, 'Scapula protraction exercise', NOW(), NOW()),
(140, 'Prone I-Y-T', 'prone i-y-t', 'SHOULDERS', 'ISOLATION', '[]', 'BEGINNER', '["SHOULDER"]', 3, 10, 15, NULL, 45, 0.4, 'Shoulder stability complex', NOW(), NOW());

-- ARMS BODYWEIGHT (10 exercises: ID 141-150)
INSERT INTO exercises (id, name, name_normalized, primary_muscle_group, exercise_type, required_equipment, difficulty_level,
    avoid_if_injured, recommended_sets, recommended_reps_min, recommended_reps_max, recommended_weight_kg, rest_seconds, 
    calories_per_rep, description, created_at, updated_at) VALUES
(141, 'Diamond Push-ups Narrow', 'diamond push-ups narrow', 'ARMS', 'COMPOUND', '[]', 'INTERMEDIATE', '["ELBOW","WRIST"]', 3, 8, 15, NULL, 60, 0.6, 'Tricep-focused push-up', NOW(), NOW()),
(142, 'Tricep Push-ups', 'tricep push-ups', 'ARMS', 'COMPOUND', '[]', 'BEGINNER', '["ELBOW","WRIST"]', 3, 8, 15, NULL, 60, 0.5, 'Close grip push-up', NOW(), NOW()),
(143, 'Wall Tricep Extensions', 'wall tricep extensions', 'ARMS', 'ISOLATION', '[]', 'BEGINNER', '["ELBOW"]', 3, 12, 20, NULL, 45, 0.3, 'Standing tricep extension', NOW(), NOW()),
(144, 'Bodyweight Curls', 'bodyweight curls', 'ARMS', 'ISOLATION', '[]', 'INTERMEDIATE', '["ELBOW"]', 3, 8, 12, NULL, 60, 0.4, 'Inverted curl movement', NOW(), NOW()),
(145, 'Isometric Bicep Hold', 'isometric bicep hold', 'ARMS', 'ISOLATION', '[]', 'BEGINNER', '["ELBOW"]', 3, 20, 45, NULL, 45, 0.2, 'Static bicep contraction', NOW(), NOW()),
(146, 'Plank Arm Raises', 'plank arm raises', 'ARMS', 'ISOLATION', '[]', 'INTERMEDIATE', '["SHOULDER","WRIST"]', 3, 10, 15, NULL, 45, 0.4, 'Plank with arm lift', NOW(), NOW()),
(147, 'Tricep Dip Hold', 'tricep dip hold', 'ARMS', 'ISOLATION', '[]', 'BEGINNER', '["ELBOW","SHOULDER"]', 3, 20, 45, NULL, 45, 0.3, 'Isometric tricep hold', NOW(), NOW()),
(148, 'Forearm Plank', 'forearm plank', 'ARMS', 'ISOLATION', '[]', 'BEGINNER', '["ELBOW"]', 3, 30, 60, NULL, 60, 0.2, 'Forearm endurance hold', NOW(), NOW()),
(149, 'Wrist Curls Bodyweight', 'wrist curls bodyweight', 'ARMS', 'ISOLATION', '[]', 'BEGINNER', '["WRIST"]', 3, 15, 25, NULL, 30, 0.1, 'Forearm strengthening', NOW(), NOW()),
(150, 'Reverse Wrist Curls', 'reverse wrist curls', 'ARMS', 'ISOLATION', '[]', 'BEGINNER', '["WRIST"]', 3, 15, 25, NULL, 30, 0.1, 'Forearm extensors', NOW(), NOW());

-- Update sequence to final value
SELECT setval('exercises_id_seq', 150, true);
