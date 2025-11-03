import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;

public
class S33534Project01 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("========================== Witaj w testerze wydajnosc Kolekcji w Javie =========================");
        System.out.println("Wybieraj opcje wpisując odpowiadające im cyfry");
        Data_Type dataType ;
        Collection_Type collection_type ;
        long count;
        Test_Type test_type ;
        Result_Type result_type ;
        try {
            dataType = enum_select(Data_Type.class,sc,"Wybierz typ danych :");
            Element_Count element_count = enum_select(Element_Count.class,sc,"Wybierz ilosc wygenerowanych danych :");
            count = (element_count.get_Count()== -1) ? PromptCustom(sc) : element_count.get_Count();
            collection_type = enum_select(Collection_Type.class,sc,"Wybierz typ Kolekcji :");
            test_type = enum_select(Test_Type.class,sc,"Wybierz test: ");
            result_type = enum_select(Result_Type.class,sc,"Wybierz metodę wyświetlania: ");
        } catch (InvalidOptionException e) {
            throw new UnsupportedOperationException(e);
        }

        switch (dataType){
            case INTEGER -> exevute_test(sc,test_type,dataType,collection_type,result_type,count,Integer.class);
            case DOUBLE -> exevute_test(sc,test_type,dataType,collection_type,result_type,count,Double.class);
            case PERSON -> exevute_test(sc,test_type,dataType,collection_type,result_type,count,Person.class);
            case MY_COLOR -> exevute_test(sc,test_type,dataType,collection_type,result_type,count,MyColor.class);
            case CAR -> exevute_test(sc,test_type,dataType,collection_type,result_type,count,Car.class);
            case FRIDGE -> exevute_test(sc,test_type,dataType,collection_type,result_type,count,Fridge.class);
        }
    }
    private static <T extends Enum<T>> T enum_select(Class<T> Enumtype , Scanner sc , String label )
            throws InvalidOptionException
    {
        System.out.println(label);
        T[] values = Enumtype.getEnumConstants();
        System.out.print("( ");
        for (int i = 0; i < values.length; i++) {
            System.out.print(i +"-> "+ values[i]+" ");
        }
        System.out.println(")");
        int selection = sc.nextInt();
        if (selection < 0 || selection >= values.length) {
            throw new InvalidOptionException(Integer.toString(selection));
        }
        return values[selection];
    }
    private static long PromptCustom(Scanner sc) throws InvalidOptionException {
        long count ;
        System.out.print("Podaj swoją wartość (większą od 0 oraz mniejszą niż 100,000,000): ");
        count = sc.nextLong();
        if (count < 0 || count > 100_000_000L) {
            throw new InvalidOptionException(Long.toString(count));
        }
        return count;
    }
    private static <T extends Comparable<T>> void exevute_test(Scanner sc, Test_Type test_type,Data_Type dataType,
                                                               Collection_Type collection_type,
                                                               Result_Type result_type,long count,Class<T> class_type){
        Collection<T> collection = switch (collection_type){
            case ARRAY_LIST -> new ArrayList<>();
            case LINKED_LIST -> new LinkedList<>();
            case HASH_SET -> new HashSet<>();
            case TREE_SET -> new TreeSet<>();
        };
        Test_Executor<T> test_executor = new Test_Executor<>(test_type,dataType,collection_type,count);
        Stream<T> stream = Test_Data_Generator.getGenerator(dataType).generate(count).map(class_type::cast);
        Test_Result result = test_executor.test(collection,stream);
        if(result_type == Result_Type.CLI){
            new CLI_Writer().present(result);
        }else {
            System.out.print("Podaj nazwę pliku CSV: ");
            String filename = sc.next();
            new CSV_Writer(filename,test_type).present(result);
        }
    }

}

class Person implements Comparable<Person>{
    int birth_date;
    String name;
    Person(int birth_date, String name){
        this.birth_date = birth_date;
        this.name = name;
    }
    @Override
    public int hashCode() {
        return name.hashCode()+31*birth_date;
    }
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Person p))return false;
        return name.equals(p.name) && birth_date == p.birth_date;
    }
    @Override
    public int compareTo(Person o) {
        return Integer.compare(this.birth_date, o.birth_date);
    }
    @Override
    public String toString() {
        return "("+ this.name + ", " + this.birth_date+")";
    }
}
class MyColor implements Comparable<MyColor>{
    int red;
    int green;
    int blue;
    int sum;
    MyColor(int red, int green, int blue){
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.sum = red + green + blue;
    }
    @Override
    public int compareTo(MyColor o) {
        return Integer.compare(this.sum, o.sum);
    }
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof MyColor p))return false;
        return red == p.red && green == p.green && blue == p.blue;
    }
    @Override
    public int hashCode() {
        return 31*red+17*green+blue;
    }
    @Override
    public String toString() {
        return "(r:" + this.red + ",g:" + this.green + ",b:" + this.blue + ") Sum: " + this.sum;
    }
}
class Car implements Comparable<Car>{
    String color;
    String brand;
    int year_of_production;
    long Vin_number;
    Car(String color, String brand, int year_of_production, long Vin_number){
        this.color = color;
        this.brand = brand;
        this.year_of_production = year_of_production;
        this.Vin_number = Vin_number;
    }
    @Override
    public int compareTo(Car o) {
        return Integer.compare(this.year_of_production, o.year_of_production);
    }
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Car p))return false;
        return this.year_of_production == p.year_of_production && this.color.equals(p.color) && this.brand.equals(p.brand) && this.Vin_number == p.Vin_number;
    }
    @Override
    public int hashCode() {
        return Objects.hash(this.year_of_production, this.color, this.brand, this.Vin_number);
    }
    @Override
    public String toString() {
        return "("+this.brand + ", " + this.color + ", " + this.year_of_production + ", VN" + this.Vin_number + ")";
    }
}
class Fridge implements Comparable<Fridge>{
    String brand;
    String color;
    int serial_number;
    int energy_efficiency;
    Fridge(String brand, String color, int serial_number, int energy_efficiency){
        this.brand = brand;
        this.color = color;
        this.serial_number = serial_number;
        this.energy_efficiency = energy_efficiency;
    }
    @Override
    public int compareTo(Fridge o) {
        return Integer.compare(this.energy_efficiency ,o.energy_efficiency);
    }
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Fridge p))return false;
        return this.serial_number==p.serial_number && this.brand.equals(p.brand) && this.color.equals(p.color);
    }
    @Override
    public int hashCode() {
        return this.serial_number + this.brand.hashCode() + this.color.hashCode();
    }
    @Override
    public String toString() {
        return "("+this.brand + ", " + this.color + ", SN" + this.serial_number +", " + this.energy_efficiency + "kW/1000h)";
    }
}
enum Data_Type{
    INTEGER{
        @Override
        public String toString() {return "Integer";}

    },
    DOUBLE{
        @Override
        public String toString() {return "Double";}
    },
    PERSON{
        @Override
        public String toString() {return "Person";}
    },
    MY_COLOR{
        @Override
        public String toString() {return "MyColor";}
    },
    CAR{
        @Override
        public String toString() {return "Car";}
    },
    FRIDGE{
        @Override
        public String toString() {return "Fridge";}
    }
}
enum Element_Count{
    C_100(100){
        @Override
        public String toString() {
            return "100";
        }
    },
    C_500(500){
        @Override
        public String toString() {
            return "500";
        }
    },
    C_1000(1000){
        @Override
        public String toString() {
            return "1000";
        }
    },
    C_10000(10000){
        @Override
        public String toString() {
            return "10_000";
        }
    },
    C_Custom(-1){
        @Override
        public String toString() {
            return "Twoja własna Wartość";
        }
    };
    final long value;
    Element_Count(long value){this.value = value;}
    public long get_Count (){ return value;}
}
enum Collection_Type{
    ARRAY_LIST{
        @Override
        public String toString() {return "ArrayList";}
    },
    LINKED_LIST{
        @Override
        public String toString() {return "LinkedList";}
    },
    HASH_SET{
        @Override
        public String toString() {return "HashSet";}
    },
    TREE_SET{
        @Override
        public String toString() {return "TreeSet";}
    }
}
enum Test_Type{
    READ_BY_INDEX{
        @Override
        public String toString() {return "Odczyt Po Indeksie";}
    },
    SEARCH{
        @Override
        public String toString() {return "Wyszukanie Elementu";}
    },
    INSERT_DELETE{
        @Override
        public String toString() {return "Częstotliwość Wstawiania/Usuwania";}
    },
    CONTAINS{
        @Override
        public String toString() {return "Sprawdzenie Istnia Elementu";}
    }
}
enum Result_Type{
    CLI{
        @Override
        public String toString() {return "Konsola";}
    },
    CSV{
        @Override
        public String toString() {return "Plik Csv";}
    }
}
class Int_Data_Generator implements Data_Generator<Integer>{
    private final Random random = new Random();
    @Override
    public Stream<Integer> generate(long count) {
        return Stream.generate(random::nextInt).limit(count);
    }
}
class Double_Data_Generator implements Data_Generator<Double>{
    private final Random random = new Random();
    @Override
    public Stream<Double> generate(long count) {
        return Stream.generate(random::nextDouble).limit(count);
    }
}
class Person_Data_Generator implements Data_Generator<Person>{
    private final Random random = new Random();
    private final String[] names = {"Michael", "Bob","Alice", "John", "Allan","Max","Emily","Evan"};
    @Override
    public Stream<Person> generate(long count) {
        return Stream.generate(() ->new Person(random.nextInt(2000,2025),
                names[random.nextInt(0,names.length)])).limit(count);
    }
}
class MyColor_Data_Generator implements Data_Generator<MyColor>{
    private final Random random = new Random();
    @Override
    public Stream<MyColor> generate(long count) {
        return Stream.generate(() -> new MyColor(random.nextInt(0,256),
                random.nextInt(0,256),
                random.nextInt(0,256))).limit(count);
    }
}
class Car_Data_Generator implements Data_Generator<Car>{
    private final Random random = new Random();
    private final String[] colors = {"red","green","blue","yellow","black","white"};
    private final String[] brand = {"BMW","Mercedes Benz","Mini","Volkswagen","Seat","Audi","Skoda"};
    @Override
    public Stream<Car> generate(long count) {
        return Stream.generate(() -> new Car(colors[random.nextInt(0,colors.length)],
                brand[random.nextInt(0,brand.length)],
                random.nextInt(1990,2025),
                random.nextLong(1111111111111L,9999999999999L))).limit(count);

    }
}
class Fridge_Data_Generator implements Data_Generator<Fridge>{
    private final Random random = new Random();
    private final String[] colors = {"red","green","blue","yellow","black","white","inox","grey"};
    private final String[] brand = {"Samsung","LG","Whirlpool","Beko","Amica","Miele","Goreje"};
    @Override
    public Stream<Fridge> generate(long count) {
        return Stream.generate(() -> new Fridge(brand[random.nextInt(0,brand.length)],
                colors[random.nextInt(0,colors.length)],
                random.nextInt(100000,999999),
                random.nextInt(50,550))).limit(count);
    }
}
class Test_Data_Generator {
    public static <T> Data_Generator<T>  getGenerator(Data_Type type) {
        return switch (type){
            case INTEGER -> (Data_Generator<T>) new Int_Data_Generator();
            case DOUBLE -> (Data_Generator<T>) new Double_Data_Generator();
            case PERSON -> (Data_Generator<T>) new Person_Data_Generator();
            case MY_COLOR -> (Data_Generator<T>) new MyColor_Data_Generator();
            case CAR -> (Data_Generator<T>) new Car_Data_Generator();
            case FRIDGE -> (Data_Generator<T>) new Fridge_Data_Generator();
        };
    }
}
class Test_Executor<T extends Comparable<T>>{
    private final Test_Type Test_type;
    private final Data_Type Data_Type;
    private final Collection_Type Collection_Type;
    private final long count;
    public Test_Executor(Test_Type Test_type, Data_Type dataType, Collection_Type collectionType,long count) {
        this.Test_type = Test_type;
        this.Data_Type = dataType;
        this.Collection_Type = collectionType;
        this.count = count;
    }
    public Test_Result test(Collection<T> collection, Stream<T> stream) {
        List<T> elements = stream.toList();
        long addTime = new Add_remove_for_Test<T>().addtime(elements,collection);
        Test_data data = new Test_data(Test_type,Data_Type,Collection_Type,count);
        return switch (Test_type){
            case SEARCH -> new Search_time_Test<T>().run(collection,elements,data,addTime);
            case READ_BY_INDEX -> new Read_by_index_Test<T>().run(collection,elements,data,addTime);
            case CONTAINS -> new Contains_Test<T>().run(collection,elements,data,addTime);
            case INSERT_DELETE -> new Insert_remove_freq_Test<T>().run(collection,elements,data,addTime);
        };
    }
}
class Test_data{
    public final Test_Type Test_type;
    public final Data_Type Data_Type;
    public final Collection_Type Collection_Type;
    public final long count;
    public Test_data(Test_Type Test_type, Data_Type dataType, Collection_Type collectionType, long count) {
        this.Test_type = Test_type;
        this.Data_Type = dataType;
        this.Collection_Type = collectionType;
        this.count = count;
    }
}
class Add_remove_for_Test<T>{
    public long addtime(List<T> list,Collection<T> collection){
        long startTime = System.nanoTime();
        for (T element : list) {
            collection.add(element);
        }
        long stopTime = System.nanoTime();
        return stopTime - startTime;
    }
    public long removetime(List<T> list,Collection<T> collection){
        collection.clear();
        collection.addAll(list);
        long startTime = System.nanoTime();
        Iterator<T> iterator = collection.iterator();
        while (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
        long stopTime = System.nanoTime();
        return stopTime - startTime;
    }
}
class Search_time_Test <T extends Comparable<T>> implements Performance_Test<T> {
    @Override
    public Test_Result run(Collection<T> collection, List<T> list, Test_data data,long addTime) {
        T elementToSearch = list.get(list.size()/2);
        int index = 0;
        long startTime = System.nanoTime();
        if (collection instanceof List<T> x) {
            Collections.sort(x);
            index += Collections.binarySearch(x,elementToSearch);

        } else {
            for(T element : collection){
                if(element.equals(elementToSearch)){
                    index += element.hashCode();
                }
            }
        }
        long stopTime = System.nanoTime();
        long searchTime = stopTime - startTime;
        if(index > 0){System.out.print(" ");}
        long removeTime = new Add_remove_for_Test<T>().removetime(list,collection);
        return new Test_Result(data.Collection_Type,data.Test_type,data.Data_Type,data.count,
                addTime,removeTime,
                searchTime,0,0);
    }
}
class Read_by_index_Test<T> implements Performance_Test<T> {
    @Override
    public Test_Result run(Collection<T> collection, List<T> list, Test_data data,long addTime) {
        T element = null;
        long startTime = System.nanoTime();
        if(!(collection instanceof List<T> x)){
            throw new UnsupportedOperationException("Odczyt po indeksie tylko dla List");
        }
        for (int i = 0; i < collection.size(); i++) {
            element = x.get(i);
        }
        long stopTime = System.nanoTime();
        long searchTime = stopTime - startTime;
        if(x.contains(element)){System.out.print(" ");}
        long removeTime = new Add_remove_for_Test<T>().removetime(list,collection);
        return new Test_Result(data.Collection_Type,data.Test_type,data.Data_Type,data.count,
                addTime,removeTime,
                searchTime,0,0);
    }
}
class Contains_Test<T> implements Performance_Test<T> {
    @Override
    public Test_Result run(Collection<T> collection, List<T> list, Test_data data, long addTime) {
        int x = 0;
        T elementToSearch = list.get(list.size()/2);
        long startTime = System.nanoTime();
        if(collection.contains(elementToSearch)){x+=elementToSearch.hashCode();}
        long stopTime = System.nanoTime();
        long searchtime = stopTime - startTime;
        if(x == elementToSearch.hashCode()){System.out.print(" ");}
        long removeTime = new Add_remove_for_Test<T>().removetime(list,collection);
        return new Test_Result(data.Collection_Type,data.Test_type,data.Data_Type,data.count,
                addTime,removeTime,
                searchtime,0,0);
    }
}
class Insert_remove_freq_Test<T> implements Performance_Test<T> {
    @Override
    public Test_Result run(Collection<T> collection, List<T> list, Test_data data , long addTime) {
        long removeTime = new Add_remove_for_Test<T>().removetime(list,collection);
        double addFrequency = (list.size()* 1_000_000_000.0)/addTime;
        double removeFrequency = (list.size()* 1_000_000_000.0)/removeTime;
        return new Test_Result(data.Collection_Type,data.Test_type,data.Data_Type,data.count,
                addTime,removeTime,0,addFrequency,removeFrequency);
    }
}
class Test_Result{
    private final Collection_Type collectionType;
    private final Test_Type test;
    private final Data_Type data;
    private final long count;
    private final long addTime;
    private final long removeTime;
    private final long searchTime;
    private final double addFrequency;
    private final double removeFrequency;
    public Test_Result(Collection_Type ct,Test_Type t,Data_Type d,long count,long add,long remove,long search,double addFrequency,double removeFrequency){
        this.collectionType = ct;
        this.test = t;
        this.data = d;
        this.count = count;
        this.addTime = add;
        this.removeTime = remove;
        this.searchTime = search;
        this.addFrequency = addFrequency;
        this.removeFrequency = removeFrequency;
    }
    public void printCLI(){
        System.out.printf("Dane: %s | Ilość danych: %d | Kolekcja: %s | Test: %s %n",data,count,collectionType,test);
        System.out.printf("Czas dodawania: %d ns%n",addTime);
        System.out.printf("Czas usuwania: %d ns%n",removeTime);
        if (test == Test_Type.INSERT_DELETE) {
            System.out.printf("Częstotliwość dodawania: %.2f operacji/s%n",addFrequency);
            System.out.printf("Częstotliwość usuwania: %.2f operacji/s%n",removeFrequency);
        }else {
            System.out.printf("Czas wyszukiwania/odczytu: %d ns%n",searchTime);
        }
    }
    public String printCSV(){
        if(test != Test_Type.INSERT_DELETE) {
            return String.format("%s;%d;%s;%s;%d;%d;%d",
                    data, count, collectionType,test,
                    addTime, removeTime, searchTime);
        }else {
            return String.format("%s;%d;%s;%s;%d;%d;%.2f;%.2f",
                    data,count,collectionType,test,
                    addTime,removeTime,addFrequency,removeFrequency);
        }
    }
}
class CLI_Writer implements Result_Present {
    @Override
    public void present(Test_Result results) {
        System.out.println("================================= Wynik testu =======================================");
        results.printCLI();
        System.out.println("==================================================================================");
    }
}
class CSV_Writer implements Result_Present{
    private final String path;
    private final Test_Type test;
    public CSV_Writer(String path , Test_Type test){
        this.path = path;
        this.test = test;
    }
    @Override
    public void present(Test_Result results){
        try(FileWriter fw = new FileWriter(path)) {
            fw.write("Dane;Ilość_Danych;Kolekcja;Test;Czas_Dodawania;Czas_Usuwania;"+
                    (test != Test_Type.INSERT_DELETE ? "Czas_wyszukiwania/odczytu" : "Częstotliwość_dodawania;Częstotliwość_usuwania")+"\n");
            fw.write(results.printCSV()+"\n");
            System.out.println("Wynik został zapisany do: "+path);
        } catch (IOException e) {
            System.err.println("Błąd zapisu do .csv"+ e.getMessage());
        }
    }
}
interface Data_Generator<T>{
    Stream<T> generate(long count);
}
interface Performance_Test<T>{
    Test_Result run(Collection<T> collection, List<T> list, Test_data data,long addTime);
}
interface  Result_Present{
    void present(Test_Result result);
}
class InvalidOptionException extends Exception{
    public InvalidOptionException(String option){
        super("Nieodpowiedni wybór: "+ option);
    }
}