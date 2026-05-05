-- Vietnamese Meals Database with Ingredients and Prepared Dishes
-- isIngredient = true: Values per 100g/100ml (unit should show "100g" or "100ml")
-- isIngredient = false: Values per serving (unit should show "bát", "đĩa", "phần", etc.)

-- ===== INGREDIENTS (isIngredient = true) =====

-- Proteins
INSERT INTO meals (meal_id, name, description, calories, protein, carbs, fat, fiber, category, type, is_ingredient, unit, image_url) VALUES
(gen_random_uuid(), 'Ức gà', 'Thịt gà ức (100g)', 165, 31, 0, 3.6, 0, 'LOW_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Thịt bò nạc', 'Thịt bò nạc (100g)', 250, 26, 0, 15, 0, 'LOW_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Thịt heo nạc', 'Thịt heo nạc (100g)', 242, 27, 0, 14, 0, 'LOW_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Cá hồi', 'Cá hồi tươi (100g)', 208, 20, 0, 13, 0, 'LOW_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Cá thu', 'Cá thu (100g)', 205, 19, 0, 14, 0, 'LOW_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Tôm sú', 'Tôm sú tươi (100g)', 99, 24, 0.2, 0.3, 0, 'LOW_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Trứng gà', 'Trứng gà (100g = ~2 quả)', 155, 13, 1.1, 11, 0, 'LOW_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Đậu hũ', 'Đậu hũ non (100g)', 76, 8, 1.9, 4.8, 0.3, 'LOW_CARB', 'SIDE_DISH', true, '100g', null);

-- Carbs
INSERT INTO meals (meal_id, name, description, calories, protein, carbs, fat, fiber, category, type, is_ingredient, unit, image_url) VALUES
(gen_random_uuid(), 'Gạo trắng', 'Gạo trắng sống (100g)', 365, 7, 80, 0.6, 1.3, 'HIGH_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Cơm trắng', 'Cơm trắng chín (100g)', 130, 2.7, 28, 0.3, 0.4, 'HIGH_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Khoai lang', 'Khoai lang luộc (100g)', 86, 1.6, 20, 0.1, 3, 'HIGH_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Khoai tây', 'Khoai tây luộc (100g)', 77, 2, 17, 0.1, 2.1, 'HIGH_CARB', 'MAIN_DISH', true, '100g', null),
(gen_random_uuid(), 'Bún khô', 'Bún khô (100g)', 109, 2.1, 25, 0.1, 1, 'HIGH_CARB', 'BREAKFAST', true, '100g', null),
(gen_random_uuid(), 'Phở khô', 'Bánh phở khô (100g)', 364, 7, 82, 0.5, 2, 'HIGH_CARB', 'BREAKFAST', true, '100g', null),
(gen_random_uuid(), 'Yến mạch', 'Yến mạch nguyên hạt (100g)', 389, 17, 66, 7, 10.6, 'HIGH_CARB', 'BREAKFAST', true, '100g', null);

-- Vegetables (Fiber Source)
INSERT INTO meals (meal_id, name, description, calories, protein, carbs, fat, fiber, category, type, is_ingredient, unit, image_url) VALUES
(gen_random_uuid(), 'Cải thảo', 'Cải thảo (100g)', 13, 1.5, 2.2, 0.2, 1, 'FIBER_SOURCE', 'SIDE_DISH', true, '100g', null),
(gen_random_uuid(), 'Rau muống', 'Rau muống (100g)', 19, 2.6, 2.0, 0.2, 2.1, 'FIBER_SOURCE', 'SIDE_DISH', true, '100g', null),
(gen_random_uuid(), 'Bông cải xanh', 'Bông cải xanh (100g)', 34, 2.8, 7, 0.4, 2.6, 'FIBER_SOURCE', 'SIDE_DISH', true, '100g', null),
(gen_random_uuid(), 'Cà rót', 'Cà rót (100g)', 25, 1, 6, 0.2, 3, 'FIBER_SOURCE', 'SIDE_DISH', true, '100g', null),
(gen_random_uuid(), 'Cà chua', 'Cà chua (100g)', 18, 0.9, 3.9, 0.2, 1.2, 'FIBER_SOURCE', 'SIDE_DISH', true, '100g', null),
(gen_random_uuid(), 'Dưa chuột', 'Dưa chuột (100g)', 15, 0.7, 3.6, 0.1, 0.5, 'FIBER_SOURCE', 'SIDE_DISH', true, '100g', null);

-- ===== PREPARED DISHES (isIngredient = false) =====

-- Breakfast Dishes
INSERT INTO meals (meal_id, name, description, calories, protein, carbs, fat, fiber, category, type, is_ingredient, unit, image_url) VALUES
(gen_random_uuid(), 'Phở bò', 'Một tô phở bò truyền thống', 450, 25, 65, 8, 3, 'HIGH_CARB', 'BREAKFAST', false, 'tô', null),
(gen_random_uuid(), 'Bún chả', 'Một phần bún chả Hà Nội', 520, 28, 62, 15, 4, 'BALANCED', 'BREAKFAST', false, 'phần', null),
(gen_random_uuid(), 'Bánh mì thịt', 'Một ổ bánh mì thịt nguội', 420, 18, 48, 16, 3, 'BALANCED', 'BREAKFAST', false, 'ổ', null),
(gen_random_uuid(), 'Xôi gà', 'Một phần xôi gà', 480, 22, 70, 12, 2, 'HIGH_CARB', 'BREAKFAST', false, 'phần', null),
(gen_random_uuid(), 'Cháo gà', 'Một bát cháo gà', 280, 18, 42, 4, 2, 'HIGH_CARB', 'BREAKFAST', false, 'bát', null),
(gen_random_uuid(), 'Yến mạch sữa chuối', 'Yến mạch nấu với sữa và chuối', 320, 12, 52, 8, 6, 'HIGH_CARB', 'BREAKFAST', false, 'bát', null);

-- Main Dishes (Lunch/Dinner)
INSERT INTO meals (meal_id, name, description, calories, protein, carbs, fat, fiber, category, type, is_ingredient, unit, image_url) VALUES
(gen_random_uuid(), 'Cơm gà luộc', 'Cơm trắng với gà luộc và rau', 550, 35, 65, 10, 4, 'BALANCED', 'MAIN_DISH', false, 'phần', null),
(gen_random_uuid(), 'Cơm bò xào', 'Cơm với bò xào rau củ', 620, 32, 70, 18, 5, 'BALANCED', 'MAIN_DISH', false, 'phần', null),
(gen_random_uuid(), 'Cơm heo nướng', 'Cơm với thịt heo nướng', 680, 30, 68, 22, 3, 'HIGH_CARB', 'MAIN_DISH', false, 'phần', null),
(gen_random_uuid(), 'Cơm cá kho', 'Cơm với cá kho tộ', 520, 28, 62, 14, 3, 'BALANCED', 'MAIN_DISH', false, 'phần', null),
(gen_random_uuid(), 'Cơm tôm rim', 'Cơm với tôm rim', 480, 26, 65, 8, 3, 'HIGH_CARB', 'MAIN_DISH', false, 'phần', null),
(gen_random_uuid(), 'Bún bò Huế', 'Một tô bún bò Huế', 550, 24, 68, 16, 4, 'HIGH_CARB', 'MAIN_DISH', false, 'tô', null),
(gen_random_uuid(), 'Mì xào giòn hải sản', 'Một đĩa mì xào giòn hải sản', 620, 22, 75, 20, 3, 'HIGH_CARB', 'MAIN_DISH', false, 'đĩa', null);

-- Side Dishes
INSERT INTO meals (meal_id, name, description, calories, protein, carbs, fat, fiber, category, type, is_ingredient, unit, image_url) VALUES
(gen_random_uuid(), 'Canh rau củ', 'Một bát canh rau củ', 80, 3, 12, 2, 3, 'FIBER_SOURCE', 'SIDE_DISH', false, 'bát', null),
(gen_random_uuid(), 'Salad dầu giấm', 'Một đĩa salad rau trộn dầu giấm', 120, 2, 8, 8, 4, 'FIBER_SOURCE', 'SIDE_DISH', false, 'đĩa', null),
(gen_random_uuid(), 'Rau luộc', 'Một đĩa rau luộc', 60, 3, 10, 0.5, 4, 'FIBER_SOURCE', 'SIDE_DISH', false, 'đĩa', null),
(gen_random_uuid(), 'Canh chua cá', 'Một bát canh chua cá', 150, 12, 15, 4, 2, 'BALANCED', 'SIDE_DISH', false, 'bát', null),
(gen_random_uuid(), 'Đậu hũ sốt cà', 'Một đĩa đậu hũ sốt cà chua', 180, 10, 12, 10, 3, 'BALANCED', 'SIDE_DISH', false, 'đĩa', null);

-- Snacks
INSERT INTO meals (meal_id, name, description, calories, protein, carbs, fat, fiber, category, type, is_ingredient, unit, image_url) VALUES
(gen_random_uuid(), 'Sữa chua Hy Lạp', 'Một hộp sữa chua Hy Lạp không đường', 100, 10, 6, 4, 0, 'LOW_CARB', 'SNACK', false, 'hộp', null),
(gen_random_uuid(), 'Whey Protein Shake', 'Một shaker whey protein', 120, 24, 3, 1.5, 1, 'LOW_CARB', 'SNACK', false, 'shaker', null),
(gen_random_uuid(), 'Chuối', 'Một quả chuối', 105, 1.3, 27, 0.4, 3.1, 'HIGH_CARB', 'SNACK', false, 'quả', null),
(gen_random_uuid(), 'Táo', 'Một quả táo', 95, 0.5, 25, 0.3, 4.4, 'FIBER_SOURCE', 'SNACK', false, 'quả', null),
(gen_random_uuid(), 'Hạnh nhân rang', 'Một nắm hạnh nhân (30g)', 170, 6, 6, 15, 3.5, 'LOW_CARB', 'SNACK', false, 'nắm', null),
(gen_random_uuid(), 'Bánh mì nguyên cám', 'Hai lát bánh mì nguyên cám', 160, 8, 28, 2, 4, 'HIGH_CARB', 'SNACK', false, 'lát', null);

-- Add tags for meal diversity
INSERT INTO meal_tags (meal_id, tag) 
SELECT meal_id, 'CHICKEN' FROM meals WHERE name LIKE '%gà%';

INSERT INTO meal_tags (meal_id, tag) 
SELECT meal_id, 'BEEF' FROM meals WHERE name LIKE '%bò%';

INSERT INTO meal_tags (meal_id, tag) 
SELECT meal_id, 'PORK' FROM meals WHERE name LIKE '%heo%';

INSERT INTO meal_tags (meal_id, tag) 
SELECT meal_id, 'FISH' FROM meals WHERE name LIKE '%cá%';

INSERT INTO meal_tags (meal_id, tag) 
SELECT meal_id, 'SEAFOOD' FROM meals WHERE name LIKE '%tôm%' OR name LIKE '%hải sản%';

INSERT INTO meal_tags (meal_id, tag) 
SELECT meal_id, 'NOODLE' FROM meals WHERE name LIKE '%phở%' OR name LIKE '%bún%' OR name LIKE '%mì%';

INSERT INTO meal_tags (meal_id, tag) 
SELECT meal_id, 'RICE' FROM meals WHERE name LIKE '%cơm%' OR name LIKE '%xôi%';

INSERT INTO meal_tags (meal_id, tag) 
SELECT meal_id, 'SOUP' FROM meals WHERE name LIKE '%canh%';
