package org.example;


import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.example.entity.CustomerService;
import java.util.HashSet;
import java.util.Set;

public class MainApp {
    public static void main(String[] args) {
        SessionFactory sessionFactory = null;

        try {
            sessionFactory = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .buildSessionFactory();

            System.out.println("=".repeat(50));
            System.out.println("ТЕСТИРОВАНИЕ СЕРВИСНЫХ МЕТОДОВ");
            System.out.println("=".repeat(50));

            // Создаем сервис
            CustomerService customerService = new CustomerService(sessionFactory);

            // Тест 1: Создание покупателя
            System.out.println("\n📋 ТЕСТ 1: Создание нового покупателя");
            customerService.createCustomer(
                    "Иван", "Иванов", "ivan@example.com",
                    "Россия", "Москва",
                    "ул. Примерная, 123", "Центральный", "79991234567",
                    (byte) 1  // ID магазина
            );

            // Тест 2: Возврат фильма
            System.out.println("\n📋 ТЕСТ 2: Возврат арендованного фильма");
            customerService.returnRentedFilm();

            // Тест 3: Аренда фильма с оплатой
            System.out.println("\n📋 ТЕСТ 3: Аренда фильма с оплатой");
            customerService.rentFilmWithPayment((short) 1, (byte) 1); // customer_id=1, staff_id=1

            // Тест 4: Добавление нового фильма
            System.out.println("\n📋 ТЕСТ 4: Добавление нового фильма");

            Set<Short> actorIds = new HashSet<>();
            actorIds.add((short) 1);
            actorIds.add((short) 2);
            actorIds.add((short) 3);

            Set<Byte> categoryIds = new HashSet<>();
            categoryIds.add((byte) 1);
            categoryIds.add((byte) 2);

            customerService.addNewFilm(
                    "Новый блокбастер 2024",
                    "Захватывающий фильм о приключениях",
                    2024,
                    (byte) 1,     // language_id
                    actorIds,     // актеры
                    categoryIds,  // категории
                    (byte) 1      // store_id
            );

            System.out.println("\n" + "=".repeat(50));
            System.out.println("✅ ВСЕ ТЕСТЫ ЗАВЕРШЕНЫ!");
            System.out.println("=".repeat(50));

        } catch (Exception e) {
            System.err.println("❌ КРИТИЧЕСКАЯ ОШИБКА:");
            e.printStackTrace();
        } finally {
            if (sessionFactory != null) {
                sessionFactory.close();
            }
        }
    }
}