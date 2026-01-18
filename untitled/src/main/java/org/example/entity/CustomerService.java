package org.example.entity;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.example.entity.*;
import java.math.BigDecimal;
import java.time.Year;
import java.time.LocalDateTime;
import java.util.*;

public class CustomerService {
    private final SessionFactory sessionFactory;

    public CustomerService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    // ========== МЕТОД 1: Создание покупателя ==========
    /**
     * Транзакционный метод создания нового покупателя со всеми зависимыми полями.
     * Создает цепочку: Country → City → Address → Customer
     */
    public Customer createCustomer(String firstName, String lastName, String email,
                                   String countryName, String cityName,
                                   String addressLine, String district, String phone,
                                   Byte storeId) {

        Session session = null;
        Transaction transaction = null;

        try {
            session = sessionFactory.openSession();
            transaction = session.beginTransaction();

            // 1. Создаем или находим страну
            Country country = findOrCreateCountry(session, countryName);

            // 2. Создаем или находим город
            City city = findOrCreateCity(session, cityName, country);

            // 3. Создаем адрес
            Address address = new Address(addressLine, district, city, phone);
            session.persist(address);

            // 4. Находим магазин
            Store store = session.get(Store.class, storeId);
            if (store == null) {
                throw new IllegalArgumentException("Магазин с ID " + storeId + " не найден");
            }

            // 5. Создаем покупателя
            Customer customer = new Customer();
            customer.setFirstName(firstName);
            customer.setLastName(lastName);
            customer.setEmail(email);
            customer.setAddress(address);
            customer.setStore(store);
            customer.setActive(true);
            customer.setCreateDate(LocalDateTime.now());

            session.persist(customer);
            transaction.commit();

            System.out.println("✅ Покупатель создан: " + customer.getId());
            return customer;

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Ошибка при создании покупателя", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    // ========== МЕТОД 2: Возврат арендованного фильма ==========
    /**
     * Транзакционный метод возврата ранее арендованного фильма.
     * Покупателя и аренду выбирает произвольные.
     * Рейтинг фильма не пересчитывается.
     */
    public Rental returnRentedFilm() {
        Session session = null;
        Transaction transaction = null;

        try {
            session = sessionFactory.openSession();
            transaction = session.beginTransaction();

            // Находим активную аренду (без return_date)
            Rental activeRental = session.createQuery(
                            "FROM Rental r WHERE r.returnDate IS NULL ORDER BY r.rentalDate DESC", Rental.class)
                    .setMaxResults(1)
                    .uniqueResult();

            if (activeRental == null) {
                System.out.println("⚠️  Нет активных аренд для возврата.");
                transaction.rollback();
                return null;
            }

            System.out.println("📌 Возврат аренды ID: " + activeRental.getId() +
                    ", Фильм: " + activeRental.getInventory().getFilm().getTitle());

            // Устанавливаем дату возврата
            activeRental.setReturnDate(LocalDateTime.now());
            activeRental.setLastUpdate(LocalDateTime.now());

            session.merge(activeRental);
            transaction.commit();

            System.out.println("✅ Фильм возвращен. Дата возврата: " + activeRental.getReturnDate());
            return activeRental;

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Ошибка при возврате фильма", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    // ========== МЕТОД 3: Аренда фильма с оплатой ==========
    /**
     * Покупатель арендует инвентарь в магазине с оплатой у продавца.
     * Проверяет доступность инвентаря (последняя аренда должна быть возвращена).
     */
    public Rental rentFilmWithPayment(Short customerId, Byte staffId) {
        Session session = null;
        Transaction transaction = null;

        try {
            session = sessionFactory.openSession();
            transaction = session.beginTransaction();

            // 1. Находим доступный инвентарь
            String hql = "FROM Inventory i WHERE i.id NOT IN " +
                    "(SELECT r.inventory.id FROM Rental r WHERE r.returnDate IS NULL) " +
                    "ORDER BY i.id";
            Inventory availableInventory = session.createQuery(hql, Inventory.class)
                    .setMaxResults(1)
                    .uniqueResult();

            if (availableInventory == null) {
                System.out.println("⚠️  Нет доступного инвентаря для аренды.");
                transaction.rollback();
                return null;
            }

            // 2. Находим покупателя и сотрудника
            Customer customer = session.get(Customer.class, customerId);
            Staff staff = session.get(Staff.class, staffId);

            if (customer == null || staff == null) {
                System.out.println("⚠️  Покупатель или сотрудник не найдены.");
                transaction.rollback();
                return null;
            }

            BigDecimal rentalRate = availableInventory.getFilm().getRentalRate();
            System.out.println("📌 Аренда для: " + customer.getFirstName() +
                    ", Фильм: " + availableInventory.getFilm().getTitle() +
                    ", Стоимость: " + rentalRate);

            // 3. Создаем аренду
            Rental rental = new Rental();
            rental.setRentalDate(LocalDateTime.now());
            rental.setInventory(availableInventory);
            rental.setCustomer(customer);
            rental.setStaff(staff);
            rental.setLastUpdate(LocalDateTime.now());

            session.persist(rental);

            // 4. Создаем платеж
            Payment payment = new Payment();
            payment.setCustomer(customer);
            payment.setStaff(staff);
            payment.setRental(rental);
            payment.setAmount(rentalRate);
            payment.setPaymentDate(LocalDateTime.now());
            payment.setLastUpdate(LocalDateTime.now());

            session.persist(payment);

            transaction.commit();

            System.out.println("✅ Аренда создана. ID: " + rental.getId());
            System.out.println("✅ Платеж создан. Сумма: " + payment.getAmount());

            return rental;

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Ошибка при аренде фильма", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    // ========== МЕТОД 4: Добавление нового фильма ==========
    /**
     * Создание нового фильма со всеми связями и делаем его доступным для аренды.
     */
    public Film addNewFilm(String title, String description, Integer releaseYear,
                           Byte languageId, Set<Short> actorIds,
                           Set<Byte> categoryIds, Byte storeId) {

        Session session = null;
        Transaction transaction = null;

        try {
            session = sessionFactory.openSession();
            transaction = session.beginTransaction();

            // 1. Находим язык
            Language language = session.get(Language.class, languageId);
            if (language == null) {
                System.out.println("⚠️  Язык с ID " + languageId + " не найден.");
                transaction.rollback();
                return null;
            }

            // 2. Находим актеров
            Set<Actor> actors = new HashSet<>();
            for (Short actorId : actorIds) {
                Actor actor = session.get(Actor.class, actorId);
                if (actor != null) actors.add(actor);
            }

            // 3. Находим категории
            Set<Category> categories = new HashSet<>();
            for (Byte categoryId : categoryIds) {
                Category category = session.get(Category.class, categoryId);
                if (category != null) categories.add(category);
            }

            // 4. Находим магазин
            Store store = session.get(Store.class, storeId);
            if (store == null) {
                System.out.println("⚠️  Магазин с ID " + storeId + " не найден.");
                transaction.rollback();
                return null;
            }

            // 5. Создаем фильм
            Film film = new Film();
            film.setTitle(title);
            film.setDescription(description);
            film.setReleaseYear(Year.of(releaseYear));
            film.setLanguage(language);
            film.setRentalDuration((byte) 5);
            film.setRentalRate(new BigDecimal("3.99"));
            film.setLength((short) 120);
            film.setReplacementCost(new BigDecimal("15.99"));
            film.setRating("PG-13");
            film.setSpecialFeatures("Trailers,Commentaries");
            film.setLastUpdate(LocalDateTime.now());
            film.setActors(actors);
            film.setCategories(categories);

            session.persist(film);

            // 6. Создаем film_text
            FilmText filmText = new FilmText();
            filmText.setFilm(film);
            filmText.setTitle(title);
            filmText.setDescription(description);

            session.persist(filmText);

            // 7. Создаем инвентарь (фильм доступен для аренды)
            Inventory inventory = new Inventory();
            inventory.setFilm(film);
            inventory.setStore(store);
            inventory.setLastUpdate(LocalDateTime.now());

            session.persist(inventory);

            transaction.commit();

            System.out.println("✅ Фильм создан. ID: " + film.getId());
            System.out.println("✅ Актеров связано: " + film.getActors().size());
            System.out.println("✅ Категорий связано: " + film.getCategories().size());
            System.out.println("✅ Инвентарь создан в магазине ID: " + store.getId());

            return film;

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Ошибка при добавлении фильма", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ==========

    private Country findOrCreateCountry(Session session, String countryName) {
        Country country = session.createQuery(
                        "FROM Country c WHERE c.country = :name", Country.class)
                .setParameter("name", countryName)
                .uniqueResult();

        if (country == null) {
            country = new Country(countryName);
            session.persist(country);
        }
        return country;
    }

    private City findOrCreateCity(Session session, String cityName, Country country) {
        City city = session.createQuery(
                        "FROM City c WHERE c.city = :name AND c.country.id = :countryId", City.class)
                .setParameter("name", cityName)
                .setParameter("countryId", country.getId())
                .uniqueResult();

        if (city == null) {
            city = new City(cityName, country);
            session.persist(city);
        }
        return city;
    }
}