package ejercicios.ejercicioslambda;

import java.util.*;

enum Company {
    HONDA, TOYOTA, FORD, NISSAN
}

record Car(Company company, int year, double price, String type) {
    public String toString() {
        return "(" + company + " " + year + ")";
    }
}

class CarMall {
    List<Car> cars = new ArrayList<>();

    CarMall() {
        cars.add(new Car(Company.HONDA, 2012, 9000.0, "HATCH"));
        cars.add(new Car(Company.HONDA, 2018, 17000.0, "SEDAN"));
        cars.add(new Car(Company.TOYOTA, 2014, 19000.0, "SUV"));
        cars.add(new Car(Company.FORD, 2014, 13000.0, "SPORTS"));
        cars.add(new Car(Company.NISSAN, 2017, 8000.0, "SUV"));
    }

    List<Car> showCars(CarFilter cf) {
        ArrayList<Car> carsToShow = new ArrayList<>();
        for (Car c : cars) {
            if (cf.showCar(c))
                carsToShow.add(c);
        }
        return carsToShow;
    }
}

@FunctionalInterface
interface CarFilter {
    boolean showCar(Car c);
}

public class TestClass {
    public static void main() {
        CarMall cm = new CarMall();
        CarFilter cf = new CompanyFilter(Company.HONDA);
        List<Car> carsByCompany = cm.showCars(cf);

        List<Car> carsByNameLambda = cm.showCars(c -> c.company() == Company.FORD);

        List<Car> carsByYear = cm.showCars(c -> c.year() >= 2015);

        List<Car> carsByType = cm.showCars(new TypeFilter("SUV"));

        /**
         * List<Car> carsByPrice = cm.showCars(
         * new CarFilter() {
         * 
         * @Override
         *           public boolean showCar(Car c) {
         *           return c.price() >= 10000.0;
         *           }
         *           });
         */

        List<Car> carsByPrice = cm.showCars(c -> c.price() >= 10000.0);

        System.out.println(carsByNameLambda);
        System.out.println(carsByCompany);
        System.out.println(carsByYear);
        System.out.println(carsByPrice);
        System.out.println(carsByType);

    }
}

class CompanyFilter implements CarFilter {
    private final Company company;

    public CompanyFilter(Company c) {
        this.company = c;
    }

    public boolean showCar(Car c) {
        return company == c.company();
    }
}

class TypeFilter implements CarFilter {
    private final String type;

    public TypeFilter(String type) {
        this.type = type;
    }

    public boolean showCar(Car c) {
        return type.equals(c.type());
    }
}
