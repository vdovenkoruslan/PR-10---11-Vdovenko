import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;


public class CollectionsAndStreamsDemo {


    static class Product {
        private static final Random RANDOM = new Random();
        private final int id;
        private final String name;
        private final double price;
        private final String category;
        private final int stock;

        public Product(int id) {
            this.id = id;
            this.name = "Product_" + id;
            this.price = 10.0 + (990.0 * RANDOM.nextDouble()); 
            String[] categories = {"Electronics", "Books", "Clothing", "Food", "Toys"};
            this.category = categories[RANDOM.nextInt(categories.length)];
            this.stock = RANDOM.nextInt(200) + 1; 
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public String getCategory() { return category; }
        public int getStock() { return stock; }

        @Override
        public String toString() {
            return String.format("Product{id=%d, name='%s', price=%.2f, category='%s', stock=%d}", id, name, price, category, stock);
        }


        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Product product = (Product) o;
            return id == product.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }


    private static final int RECORD_COUNT = 1500;
    private static final List<Product> ALL_PRODUCTS = generateProducts(RECORD_COUNT);

    // Обґрунтування вибору колекцій
    /*
     * List (ArrayList): Вибрано **ArrayList** через його високу швидкість доступу до елементів за індексом ($O(1)$)
     * та швидке додавання в кінець. Ідеально підходить для початкового завантаження та послідовної обробки (Streams).
     *
     * Set (HashSet): Вибрано **HashSet** для забезпечення унікальності об'єктів Product за їхнім id
     * та швидких операцій додавання/пошуку ($O(1)$) у середньому.
     *
     * Map (HashMap): Вибрано **HashMap** для швидкого доступу до об'єкта Product за його унікальним ключем (id).
     * Забезпечує практично миттєвий пошук ($O(1)$).
     */

    private static List<Product> productList = new ArrayList<>(ALL_PRODUCTS);
    private static Set<Product> productSet = new HashSet<>(ALL_PRODUCTS);
    private static Map<Integer, Product> productMap = ALL_PRODUCTS.stream()
            .collect(Collectors.toMap(Product::getId, p -> p));

    private static List<Product> generateProducts(int count) {
        List<Product> products = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            products.add(new Product(i));
        }
        return products;
    }


    public static void processStreams() {
        System.out.println("--- 3. Обробка даних за допомогою Streams API ---");


        List<Product> expensiveAndLowStock = productList.stream()
                .filter(p -> p.getPrice() > 500.00 && p.getStock() < 50)
                .collect(Collectors.toList());
        System.out.println("1. Фільтрація (Дорогі та з малим залишком): " + expensiveAndLowStock.size() + " продуктів.");


        List<String> productNames = productList.stream()
                .map(Product::getName)
                .collect(Collectors.toList());
        System.out.println("2. Мапінг (Отримано список назв): " + productNames.size() + " назв.");


        Map<String, List<Product>> productsByCategory = productList.stream()
                .collect(Collectors.groupingBy(Product::getCategory));
        System.out.println("3. Групування (За категорією): " + productsByCategory.size() + " унікальних категорій.");


        Map<String, Double> averagePriceByCategory = productList.stream()
                .collect(Collectors.groupingBy(Product::getCategory,
                        Collectors.averagingDouble(Product::getPrice)));
        System.out.println("4. Агрегування (Середня ціна 'Books'): " +
                String.format("%.2f", averagePriceByCategory.getOrDefault("Books", 0.0)));


        Optional<Product> mostExpensive = productList.stream()
                .max(Comparator.comparingDouble(Product::getPrice));
        mostExpensive.ifPresent(p -> System.out.println("5. Агрегування (Найдорожчий): " + p.getName() + " - " + String.format("%.2f", p.getPrice())));
    }


    public static void useOptional() {
        System.out.println("\n--- 4. Демонстрація Optional ---");


        int existingId = 101;
        Optional<Product> existingProduct = findProductById(existingId);
        System.out.print("Пошук ID " + existingId + ": ");
        existingProduct.ifPresentOrElse(
                p -> System.out.println("Знайдено: " + p.getName()),
                () -> System.out.println("Не знайдено.")
        );


        int missingId = 9999;
        Optional<Product> missingProduct = findProductById(missingId);
        System.out.print("Пошук ID " + missingId + ": ");


        Product safeProduct = missingProduct.orElseGet(() -> {
            System.out.print("Не знайдено. Повернення Product за замовчуванням. ");
            return new Product(-1); 
        });
        System.out.println("Отримано: " + safeProduct.getName());
    }

    private static Optional<Product> findProductById(int id) {
        return Optional.ofNullable(productMap.get(id));
    }


    public static void runBenchmarks() {
        System.out.println("\n--- 5. & 6. Прості Бенчмарки та Результати ---");
        int NUM_OPERATIONS = 50000;
        int TEST_SIZE = 10000;
        List<Product> products = generateProducts(TEST_SIZE); 


        System.out.println("\nТестування List (ArrayList vs LinkedList) - " + NUM_OPERATIONS + " операцій:");
        List<Product> arrayList = new ArrayList<>(products);
        List<Product> linkedList = new LinkedList<>(products);

        long timeArrayListInsert = measureTime(() -> arrayList.add(TEST_SIZE / 2, new Product(0)), NUM_OPERATIONS);
        long timeLinkedListInsert = measureTime(() -> linkedList.add(TEST_SIZE / 2, new Product(0)), NUM_OPERATIONS);

        System.out.printf("  Вставка (в середину):%n");
        System.out.printf("    ArrayList: %d ms%n", timeArrayListInsert);
        System.out.printf("    LinkedList: %d ms%n", timeLinkedListInsert);

        long timeArrayListGet = measureTime(() -> arrayList.get(TEST_SIZE / 2), NUM_OPERATIONS);
        long timeLinkedListGet = measureTime(() -> linkedList.get(TEST_SIZE / 2), NUM_OPERATIONS);

        System.out.printf("  Читання (за індексом в середині):%n");
        System.out.printf("    ArrayList: %d ms%n", timeArrayListGet);
        System.out.printf("    LinkedList: %d ms%n", timeLinkedListGet);


        System.out.println("\nТестування Map (HashMap vs TreeMap) - " + NUM_OPERATIONS + " операцій:");
        Map<Integer, Product> hashMap = products.stream().collect(Collectors.toMap(Product::getId, p -> p));
        Map<Integer, Product> treeMap = new TreeMap<>(hashMap);
        Random random = new Random();

        long timeHashMapPut = measureTime(() -> hashMap.put(random.nextInt(TEST_SIZE), new Product(0)), NUM_OPERATIONS);
        long timeTreeMapPut = measureTime(() -> treeMap.put(random.nextInt(TEST_SIZE), new Product(0)), NUM_OPERATIONS);

        System.out.printf("  Додавання/Заміна (put):%n");
        System.out.printf("    HashMap: %d ms%n", timeHashMapPut);
        System.out.printf("    TreeMap: %d ms%n", timeTreeMapPut);

        long timeHashMapGet = measureTime(() -> hashMap.get(random.nextInt(TEST_SIZE)), NUM_OPERATIONS);
        long timeTreeMapGet = measureTime(() -> treeMap.get(random.nextInt(TEST_SIZE)), NUM_OPERATIONS);

        System.out.printf("  Читання (get):%n");
        System.out.printf("    HashMap: %d ms%n", timeHashMapGet);
        System.out.printf("    TreeMap: %d ms%n", timeTreeMapGet);
    }


    private static long measureTime(Runnable operation, int iterations) {
        long startTime = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            operation.run();
        }
        long endTime = System.nanoTime();
        return TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
    }

    public static void main(String[] args) {
        processStreams();
        useOptional();
        runBenchmarks();
    }
}