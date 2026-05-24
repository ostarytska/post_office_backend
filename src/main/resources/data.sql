-- Branches (Відділення)
INSERT INTO branches (id, city, address, phone) VALUES
(1, 'Київ', 'вул. Хрещатик, 22', '+380441234567'),
(2, 'Львів', 'пр. Свободи, 15', '+380322345678'),
(3, 'Одеса', 'вул. Дерибасівська, 10', '+380482456789'),
(4, 'Харків', 'вул. Сумська, 45', '+380573567890'),
(5, 'Дніпро', 'пр. Дмитра Яворницького, 100', '+380564678901');

-- Reset sequence for branches
SELECT setval('branches_id_seq', 5);

-- Employees (Працівники)
INSERT INTO employees (id, full_name, email, password, role, branch_id, active, created_at) VALUES
(1, 'Іван Петренко', 'admin@postoffice.ua', 'admin123', 'ADMIN', 1, true, NOW()),
(2, 'Марія Коваленко', 'maria.kovalenko@postoffice.ua', 'password123', 'EMPLOYEE', 1, true, NOW()),
(3, 'Олександр Шевченко', 'oleksandr.shevchenko@postoffice.ua', 'password123', 'EMPLOYEE', 2, true, NOW()),
(4, 'Наталія Бондаренко', 'natalia.bondarenko@postoffice.ua', 'password123', 'EMPLOYEE', 3, true, NOW()),
(5, 'Андрій Мельник', 'andrii.melnyk@postoffice.ua', 'password123', 'EMPLOYEE', 4, true, NOW()),
(6, 'Оксана Ткаченко', 'oksana.tkachenko@postoffice.ua', 'password123', 'ADMIN', 5, true, NOW());

-- Reset sequence for employees
SELECT setval('employees_id_seq', 6);

-- Customers (Клієнти)
INSERT INTO customers (id, full_name, phone, email, city, address) VALUES
(1, 'Василь Іванов', '+380501112233', 'vasyl.ivanov@gmail.com', 'Київ', 'вул. Лесі Українки, 5, кв. 12'),
(2, 'Олена Сидоренко', '+380672223344', 'olena.sydorenko@gmail.com', 'Львів', 'вул. Городоцька, 100, кв. 45'),
(3, 'Петро Козак', '+380933334455', 'petro.kozak@gmail.com', 'Одеса', 'вул. Пушкінська, 20, кв. 8'),
(4, 'Анна Литвиненко', '+380664445566', 'anna.lytvynenko@gmail.com', 'Харків', 'пр. Науки, 30, кв. 156'),
(5, 'Михайло Гончар', '+380955556677', 'mykhailo.honchar@gmail.com', 'Дніпро', 'вул. Січеславська Набережна, 33, кв. 22'),
(6, 'Тетяна Павленко', '+380506667788', 'tetiana.pavlenko@gmail.com', 'Київ', 'вул. Саксаганського, 77, кв. 9'),
(7, 'Дмитро Кравченко', '+380677778899', 'dmytro.kravchenko@gmail.com', 'Львів', 'вул. Стрийська, 50, кв. 101'),
(8, 'Ірина Савченко', '+380938889900', 'iryna.savchenko@gmail.com', 'Одеса', 'вул. Рішельєвська, 15, кв. 33');

-- Reset sequence for customers
SELECT setval('customers_id_seq', 8);

-- Parcels (Посилки)
INSERT INTO parcels (id, tracking_number, sender_id, receiver_id, sender_branch_id, destination_branch_id, current_branch_id,
                     parcel_type, delivery_type, payer_type, payment_method, weight, declared_value, delivery_price,
                     fragile, current_status, created_at, issued_at) VALUES
(1, 'PO12345678ABCD1234', 1, 2, 1, 2, 2, 'SMALL', 'STANDARD', 'SENDER', 'CARD', 1.5, 500.00, 55.00, false, 'READY_FOR_PICKUP', NOW() - INTERVAL '3 days', NULL),
(2, 'PO23456789BCDE2345', 3, 4, 3, 4, 4, 'MEDIUM', 'EXPRESS', 'RECEIVER', 'CASH', 3.2, 1500.00, 112.50, true, 'ARRIVED_AT_BRANCH', NOW() - INTERVAL '2 days', NULL),
(3, 'PO34567890CDEF3456', 5, 6, 5, 1, 1, 'DOCUMENT', 'STANDARD', 'SENDER', 'CARD', 0.3, 100.00, 26.00, false, 'ISSUED', NOW() - INTERVAL '5 days', NOW() - INTERVAL '1 day'),
(4, 'PO45678901DEFG4567', 7, 8, 2, 3, 2, 'LARGE', 'COURIER', 'SENDER', 'CARD', 10.5, 5000.00, 285.00, true, 'IN_TRANSIT', NOW() - INTERVAL '1 day', NULL),
(5, 'PO56789012EFGH5678', 2, 1, 2, 1, 2, 'SMALL', 'STANDARD', 'RECEIVER', 'CASH', 0.8, 300.00, 48.00, false, 'ACCEPTED', NOW(), NULL),
(6, 'PO67890123FGHI6789', 4, 3, 4, 3, 3, 'MEDIUM', 'EXPRESS', 'SENDER', 'CARD', 2.1, 800.00, 86.50, false, 'READY_FOR_PICKUP', NOW() - INTERVAL '4 days', NULL),
(7, 'PO78901234GHIJ7890', 6, 5, 1, 5, 5, 'DOCUMENT', 'COURIER', 'RECEIVER', 'CASH', 0.5, 200.00, 52.00, false, 'ISSUED', NOW() - INTERVAL '6 days', NOW() - INTERVAL '2 days');

-- Reset sequence for parcels
SELECT setval('parcels_id_seq', 7);

-- Payments (Платежі)
INSERT INTO payments (id, parcel_id, amount, payment_method, payment_status, payment_date) VALUES
(1, 1, 55.00, 'CARD', 'PAID', NOW() - INTERVAL '3 days'),
(2, 3, 26.00, 'CARD', 'PAID', NOW() - INTERVAL '5 days'),
(3, 6, 86.50, 'CARD', 'PAID', NOW() - INTERVAL '4 days'),
(4, 7, 52.00, 'CASH', 'PAID', NOW() - INTERVAL '6 days');

-- Reset sequence for payments
SELECT setval('payments_id_seq', 4);

-- Shipment History (Історія відправлень)
INSERT INTO shipment_history (id, parcel_id, status, changed_at, employee_id, branch_id, note) VALUES
-- Parcel 1 history
(1, 1, 'ACCEPTED', NOW() - INTERVAL '3 days', 2, 1, 'Посилка прийнята'),
(2, 1, 'IN_TRANSIT', NOW() - INTERVAL '3 days' + INTERVAL '2 hours', 2, 1, 'Відправлено до пункту призначення'),
(3, 1, 'ARRIVED_AT_BRANCH', NOW() - INTERVAL '2 days', 3, 2, 'Прибула до відділення'),
(4, 1, 'READY_FOR_PICKUP', NOW() - INTERVAL '2 days' + INTERVAL '1 hour', 3, 2, 'Готова до видачі'),

-- Parcel 2 history
(5, 2, 'ACCEPTED', NOW() - INTERVAL '2 days', 4, 3, 'Посилка прийнята'),
(6, 2, 'IN_TRANSIT', NOW() - INTERVAL '2 days' + INTERVAL '3 hours', 4, 3, 'Відправлено експрес-доставкою'),
(7, 2, 'ARRIVED_AT_BRANCH', NOW() - INTERVAL '1 day', 5, 4, 'Прибула до відділення'),

-- Parcel 3 history (delivered)
(8, 3, 'ACCEPTED', NOW() - INTERVAL '5 days', 6, 5, 'Документ прийнято'),
(9, 3, 'IN_TRANSIT', NOW() - INTERVAL '5 days' + INTERVAL '1 hour', 6, 5, 'Відправлено'),
(10, 3, 'ARRIVED_AT_BRANCH', NOW() - INTERVAL '3 days', 2, 1, 'Прибув до відділення'),
(11, 3, 'READY_FOR_PICKUP', NOW() - INTERVAL '2 days', 2, 1, 'Готовий до видачі'),
(12, 3, 'ISSUED', NOW() - INTERVAL '1 day', 2, 1, 'Видано отримувачу'),

-- Parcel 4 history
(13, 4, 'ACCEPTED', NOW() - INTERVAL '1 day', 3, 2, 'Велика посилка прийнята'),
(14, 4, 'IN_TRANSIT', NOW() - INTERVAL '1 day' + INTERVAL '4 hours', 3, 2, 'Відправлено кур''єрською доставкою'),

-- Parcel 5 history
(15, 5, 'ACCEPTED', NOW(), 3, 2, 'Посилка прийнята'),

-- Parcel 6 history
(16, 6, 'ACCEPTED', NOW() - INTERVAL '4 days', 5, 4, 'Посилка прийнята'),
(17, 6, 'IN_TRANSIT', NOW() - INTERVAL '4 days' + INTERVAL '2 hours', 5, 4, 'Відправлено експрес-доставкою'),
(18, 6, 'ARRIVED_AT_BRANCH', NOW() - INTERVAL '3 days', 4, 3, 'Прибула до відділення'),
(19, 6, 'READY_FOR_PICKUP', NOW() - INTERVAL '3 days' + INTERVAL '1 hour', 4, 3, 'Готова до видачі'),

-- Parcel 7 history (delivered)
(20, 7, 'ACCEPTED', NOW() - INTERVAL '6 days', 2, 1, 'Документ прийнято'),
(21, 7, 'IN_TRANSIT', NOW() - INTERVAL '6 days' + INTERVAL '1 hour', 2, 1, 'Відправлено кур''єром'),
(22, 7, 'ARRIVED_AT_BRANCH', NOW() - INTERVAL '4 days', 6, 5, 'Прибув до відділення'),
(23, 7, 'READY_FOR_PICKUP', NOW() - INTERVAL '3 days', 6, 5, 'Готовий до видачі'),
(24, 7, 'ISSUED', NOW() - INTERVAL '2 days', 6, 5, 'Видано отримувачу');

-- Reset sequence for shipment_history
SELECT setval('shipment_history_id_seq', 24);
