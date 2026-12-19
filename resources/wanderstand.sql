DROP DATABASE IF EXISTS wanderstand;
CREATE DATABASE wanderstand CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE wanderstand;

CREATE TABLE users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL,
  role ENUM('organizer', 'vendor', 'visitor') NOT NULL
);

CREATE TABLE organizers (
  user_id INT PRIMARY KEY,
  organization_name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE vendors (
  user_id INT PRIMARY KEY,
  shop_name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE visitors (
  user_id INT PRIMARY KEY,
  city VARCHAR(50) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE bazaars (
  bazaar_id INT AUTO_INCREMENT PRIMARY KEY,
  organizer_id INT NOT NULL,
  name VARCHAR(100) NOT NULL,
  city VARCHAR(50) NOT NULL,
  date DATE NOT NULL,
  max_vendors INT NOT NULL,
  status ENUM('open', 'closed') NOT NULL DEFAULT 'open',
  FOREIGN KEY (organizer_id) REFERENCES organizers(user_id)
);

CREATE TABLE applications (
  bazaar_id INT NOT NULL,
  vendor_id INT NOT NULL,
  status ENUM('applied', 'accepted') NOT NULL DEFAULT 'applied',
  PRIMARY KEY (bazaar_id, vendor_id),
  FOREIGN KEY (bazaar_id) REFERENCES bazaars(bazaar_id),
  FOREIGN KEY (vendor_id) REFERENCES vendors(user_id)
);

CREATE TABLE stands (
  stand_id INT AUTO_INCREMENT PRIMARY KEY,
  vendor_id INT NOT NULL,
  address VARCHAR(100) NOT NULL,
  city VARCHAR(50) NOT NULL,
  category VARCHAR(30) NOT NULL,
  from_time TIME NOT NULL,
  to_time TIME NOT NULL,
  FOREIGN KEY (vendor_id) REFERENCES vendors(user_id)
);

CREATE TABLE visitor_categories (
  visitor_id INT NOT NULL,
  category VARCHAR(30) NOT NULL,
  PRIMARY KEY (visitor_id, category),
  FOREIGN KEY (visitor_id) REFERENCES visitors(user_id)
);

CREATE TABLE ratings (
  visitor_id INT NOT NULL,
  stand_id INT NOT NULL,
  rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  rated_at DATETIME NOT NULL,
  PRIMARY KEY (visitor_id, stand_id),
  FOREIGN KEY (visitor_id) REFERENCES visitors(user_id),
  FOREIGN KEY (stand_id) REFERENCES stands(stand_id)
);

INSERT INTO users (username, role) VALUES
('Marko', 'organizer'),
('Jelena', 'organizer'),
('Ana', 'vendor'),
('Nikola', 'vendor'),
('Milica', 'vendor'),
('Stefan', 'vendor'),
('Sara', 'visitor'),
('Luka', 'visitor'),
('Teodora', 'visitor'),
('Petar', 'visitor');

INSERT INTO organizers (user_id, organization_name, phone) VALUES
(1, 'Udruzenje Kreativa', '0641234567'),
(2, 'Novosadski bazari', '0652345678');

INSERT INTO vendors (user_id, shop_name, phone) VALUES
(3, 'Ana Nakit', '0603456789'),
(4, 'Nikolina kuhinja', '0614567890'),
(5, 'Milica Keramika', '0625678901'),
(6, 'Stefanov atelje', '0636789012');

INSERT INTO visitors (user_id, city) VALUES
(7, 'Beograd'),
(8, 'Beograd'),
(9, 'Novi Sad'),
(10, 'Beograd');

INSERT INTO bazaars (organizer_id, name, city, date, max_vendors, status) VALUES
(1, 'Novogodisnji bazar', 'Beograd', '2026-12-20', 3, 'open'),
(1, 'Zimski bazar', 'Beograd', '2027-01-15', 5, 'open'),
(2, 'Bazar na Petrovaradinu', 'Novi Sad', '2026-12-27', 2, 'closed');

INSERT INTO applications (bazaar_id, vendor_id, status) VALUES
(1, 3, 'accepted'),
(1, 4, 'applied'),
(2, 3, 'applied'),
(3, 5, 'accepted'),
(3, 6, 'accepted');

INSERT INTO stands (vendor_id, address, city, category, from_time, to_time) VALUES
(3, 'Knez Mihailova 15', 'Beograd', 'jewelry', '09:00', '18:00'),
(3, 'Skadarska 10', 'Beograd', 'jewelry', '12:00', '20:00'),
(4, 'Terazije 5', 'Beograd', 'food', '08:00', '20:00'),
(4, 'Kalemegdan 1', 'Beograd', 'ceramics', '10:00', '16:00'),
(5, 'Zmaj Jovina 3', 'Novi Sad', 'ceramics', '10:00', '17:00'),
(5, 'Dunavska 8', 'Novi Sad', 'art', '11:00', '19:00'),
(6, 'Trg slobode 2', 'Novi Sad', 'food', '09:00', '21:00'),
(6, 'Bulevar oslobodjenja 20', 'Novi Sad', 'clothes', '10:00', '18:00'),
(5, 'Cara Dusana 7', 'Beograd', 'art', '10:00', '15:00');

INSERT INTO visitor_categories (visitor_id, category) VALUES
(7, 'jewelry'),
(7, 'food'),
(8, 'jewelry'),
(8, 'ceramics'),
(9, 'art'),
(9, 'ceramics'),
(10, 'ceramics'),
(10, 'food');

INSERT INTO ratings (visitor_id, stand_id, rating, rated_at) VALUES
(7, 1, 5, '2026-11-01 10:00:00'),
(7, 3, 4, '2026-11-02 12:00:00'),
(7, 4, 2, '2026-11-03 11:00:00'),
(7, 7, 4, '2026-11-10 13:00:00'),
(7, 5, 2, '2026-11-12 14:00:00'),
(8, 1, 5, '2026-11-01 15:00:00'),
(8, 2, 5, '2026-11-04 16:00:00'),
(8, 3, 3, '2026-11-05 10:00:00'),
(8, 4, 4, '2026-11-06 11:00:00'),
(8, 9, 4, '2026-11-08 12:00:00'),
(9, 5, 4, '2026-11-02 10:00:00'),
(9, 6, 5, '2026-11-03 12:00:00'),
(9, 7, 3, '2026-11-04 13:00:00'),
(9, 8, 2, '2026-11-05 14:00:00'),
(9, 4, 4, '2026-11-09 15:00:00'),
(10, 1, 2, '2026-11-01 11:00:00'),
(10, 3, 4, '2026-11-03 12:00:00'),
(10, 4, 5, '2026-11-04 13:00:00'),
(10, 7, 5, '2026-11-07 14:00:00'),
(10, 5, 4, '2026-11-11 15:00:00');