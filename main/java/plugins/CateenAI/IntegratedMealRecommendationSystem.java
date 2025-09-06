package plugins.CateenAI;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import kd.bos.form.gpt.IGPTAction;

import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

public class IntegratedMealRecommendationSystem implements IGPTAction {
    @Override
    public Map<String, String> invokeAction(String action, Map<String, String> params) {
        Map<String, String> result = new HashMap<>();
        if ("GET_YICHUAN_MATRIX".equalsIgnoreCase(action)) {
            // 初始化菜品数据库
            List<Dish> dishDatabase = initializeDishDatabase();
            //从上一个节点中获取用户输入数据
            String userInput = params.get("WORDS");
            // 示例用户输入
            // String userInput = "我们一共4个人吃饭，总预算200元。张先生喜欢吃辣但不能吃海鲜。李女士是素食主义者。王同学喜欢日料。赵女士什么都可以。";

            // 1. 解析用户输入
            MealRequest request = parseMealRequest(userInput, dishDatabase);

            // 2. 使用遗传算法生成推荐
            GeneticMealRecommenderSystem recommender = new GeneticMealRecommenderSystem(request);
            List<Dish> recommendedMeal = recommender.recommendMeal();

            // 3. 生成JSON输出
            String jsonOutput = generateJsonOutput(recommendedMeal);
            System.out.println(jsonOutput);

            //4.转换为String数组
            // 使用正则表达式提取菜品名称
            List<String> dishList = new ArrayList<>();
            Pattern pattern = Pattern.compile("\"([^\"]*)\"");
            Matcher matcher = pattern.matcher(jsonOutput);
            while (matcher.find()) {
                dishList.add(matcher.group(1));
            }
            String[] dishArray = dishList.toArray(new String[0]);

            //创建一个Json数组
            JSONArray jsonArray = new JSONArray();
            //遍历dishArray，将每个菜品名称加入到JsonArray中
            for (String dish : dishArray) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("dish",dish);
                jsonArray.add(jsonObject);
            }

            //加入resultDynamicObject参数，将JsonArray加入到这个参数当中，然后返回
            result.put("resultDynamicObject", jsonArray.toJSONString());
        }
        return result;
    }



    // =============================
    // 自然语言处理模块
    // =============================

    // 预定义的食物标签体系
    private static final Set<String> FOOD_TAGS = new HashSet<>(Arrays.asList(
            "spicy", "sweet", "sour", "salty", "bitter",
            "vegetarian", "vegan", "gluten-free", "dairy-free", "halal", "kosher",
            "meat", "seafood", "poultry", "vegetables", "fruits", "grains", "dairy",
            "fried", "grilled", "steamed", "baked", "raw",
            "chinese", "japanese", "korean", "italian", "mexican", "indian", "thai", "french",
            "low-calorie", "high-protein", "low-carb", "high-fiber"
    ));

    // 标签同义词映射
    private static final Map<String, String> TAG_SYNONYMS = new HashMap<>();
    static {
        TAG_SYNONYMS.put("辣", "spicy");
        TAG_SYNONYMS.put("甜", "sweet");
        TAG_SYNONYMS.put("酸", "sour");
        TAG_SYNONYMS.put("咸", "salty");
        TAG_SYNONYMS.put("苦", "bitter");
        TAG_SYNONYMS.put("素", "vegetarian");
        TAG_SYNONYMS.put("荤", "meat");
        TAG_SYNONYMS.put("海鲜", "seafood");
        TAG_SYNONYMS.put("禽肉", "poultry");
        TAG_SYNONYMS.put("炸", "fried");
        TAG_SYNONYMS.put("烤", "grilled");
        TAG_SYNONYMS.put("蒸", "steamed");
        TAG_SYNONYMS.put("烘培", "baked");
        TAG_SYNONYMS.put("生", "raw");
        TAG_SYNONYMS.put("川菜", "chinese");
        TAG_SYNONYMS.put("日料", "japanese");
        TAG_SYNONYMS.put("韩餐", "korean");
        TAG_SYNONYMS.put("意餐", "italian");
        TAG_SYNONYMS.put("墨西哥菜", "mexican");
        TAG_SYNONYMS.put("咖喱", "indian");
        TAG_SYNONYMS.put("泰式", "thai");
        TAG_SYNONYMS.put("法餐", "french");
        TAG_SYNONYMS.put("低卡", "low-calorie");
        TAG_SYNONYMS.put("高蛋白", "high-protein");
        TAG_SYNONYMS.put("低碳", "low-carb");
        TAG_SYNONYMS.put("高纤维", "high-fiber");
        TAG_SYNONYMS.put("不吃辣", "spicy:0.0");
        TAG_SYNONYMS.put("不要辣", "spicy:0.0");
        TAG_SYNONYMS.put("忌辣", "spicy:0.0");
    }

    // 用户类
    static class User {
        String name;
        Map<String, Double> preferences = new HashMap<>();
        double weight = 1.0; // 默认权重

        public User(String name) {
            this.name = name;
        }

        public void addPreference(String tag, double intensity) {
            preferences.put(tag, intensity);
        }

        public void setDefaultPreferences() {
            // 默认偏好 - 中性偏好
            addPreference("meat", 0.5);
            addPreference("vegetables", 0.7);
            addPreference("grains", 0.6);
        }
    }

    // 用餐请求类
    static class MealRequest {
        int numberOfPeople;
        int totalBudget;
        List<User> users = new ArrayList<>();
        List<Dish> dishDatabase; // 菜品数据库

        public MealRequest(int numberOfPeople, int totalBudget, List<Dish> dishDatabase) {
            this.numberOfPeople = numberOfPeople;
            this.totalBudget = totalBudget;
            this.dishDatabase = dishDatabase;
        }

        public void addUser(User user) {
            users.add(user);
        }
    }

    // 从自然语言中提取用餐需求
    public static MealRequest parseMealRequest(String text, List<Dish> dishDatabase) {
        // 1. 提取人数
        int numberOfPeople = extractNumberOfPeople(text);
        if (numberOfPeople <= 0) {
            numberOfPeople = 4; // 默认4人
        }

        // 2. 提取预算
        int totalBudget = extractBudget(text, numberOfPeople);
        if (totalBudget <= 0) {
            totalBudget = 300; // 默认总预算300元
        }

        // 3. 创建请求对象
        MealRequest request = new MealRequest(numberOfPeople, totalBudget, dishDatabase);

        // 4. 提取用户偏好
        List<String> preferenceStatements = extractPreferenceStatements(text);
        Map<String, User> namedUsers = new HashMap<>();
        List<String> unnamedPreferences = new ArrayList<>();

        // 5. 处理有名字的偏好
        for (String statement : preferenceStatements) {
            // 尝试提取名字
            String name = extractNameFromStatement(statement);
            if (name != null) {
                User user = namedUsers.computeIfAbsent(name, User::new);
                parseAndAddPreferences(user, statement);
            } else {
                unnamedPreferences.add(statement);
            }
        }

        // 6. 为有名字的用户添加到请求
        for (User user : namedUsers.values()) {
            request.addUser(user);
        }

        // 7. 处理未指定用户的偏好
        int remainingUsers = numberOfPeople - namedUsers.size();
        for (int i = 0; i < remainingUsers; i++) {
            User user = new User("用户" + (i + 1));
            user.setDefaultPreferences();

            // 如果有未分配的偏好，按顺序分配
            if (i < unnamedPreferences.size()) {
                parseAndAddPreferences(user, unnamedPreferences.get(i));
            }

            request.addUser(user);
        }

        return request;
    }

    // 提取人数
    private static int extractNumberOfPeople(String text) {
        Pattern pattern = Pattern.compile("(\\d+)[人|位]");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }

        // 尝试其他模式
        pattern = Pattern.compile("一共\\s*(\\d+)\\s*个");
        matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }

        return 0;
    }

    // 提取预算
    private static int extractBudget(String text, int numberOfPeople) {
        // 尝试提取人均预算
        Pattern pattern = Pattern.compile("人均(\\d+)[元|块]");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            int perPerson = Integer.parseInt(matcher.group(1));
            return perPerson * numberOfPeople;
        }

        // 尝试提取总预算
        pattern = Pattern.compile("总[价|预算]\\s*(\\d+)[元|块]");
        matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }

        // 尝试提取数字预算
        pattern = Pattern.compile("预[算|计]\\s*(\\d+)[元|块]");
        matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }

        return 0;
    }

    // 提取偏好语句
    private static List<String> extractPreferenceStatements(String text) {
        List<String> statements = new ArrayList<>();

        // 分割文本为句子
        String[] sentences = text.split("[。！？!?;；]");

        // 识别包含偏好关键词的句子
        for (String sentence : sentences) {
            if (containsPreferenceKeywords(sentence)) {
                statements.add(sentence.trim());
            }
        }

        return statements;
    }

    // 判断句子是否包含偏好关键词
    private static boolean containsPreferenceKeywords(String sentence) {
        String lowerSentence = sentence.toLowerCase();

        // 检查是否包含任何标签或同义词
        for (String keyword : FOOD_TAGS) {
            if (lowerSentence.contains(keyword)) {
                return true;
            }
        }

        for (String synonym : TAG_SYNONYMS.keySet()) {
            if (lowerSentence.contains(synonym)) {
                return true;
            }
        }

        // 检查常见偏好关键词
        return lowerSentence.contains("喜欢") || lowerSentence.contains("偏好") ||
                lowerSentence.contains("爱吃") || lowerSentence.contains("不吃") ||
                lowerSentence.contains("忌") || lowerSentence.contains("避免") ||
                lowerSentence.contains("要求") || lowerSentence.contains("素食") ||
                lowerSentence.contains("荤食") || lowerSentence.contains("口味");
    }

    // 从语句中提取名字
    private static String extractNameFromStatement(String statement) {
        // 匹配常见中文姓名模式: 姓氏 + 称呼
        Pattern pattern = Pattern.compile("([张李王刘陈杨赵黄周吴])(先生|女士|小姐|同学|老师|总)");
        Matcher matcher = pattern.matcher(statement);
        if (matcher.find()) {
            return matcher.group(0); // 返回完整称呼，如"张先生"
        }

        // 匹配英文名
        pattern = Pattern.compile("\\b([A-Z][a-z]+)\\b");
        matcher = pattern.matcher(statement);
        if (matcher.find()) {
            return matcher.group(1);
        }

        // 匹配其他称呼
        String[] commonTitles = {"我", "我们", "大家", "所有人"};
        for (String title : commonTitles) {
            if (statement.contains(title)) {
                return title;
            }
        }

        return null;
    }

    // 解析并添加偏好到用户
    private static void parseAndAddPreferences(User user, String statement) {
        // 处理同义词映射
        for (Map.Entry<String, String> entry : TAG_SYNONYMS.entrySet()) {
            if (statement.contains(entry.getKey())) {
                String value = entry.getValue();

                // 处理带有强度的标签 (如"spicy:0.0")
                if (value.contains(":")) {
                    String[] parts = value.split(":");
                    user.addPreference(parts[0], Double.parseDouble(parts[1]));
                } else {
                    user.addPreference(value, 1.0);
                }
            }
        }

        // 处理强度修饰词
        double defaultIntensity = 1.0;
        if (statement.contains("不") || statement.contains("忌") ||
                statement.contains("避免") || statement.contains("不要")) {
            defaultIntensity = 0.0;
        } else if (statement.contains("微") || statement.contains("一点")) {
            defaultIntensity = 0.3;
        } else if (statement.contains("少")) {
            defaultIntensity = 0.2;
        }

        // 直接匹配标签
        for (String tag : FOOD_TAGS) {
            if (statement.contains(tag)) {
                // 如果已经有该标签，取最大值（避免覆盖负面偏好）
                double current = user.preferences.getOrDefault(tag, Double.NaN);
                if (Double.isNaN(current)) {
                    user.addPreference(tag, defaultIntensity);
                }
            }
        }

        // 特殊饮食需求处理
        if (statement.contains("素食") || statement.contains("不吃肉")) {
            user.addPreference("vegetarian", 1.0);
            user.addPreference("meat", 0.0);
        }
        if (statement.contains("严格素食")) {
            user.addPreference("vegan", 1.0);
            user.addPreference("dairy", 0.0);
        }
        if (statement.contains("过敏")) {
            if (statement.contains("奶") || statement.contains("乳")) {
                user.addPreference("dairy-free", 1.0);
                user.addPreference("dairy", 0.0);
            }
            if (statement.contains("麸质") || statement.contains("面筋")) {
                user.addPreference("gluten-free", 1.0);
            }
        }
    }

    // =============================
    // 菜品推荐模块
    // =============================

    // 菜品类
    static class Dish {
        int id;
        String name;
        int price;
        Map<String, Integer> tags;
        String category;

        public Dish(int id, String name, int price, Map<String, Integer> tags, String category) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.tags = tags;
            this.category = category;
        }

        @Override
        public String toString() {
            return name + " (¥" + price + ")";
        }
    }

    // 遗传算法推荐系统
    static class GeneticMealRecommenderSystem {
        private List<Dish> dishes;
        private List<User> users;
        private int numUsers;
        private int totalBudget;
        private int minDishes;
        private int maxDishes;

        public GeneticMealRecommenderSystem(MealRequest request) {
            this.dishes = request.dishDatabase;
            this.users = request.users;
            this.numUsers = request.users.size();
            this.totalBudget = request.totalBudget;
            this.minDishes = Math.max(1, (int)(0.8 * numUsers)); // 每人最少0.8道菜
            this.maxDishes = Math.min(dishes.size(), (int)(1.5 * numUsers)); // 每人最多1.5道菜
        }

        // 计算用户对菜品的偏好评分
        public double getPreferenceScore(User user, Dish dish) {
            double score = 0.0;
            for (Map.Entry<String, Integer> entry : dish.tags.entrySet()) {
                String tag = entry.getKey();
                if (user.preferences.containsKey(tag)) {
                    score += user.preferences.get(tag) * entry.getValue() * user.weight;
                }
            }
            return Math.min(10.0, score);
        }

        // 计算套餐适应度（奖励）
        public double calculateFitness(List<Dish> mealPlan) {
            if (mealPlan == null || mealPlan.isEmpty()) return -1000;
// 检查主菜数量
            int mainDishCount = (int) mealPlan.stream()
                    .filter(dish -> "主菜".equals(dish.category))
                    .count();

            // 主菜数量不足的惩罚
            if (mainDishCount < numUsers) {
                double penalty = (numUsers - mainDishCount) * 500; // 每个缺失的主菜惩罚500分
                return -penalty; // 直接返回负值确保被淘汰
            }
            // 检查预算
            int totalCost = mealPlan.stream().mapToInt(d -> d.price).sum();
            if (totalCost > totalBudget) return -1000;

            // 检查菜品数量
            int numDishes = mealPlan.size();
            if (numDishes < minDishes || numDishes > maxDishes) return -500;

            // 计算群体满意度
            double groupSatisfaction = 0;
            double minSatisfaction = Double.MAX_VALUE;

            for (User user : users) {
                double userSatisfaction = 0;
                for (Dish dish : mealPlan) {
                    userSatisfaction += getPreferenceScore(user, dish);
                }
                groupSatisfaction += userSatisfaction;
                if (userSatisfaction < minSatisfaction) {
                    minSatisfaction = userSatisfaction;
                }
            }

            // 计算多样性得分
            double diversityScore = calculateDiversity(mealPlan);

            // 成本效率
            double costEfficiency = (1 - (double)totalCost / totalBudget) * 15;

            return groupSatisfaction * 1.2 + minSatisfaction * 1.8 + diversityScore + costEfficiency;
        }
        // 保障主菜数量
        private void ensureMainDishes(MealChromosome chromosome) {
            int mainDishCount = (int) chromosome.dishes.stream()
                    .filter(d -> "主菜".equals(d.category))
                    .count();

            if (mainDishCount < numUsers) {
                // 添加缺失的主菜
                List<Dish> mainDishes = dishes.stream()
                        .filter(d -> "主菜".equals(d.category))
                        .collect(Collectors.toList());

                List<Dish> availableMainDishes = new ArrayList<>(mainDishes);
                availableMainDishes.removeAll(chromosome.dishes);

                int currentCost = chromosome.dishes.stream().mapToInt(d -> d.price).sum();
                int needed = numUsers - mainDishCount;

                Random random = new Random();
                for (int i = 0; i < needed && !availableMainDishes.isEmpty(); i++) {
                    Dish newDish = availableMainDishes.get(random.nextInt(availableMainDishes.size()));
                    if (currentCost + newDish.price <= totalBudget) {
                        chromosome.dishes.add(newDish);
                        currentCost += newDish.price;
                        availableMainDishes.remove(newDish);
                    }
                }
            }
        }

        // 计算多样性得分
        private double calculateDiversity(List<Dish> mealPlan) {
            Map<String, Integer> categoryCount = new HashMap<>();
            for (Dish dish : mealPlan) {
                categoryCount.put(dish.category, categoryCount.getOrDefault(dish.category, 0) + 1);
            }

            double score = 0;
            for (int count : categoryCount.values()) {
                score += 1 - Math.exp(-0.5 * count);
            }
            score += 2 * (1 - Math.exp(-0.3 * categoryCount.size()));

            return score;
        }

        // 套餐染色体表示
        class MealChromosome {
            List<Dish> dishes;
            double fitness;

            public MealChromosome(List<Dish> dishes) {
                this.dishes = dishes;
                this.fitness = 0.0;
            }
        }

        // 初始化种群
        private List<MealChromosome> initializePopulation(int populationSize) {
            List<MealChromosome> population = new ArrayList<>();
            Random random = new Random();

            for (int i = 0; i < populationSize; i++) {
                int numDishes = minDishes + random.nextInt(maxDishes - minDishes + 1);
                List<Dish> mealPlan = new ArrayList<>();
                List<Dish> availableDishes = new ArrayList<>(dishes);
                int currentCost = 0;

                for (int j = 0; j < numDishes; j++) {
                    if (availableDishes.isEmpty()) break;

                    Dish dish = availableDishes.get(random.nextInt(availableDishes.size()));
                    if (currentCost + dish.price <= totalBudget) {
                        mealPlan.add(dish);
                        currentCost += dish.price;
                        availableDishes.remove(dish);
                    }
                }
                // 确保至少包含numUsers个主菜
                int addedMainDishes = 0;
                List<Dish> mainDishes = dishes.stream()
                        .filter(d -> "主菜".equals(d.category))
                        .collect(Collectors.toList());

                Collections.shuffle(mainDishes);

                for (Dish dish : mainDishes) {
                    if (addedMainDishes >= numUsers) break;
                    if (currentCost + dish.price <= totalBudget) {
                        mealPlan.add(dish);
                        currentCost += dish.price;
                        addedMainDishes++;
                    }
                }
                MealChromosome chromosome = new MealChromosome(mealPlan);
                chromosome.fitness = calculateFitness(mealPlan);
                population.add(chromosome);
            }

            return population;
        }

        // 选择操作（锦标赛选择）
        private MealChromosome tournamentSelection(List<MealChromosome> population) {
            Random random = new Random();
            int tournamentSize = 5;
            MealChromosome best = null;

            for (int i = 0; i < tournamentSize; i++) {
                MealChromosome candidate = population.get(random.nextInt(population.size()));
                if (best == null || candidate.fitness > best.fitness) {
                    best = candidate;
                }
            }

            return best;
        }

        // 交叉操作（两点交叉）
        private MealChromosome crossover(MealChromosome parent1, MealChromosome parent2) {
            Random random = new Random();
            List<Dish> childDishes = new ArrayList<>(parent1.dishes);

            // 添加父代2中的独特菜品
            for (Dish dish : parent2.dishes) {
                if (!childDishes.contains(dish)) {
                    if (random.nextDouble() < 0.7) { // 70%概率添加新菜品
                        childDishes.add(dish);
                    }
                }
            }

            // 确保不超出最大菜品数
            while (childDishes.size() > maxDishes) {
                childDishes.remove(random.nextInt(childDishes.size()));
            }

            return new MealChromosome(childDishes);
        }

        // 变异操作
        private void mutate(MealChromosome chromosome, double mutationRate) {
            Random random = new Random();

            if (random.nextDouble() < mutationRate) {
                // 添加菜品
                if (chromosome.dishes.size() < maxDishes) {
                    List<Dish> availableDishes = new ArrayList<>(dishes);
                    availableDishes.removeAll(chromosome.dishes);

                    if (!availableDishes.isEmpty()) {
                        Dish newDish = availableDishes.get(random.nextInt(availableDishes.size()));
                        int currentCost = chromosome.dishes.stream().mapToInt(d -> d.price).sum();
                        if (currentCost + newDish.price <= totalBudget) {
                            chromosome.dishes.add(newDish);
                        }
                    }
                }
            }

            if (random.nextDouble() < mutationRate) {
                // 删除菜品
                if (chromosome.dishes.size() > minDishes) {
                    chromosome.dishes.remove(random.nextInt(chromosome.dishes.size()));
                }
            }

            if (random.nextDouble() < mutationRate) {
                // 替换菜品
                if (!chromosome.dishes.isEmpty()) {
                    Dish toRemove = chromosome.dishes.get(random.nextInt(chromosome.dishes.size()));
                    List<Dish> availableDishes = new ArrayList<>(dishes);
                    availableDishes.removeAll(chromosome.dishes);

                    if (!availableDishes.isEmpty()) {
                        Dish newDish = availableDishes.get(random.nextInt(availableDishes.size()));
                        int currentCost = chromosome.dishes.stream().mapToInt(d -> d.price).sum();
                        if (currentCost - toRemove.price + newDish.price <= totalBudget) {
                            chromosome.dishes.remove(toRemove);
                            chromosome.dishes.add(newDish);
                        }
                    }
                }
            }
        }

        // 遗传算法主流程
        public List<Dish> recommendMeal() {
            int populationSize = 100;
            double mutationRate = 0.15;
            int maxGenerations = 200;

            // 初始化种群
            List<MealChromosome> population = initializePopulation(populationSize);
            MealChromosome bestSolution = null;

            for (int generation = 0; generation < maxGenerations; generation++) {
                // 评估适应度
                for (MealChromosome chromosome : population) {
                    chromosome.fitness = calculateFitness(chromosome.dishes);
                }

                // 排序种群（按适应度降序）
                population.sort((c1, c2) -> Double.compare(c2.fitness, c1.fitness));

                // 更新最佳解
                if (bestSolution == null || population.get(0).fitness > bestSolution.fitness) {
                    bestSolution = new MealChromosome(new ArrayList<>(population.get(0).dishes));
                    bestSolution.fitness = population.get(0).fitness;
                }

                // 创建新一代种群
                List<MealChromosome> newPopulation = new ArrayList<>();

                // 保留精英（前10%）
                int eliteCount = (int) (populationSize * 0.1);
                for (int i = 0; i < eliteCount; i++) {
                    newPopulation.add(population.get(i));
                }

                // 生成后代
                while (newPopulation.size() < populationSize) {
                    // 选择
                    MealChromosome parent1 = tournamentSelection(population);
                    MealChromosome parent2 = tournamentSelection(population);

                    // 交叉
                    MealChromosome child = crossover(parent1, parent2);

                    // 变异
                    mutate(child, mutationRate);
                    ensureMainDishes(child); // 确保主菜数量

                    // 计算适应度
                    child.fitness = calculateFitness(child.dishes);

                    newPopulation.add(child);
                }

                population = newPopulation;
            }

            return bestSolution.dishes;
        }
    }

    // =============================
    // 主系统入口
    // =============================

    // 初始化菜品数据库
    private static List<Dish> initializeDishDatabase() {
        List<Dish> dishes = new ArrayList<>();

        // 风味餐厅菜品 - 麻辣香锅
        Map<String, Integer> tags1 = new HashMap<>();
        tags1.put("spicy", 10);             // 特辣标签
        tags1.put("meat", 8);
        tags1.put("chinese", 9);            // 中式菜品
        tags1.put("high-protein", 7);        // 富含蛋白质
        tags1.put("high-fiber", 7);          // 富含膳食纤维
        tags1.put("fried", 7);               // 炒制菜品
        dishes.add(new Dish(1, "麻辣香锅", 15, tags1, "主菜"));

// 风味餐厅菜品 - 巧克力蛋糕
        Map<String, Integer> tags2 = new HashMap<>();
        tags2.put("sweet", 9);
        tags2.put("dessert", 10);
        tags2.put("dairy", 8);              // 含乳制品
        tags2.put("baked", 9);              // 烘烤制作
        tags2.put("high-carb", 8);
        tags2.put("high-fat", 8);
        dishes.add(new Dish(2, "巧克力蛋糕", 12, tags2, "甜点"));

// 风味餐厅菜品 - 酸辣土豆汤
        Map<String, Integer> tags3 = new HashMap<>();
        tags3.put("spicy", 7);              // 辣度
        tags3.put("sour", 8);               // 酸味
        tags3.put("soup", 9);
        tags3.put("vegetables", 8);         // 主要食材：土豆
        tags3.put("chinese", 8);
        tags3.put("starch", 8);             // 营养成分
        tags3.put("vitamin", 7);
        dishes.add(new Dish(3, "酸辣土豆汤", 10, tags3, "汤羹"));

// 风味餐厅菜品 - 柠檬气泡水
        Map<String, Integer> tags4 = new HashMap<>();
        tags4.put("sour", 8);
        tags4.put("drink", 10);
        tags4.put("fruits", 8);             // 柠檬属于水果
        tags4.put("water", 9);              // 补充水分
        tags4.put("vitamin", 8);            // 维C
        dishes.add(new Dish(4, "柠檬气泡水", 8, tags4, "饮料"));

// 风味餐厅菜品 - 香煎牛排
        Map<String, Integer> tags5 = new HashMap<>();
        tags5.put("spicy", 7);
        tags5.put("meat", 9);
        tags5.put("grilled", 9);            // 香煎做法
        tags5.put("high-protein", 9);
        tags5.put("iron", 8);               // 含铁
        tags5.put("chinese", 8);
        dishes.add(new Dish(5, "香煎牛排", 13, tags5, "主菜"));

// 风味餐厅菜品 - 榴莲千层
        Map<String, Integer> tags6 = new HashMap<>();
        tags6.put("sweet", 8);
        tags6.put("dessert", 10);
        tags6.put("fruits", 9);             // 榴莲
        tags6.put("high-sugar", 8);
        tags6.put("high-fat", 8);
        tags6.put("baked", 8);
        dishes.add(new Dish(6, "榴莲千层", 9, tags6, "甜点"));

// 风味餐厅菜品 - 山药排骨汤
        Map<String, Integer> tags7 = new HashMap<>();
        tags7.put("soup", 9);
        tags7.put("vegetables", 8);         // 山药
        tags7.put("meat", 7);               // 排骨
        tags7.put("calcium", 8);            // 钙质
        tags7.put("high-protein", 7);
        tags7.put("steamed", 8);            // 蒸煮做法
        dishes.add(new Dish(7, "山药排骨汤", 7, tags7, "汤羹"));

// 风味餐厅菜品 - 酱油鸡翅
        Map<String, Integer> tags8 = new HashMap<>();
        tags8.put("poultry", 9);
        tags8.put("chinese", 8);
        tags8.put("braised", 8);            // 焖烧做法
        tags8.put("collagen", 8);           // 胶原蛋白
        tags8.put("high-fat", 7);
        dishes.add(new Dish(8, "酱油鸡翅", 11, tags8, "主菜"));

// 风味餐厅菜品 - 可可曲奇
        Map<String, Integer> tags9 = new HashMap<>();
        tags9.put("sweet", 8);
        tags9.put("dessert", 9);
        tags9.put("baked", 9);
        tags9.put("high-carb", 8);
        tags9.put("high-fat", 7);
        dishes.add(new Dish(9, "可可曲奇", 6, tags9, "甜点"));

// 风味餐厅菜品 - 番茄鸡蛋汤
        Map<String, Integer> tags10 = new HashMap<>();
        tags10.put("soup", 9);
        tags10.put("vegetables", 8);        // 番茄
        tags10.put("egg", 8);               // 鸡蛋
        tags10.put("high-protein", 7);
        tags10.put("vitamin", 8);
        tags10.put("chinese", 8);
        dishes.add(new Dish(10, "番茄鸡蛋汤", 6, tags10, "汤羹"));

// 佳肴小馆菜品 - 香辣回锅肉
        Map<String, Integer> tags11 = new HashMap<>();
        tags11.put("spicy", 10);
        tags11.put("meat", 9);
        tags11.put("chinese", 9);
        tags11.put("high-protein", 8);
        tags11.put("high-fat", 8);
        tags11.put("stir-fried", 8);        // 回锅炒制
        dishes.add(new Dish(11, "香辣回锅肉", 15, tags11, "主菜"));

// 佳肴小馆菜品 - 蓝莓芝士蛋糕
        Map<String, Integer> tags12 = new HashMap<>();
        tags12.put("sweet", 8);
        tags12.put("dessert", 10);
        tags12.put("fruits", 8);             // 蓝莓
        tags12.put("dairy", 9);              // 芝士
        tags12.put("baked", 9);
        tags12.put("high-carb", 8);
        tags12.put("high-protein", 7);
        dishes.add(new Dish(12, "蓝莓芝士蛋糕", 12, tags12, "甜点"));

// 佳肴小馆菜品 - 酸辣豆腐汤
        Map<String, Integer> tags13 = new HashMap<>();
        tags13.put("spicy", 7);
        tags13.put("sour", 8);
        tags13.put("soup", 9);
        tags13.put("vegetarian", 9);         // 植物蛋白
        tags13.put("vegetables", 8);         // 豆腐
        tags13.put("vitamin", 7);
        dishes.add(new Dish(13, "酸辣豆腐汤", 10, tags13, "汤羹"));

// 佳肴小馆菜品 - 青柠苏打水
        Map<String, Integer> tags14 = new HashMap<>();
        tags14.put("sour", 8);
        tags14.put("drink", 10);
        tags14.put("fruits", 8);             // 青柠
        tags14.put("water", 9);
        tags14.put("vitamin", 8);
        dishes.add(new Dish(14, "青柠苏打水", 8, tags14, "饮料"));

// 佳肴小馆菜品 - 香煎羊排
        Map<String, Integer> tags15 = new HashMap<>();
        tags15.put("spicy", 7);
        tags15.put("meat", 9);
        tags15.put("grilled", 9);
        tags15.put("high-protein", 9);
        tags15.put("zinc", 8);               // 锌元素
        tags15.put("chinese", 8);
        dishes.add(new Dish(15, "香煎羊排", 13, tags15, "主菜"));

// 佳肴小馆菜品 - 芒果班戟
        Map<String, Integer> tags16 = new HashMap<>();
        tags16.put("sweet", 9);
        tags16.put("dessert", 10);
        tags16.put("fruits", 9);             // 芒果
        tags16.put("high-sugar", 8);
        tags16.put("high-carb", 8);
        tags16.put("chinese", 8);
        dishes.add(new Dish(16, "芒果班戟", 9, tags16, "甜点"));

// 佳肴小馆菜品 - 莲藕排骨汤
        Map<String, Integer> tags17 = new HashMap<>();
        tags17.put("soup", 9);
        tags17.put("vegetables", 9);         // 莲藕
        tags17.put("meat", 7);               // 排骨
        tags17.put("calcium", 8);
        tags17.put("collagen", 8);
        tags17.put("chinese", 9);
        dishes.add(new Dish(17, "莲藕排骨汤", 7, tags17, "汤羹"));

// 佳肴小馆菜品 - 红烧鸡腿
        Map<String, Integer> tags18 = new HashMap<>();
        tags18.put("poultry", 9);
        tags18.put("chinese", 8);
        tags18.put("braised", 9);            // 红烧做法
        tags18.put("high-protein", 8);
        tags18.put("high-fat", 7);
        dishes.add(new Dish(18, "红烧鸡腿", 11, tags18, "主菜"));

// 佳肴小馆菜品 - 咖啡曲奇
        Map<String, Integer> tags19 = new HashMap<>();
        tags19.put("sweet", 7);
        tags19.put("dessert", 9);
        tags19.put("baked", 9);
        tags19.put("coffee", 8);             // 咖啡味
        tags19.put("high-carb", 8);
        tags19.put("high-fat", 7);
        dishes.add(new Dish(19, "咖啡曲奇", 6, tags19, "甜点"));

// 佳肴小馆菜品 - 青菜豆腐汤
        Map<String, Integer> tags20 = new HashMap<>();
        tags20.put("soup", 9);
        tags20.put("vegetarian", 9);
        tags20.put("vegetables", 9);         // 青菜+豆腐
        tags20.put("high-protein", 7);
        tags20.put("vitamin", 8);
        tags20.put("chinese", 9);
        dishes.add(new Dish(20, "青菜豆腐汤", 6, tags20, "汤羹"));
// 美味小厨菜品 - 经典红烧肉
        Map<String, Integer> tags21 = new HashMap<>();
        tags21.put("spicy", 10);             // 特辣
        tags21.put("meat", 10);              // 猪肉
        tags21.put("braised", 10);           // 红烧做法
        tags21.put("high-fat", 9);
        tags21.put("chinese", 10);
        tags21.put("comfort-food", 9);       // 舒适食物
        tags21.put("high-protein", 8);
        dishes.add(new Dish(21, "经典红烧肉", 15, tags21, "主菜"));

// 美味小厨菜品 - 草莓蛋糕
        Map<String, Integer> tags22 = new HashMap<>();
        tags22.put("sweet", 10);
        tags22.put("dessert", 10);
        tags22.put("fruits", 9);             // 草莓
        tags22.put("dairy", 8);              // 奶油
        tags22.put("baked", 10);
        tags22.put("high-carb", 9);
        tags22.put("high-fat", 9);
        dishes.add(new Dish(22, "草莓蛋糕", 12, tags22, "甜点"));

// 美味小厨菜品 - 番茄牛腩汤
        Map<String, Integer> tags23 = new HashMap<>();
        tags23.put("spicy", 7);
        tags23.put("sour", 8);               // 番茄的酸
        tags23.put("soup", 9);
        tags23.put("meat", 8);               // 牛腩
        tags23.put("vegetables", 8);         // 番茄
        tags23.put("high-protein", 8);
        tags23.put("vitamin", 8);
        dishes.add(new Dish(23, "番茄牛腩汤", 10, tags23, "汤羹"));

// 美味小厨菜品 - 冰镇柠檬水
        Map<String, Integer> tags24 = new HashMap<>();
        tags24.put("drink", 10);
        tags24.put("cold", 9);               // 冰镇
        tags24.put("sour", 8);
        tags24.put("fruits", 8);             // 柠檬
        tags24.put("refreshing", 10);        // 清爽
        tags24.put("vitamin", 8);
        tags24.put("water", 9);
        dishes.add(new Dish(24, "冰镇柠檬水", 8, tags24, "饮料"));

// 美味小厨菜品 - 香煎鱼排
        Map<String, Integer> tags25 = new HashMap<>();
        tags25.put("spicy", 7);
        tags25.put("seafood", 10);           // 鱼类
        tags25.put("grilled", 9);
        tags25.put("high-protein", 9);
        tags25.put("omega", 8);              // 鱼油中的omega
        tags25.put("chinese", 8);
        dishes.add(new Dish(25, "香煎鱼排", 13, tags25, "主菜"));

// 美味小厨菜品 - 芒果布丁
        Map<String, Integer> tags26 = new HashMap<>();
        tags26.put("sweet", 9);
        tags26.put("dessert", 10);
        tags26.put("fruits", 9);             // 芒果
        tags26.put("chilled", 8);            // 冷藏甜点
        tags26.put("high-sugar", 8);
        tags26.put("high-carb", 8);
        dishes.add(new Dish(26, "芒果布丁", 9, tags26, "甜点"));

// 美味小厨菜品 - 萝卜排骨汤
        Map<String, Integer> tags27 = new HashMap<>();
        tags27.put("soup", 9);
        tags27.put("vegetables", 8);         // 萝卜
        tags27.put("meat", 7);               // 排骨
        tags27.put("stewed", 8);             // 煨汤
        tags27.put("calcium", 8);
        tags27.put("chinese-med", 7);       // 养生
        dishes.add(new Dish(27, "萝卜排骨汤", 7, tags27, "汤羹"));

// 美味小厨菜品 - 可乐鸡翅
        Map<String, Integer> tags28 = new HashMap<>();
        tags28.put("poultry", 9);
        tags28.put("sweet", 8);              // 可乐的甜
        tags28.put("braised", 9);
        tags28.put("collagen", 8);
        tags28.put("high-protein", 7);
        dishes.add(new Dish(28, "可乐鸡翅", 11, tags28, "主菜"));

// 美味小厨菜品 - 抹茶饼干
        Map<String, Integer> tags29 = new HashMap<>();
        tags29.put("sweet", 6);
        tags29.put("dessert", 8);
        tags29.put("baked", 10);
        tags29.put("tea", 9);                // 抹茶特性
        tags29.put("high-carb", 8);
        tags29.put("japanese", 7);          // 抹茶日式
        dishes.add(new Dish(29, "抹茶饼干", 6, tags29, "甜点"));

// 美味小厨菜品 - 蔬菜蛋花汤
        Map<String, Integer> tags30 = new HashMap<>();
        tags30.put("soup", 9);
        tags30.put("vegetarian", 10);
        tags30.put("vegetables", 9);         // 蔬菜
        tags30.put("egg", 8);                // 蛋花
        tags30.put("light", 10);             // 清淡
        tags30.put("vitamin", 9);
        tags30.put("chinese", 9);
        dishes.add(new Dish(30, "蔬菜蛋花汤", 6, tags30, "汤羹"));

// 鲜香食府菜品 - 香辣炒牛肉
        Map<String, Integer> tags31 = new HashMap<>();
        tags31.put("spicy", 10);
        tags31.put("meat", 9);
        tags31.put("stir-fried", 10);        // 炒制
        tags31.put("high-protein", 8);
        tags31.put("high-fiber", 7);
        tags31.put("sichuan", 9);            // 川味
        dishes.add(new Dish(31, "香辣炒牛肉", 15, tags31, "主菜"));

// 鲜香食府菜品 - 草莓奶油蛋糕
        Map<String, Integer> tags32 = new HashMap<>();
        tags32.put("sweet", 10);
        tags32.put("dessert", 10);
        tags32.put("fruits", 9);
        tags32.put("dairy", 10);
        tags32.put("baked", 10);
        tags32.put("high-carb", 9);
        tags32.put("high-fat", 10);
        dishes.add(new Dish(32, "草莓奶油蛋糕", 12, tags32, "甜点"));

// 鲜香食府菜品 - 酸辣萝卜汤
        Map<String, Integer> tags33 = new HashMap<>();
        tags33.put("spicy", 7);
        tags33.put("sour", 9);
        tags33.put("soup", 9);
        tags33.put("vegetables", 9);         // 萝卜
        tags33.put("appetizer", 10);         // 开胃
        tags33.put("high-fiber", 8);
        dishes.add(new Dish(33, "酸辣萝卜汤", 10, tags33, "汤羹"));

// 鲜香食府菜品 - 冰镇酸梅汤
        Map<String, Integer> tags34 = new HashMap<>();
        tags34.put("drink", 10);
        tags34.put("cold", 10);
        tags34.put("sour", 9);
        tags34.put("sweet", 8);             // 酸甜
        tags34.put("fruits", 8);            // 梅子
        tags34.put("digestive", 8);         // 消暑解腻
        tags34.put("vitamin", 7);
        dishes.add(new Dish(34, "冰镇酸梅汤", 8, tags34, "饮料"));

// 鲜香食府菜品 - 香煎猪排
        Map<String, Integer> tags35 = new HashMap<>();
        tags35.put("spicy", 7);
        tags35.put("meat", 10);             // 猪肉
        tags35.put("grilled", 9);
        tags35.put("high-protein", 9);
        tags35.put("high-fat", 8);
        tags35.put("western", 7);          // 西式风格
        dishes.add(new Dish(35, "香煎猪排", 13, tags35, "主菜"));

// 鲜香食府菜品 - 芒果慕斯
        Map<String, Integer> tags36 = new HashMap<>();
        tags36.put("sweet", 10);
        tags36.put("dessert", 10);
        tags36.put("fruits", 10);          // 芒果
        tags36.put("chilled", 10);         // 冷藏
        tags36.put("dairy", 8);            // 乳制品
        tags36.put("high-sugar", 9);
        tags36.put("french", 7);           // 法式风格
        dishes.add(new Dish(36, "芒果慕斯", 9, tags36, "甜点"));

// 鲜香食府菜品 - 玉米排骨汤
        Map<String, Integer> tags37 = new HashMap<>();
        tags37.put("soup", 9);
        tags37.put("vegetables", 8);       // 玉米
        tags37.put("meat", 7);
        tags37.put("sweet", 7);            // 玉米甜味
        tags37.put("calcium", 8);
        tags37.put("high-protein",-7);
        dishes.add(new Dish(37, "玉米排骨汤", 7, tags37, "汤羹"));

// 鲜香食府菜品 - 可乐鸡腿
        Map<String, Integer> tags38 = new HashMap<>();
        tags38.put("poultry", 10);        // 鸡腿
        tags38.put("sweet", 9);           // 可乐甜味
        tags38.put("braised", 9);
        tags38.put("collagen", 8);
        tags38.put("high-protein", 8);
        dishes.add(new Dish(38, "可乐鸡腿", 11, tags38, "主菜"));

// 鲜香食府菜品 - 抹茶曲奇
        Map<String, Integer> tags39 = new HashMap<>();
        tags39.put("sweet", 7);
        tags39.put("dessert", 9);
        tags39.put("baked", 10);
        tags39.put("tea", 9);             // 抹茶味
        tags39.put("high-carb", 8);
        tags39.put("japanese", 8);
        dishes.add(new Dish(39, "抹茶曲奇", 6, tags39, "甜点"));

// 鲜香食府菜品 - 菠菜鸡蛋汤
        Map<String, Integer> tags40 = new HashMap<>();
        tags40.put("soup", 9);
        tags40.put("vegetarian", 10);
        tags40.put("vegetables", 9);      // 菠菜
        tags40.put("egg", 8);
        tags40.put("iron", 9);            // 菠菜含铁
        tags40.put("vitamin", 9);
        tags40.put("chinese", 9);
        dishes.add(new Dish(40, "菠菜鸡蛋汤", 6, tags40, "汤羹"));

        return dishes;
    }

    // 将菜品列表转换为JSON数组
    private static String generateJsonOutput(List<Dish> mealPlan) {
        if (mealPlan == null || mealPlan.isEmpty()) {
            return "[]";
        }

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < mealPlan.size(); i++) {
            if (i > 0) {
                json.append(", ");
            }
            json.append("\"").append(mealPlan.get(i).name).append("\"");
        }
        json.append("]");
        return json.toString();
    }

    // 主系统流程
//    public static void main(String[] args) {
//        // 初始化菜品数据库
//        List<Dish> dishDatabase = initializeDishDatabase();
//
//        // 示例用户输入
//        String userInput = "我们一共4个人吃饭，我们都不吃素食。";
//
//        // 1. 解析用户输入
//        MealRequest request = parseMealRequest(userInput, dishDatabase);
//
//        // 2. 使用遗传算法生成推荐
//        GeneticMealRecommenderSystem recommender = new GeneticMealRecommenderSystem(request);
//        List<Dish> recommendedMeal = recommender.recommendMeal();
//
//        // 3. 生成JSON输出
//        String jsonOutput = generateJsonOutput(recommendedMeal);
//        System.out.println(jsonOutput);
//    }
}