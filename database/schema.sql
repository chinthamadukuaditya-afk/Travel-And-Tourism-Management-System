-- ============================================================
-- Travel & Tourism Management System - Database Schema
-- DBMS PBL Project
-- Database: MySQL 8.0+
-- Normalized to 3NF with primary and foreign keys
-- ============================================================

-- Create the database
CREATE DATABASE IF NOT EXISTS travel_tourism
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE travel_tourism;

-- ============================================================
-- TABLE: users
-- Stores registered customer information
-- Primary Key: id (auto-increment)
-- Passwords are stored as SHA-256 hash with salt
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL UNIQUE,
    password        VARCHAR(64)     NOT NULL COMMENT 'SHA-256 hash',
    salt            VARCHAR(32)     NOT NULL COMMENT 'Random salt for password hashing',
    phone           VARCHAR(15),
    address         VARCHAR(255),
    city            VARCHAR(100),
    country         VARCHAR(100),
    member_since    DATE            NOT NULL DEFAULT (CURRENT_DATE),
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: destinations
-- Stores destination information (country, city, description)
-- Primary Key: id
-- ============================================================
CREATE TABLE IF NOT EXISTS destinations (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    country         VARCHAR(100)    NOT NULL,
    city            VARCHAR(100)    NOT NULL,
    description     TEXT,
    image_file_name VARCHAR(100)    COMMENT 'Filename in resources/images/',
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dest_country_city (country, city)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: hotels
-- Stores hotel information linked to destinations
-- Primary Key: id
-- Foreign Key: destination_id -> destinations(id)
-- ============================================================
CREATE TABLE IF NOT EXISTS hotels (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(150)    NOT NULL,
    star_rating     INT             NOT NULL CHECK (star_rating BETWEEN 1 AND 5),
    room_type       VARCHAR(50)     NOT NULL DEFAULT 'Deluxe',
    destination_id  INT             NOT NULL,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (destination_id) REFERENCES destinations(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: packages
-- Stores travel package details
-- Primary Key: id
-- Foreign Keys: destination_id -> destinations(id),
--               hotel_id -> hotels(id)
-- package_type: DOMESTIC or INTERNATIONAL
-- ============================================================
CREATE TABLE IF NOT EXISTS packages (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    name                VARCHAR(200)    NOT NULL,
    destination_id      INT             NOT NULL,
    hotel_id            INT             NOT NULL,
    days                INT             NOT NULL CHECK (days >= 1),
    nights              INT             NOT NULL CHECK (nights >= 0),
    meal_plan           VARCHAR(100)    NOT NULL DEFAULT 'Breakfast Only',
    transport_type      VARCHAR(50)     NOT NULL DEFAULT 'Flight',
    transport_details   TEXT,
    price_per_person    DECIMAL(10, 2)  NOT NULL CHECK (price_per_person > 0),
    places_covered      TEXT,
    inclusions          TEXT,
    exclusions          TEXT,
    itinerary           TEXT            COMMENT 'Day-wise itinerary',
    cancellation_policy TEXT,
    package_type        ENUM('DOMESTIC', 'INTERNATIONAL') NOT NULL,
    is_active           BOOLEAN         DEFAULT TRUE,
    created_at          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (destination_id) REFERENCES destinations(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (hotel_id) REFERENCES hotels(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_packages_type (package_type),
    INDEX idx_packages_price (price_per_person)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: bookings
-- Stores customer bookings
-- Primary Key: id
-- Foreign Keys: user_id -> users(id), package_id -> packages(id)
-- status: CONFIRMED, PENDING_PAYMENT, CANCELLED
-- ============================================================
CREATE TABLE IF NOT EXISTS bookings (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT             NOT NULL,
    package_id      INT             NOT NULL,
    travelers       INT             NOT NULL CHECK (travelers BETWEEN 1 AND 10),
    travel_date     DATE            NOT NULL,
    total_price     DECIMAL(12, 2)  NOT NULL,
    status          ENUM('CONFIRMED', 'PENDING_PAYMENT', 'CANCELLED')
                                    NOT NULL DEFAULT 'PENDING_PAYMENT',
    booking_date    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (package_id) REFERENCES packages(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_bookings_user (user_id),
    INDEX idx_bookings_status (status)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: payments
-- Stores payment records for bookings
-- Primary Key: id
-- Foreign Key: booking_id -> bookings(id)
-- method: UPI, CARD, NET_BANKING
-- status: SUCCESS, FAILED, PENDING
-- ============================================================
CREATE TABLE IF NOT EXISTS payments (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    booking_id      INT             NOT NULL,
    method          ENUM('UPI', 'CARD', 'NET_BANKING') NOT NULL,
    amount          DECIMAL(12, 2)  NOT NULL,
    transaction_id  VARCHAR(50)     UNIQUE,
    status          ENUM('SUCCESS', 'FAILED', 'PENDING')
                                    NOT NULL DEFAULT 'PENDING',
    payment_date    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_payments_booking (booking_id),
    INDEX idx_payments_status (status)
) ENGINE=InnoDB;


-- ============================================================
-- SEED DATA
-- ============================================================

-- -----------------------------------------------------------
-- DESTINATIONS (8 International + 4 Domestic)
-- -----------------------------------------------------------
INSERT INTO destinations (id, country, city, description, image_file_name) VALUES
(1,  'Maldives',    'Male',             'Tropical paradise with crystal-clear waters, white sandy beaches, and luxurious overwater villas. Perfect for honeymooners and beach lovers.', 'maldives.jpg'),
(2,  'Switzerland',  'Zurich',           'The land of Alps, chocolate, and watches. Breathtaking mountain scenery, pristine lakes, and charming villages.', 'switzerland.jpg'),
(3,  'UAE',          'Dubai',            'A dazzling city of skyscrapers, luxury shopping, and ultramodern architecture. Home to the Burj Khalifa and Palm Jumeirah.', 'dubai.jpg'),
(4,  'Thailand',     'Bangkok',          'Vibrant city known for ornate temples, bustling street life, and world-famous street food. Gateway to tropical beaches.', 'thailand.jpg'),
(5,  'Singapore',    'Singapore',        'A futuristic city-state with stunning gardens, world-class attractions, and a melting pot of cultures and cuisines.', 'singapore.jpg'),
(6,  'Japan',        'Tokyo',            'An incredible blend of ancient traditions and cutting-edge technology. From serene temples to neon-lit streets.', 'japan.jpg'),
(7,  'France',       'Paris',            'The City of Light! Home to the Eiffel Tower, Louvre Museum, Notre-Dame, and exquisite French cuisine.', 'paris.jpg'),
(8,  'Indonesia',    'Bali',             'Island of the Gods with stunning rice terraces, ancient temples, pristine beaches, and vibrant arts scene.', 'bali.jpg'),
(9,  'India',        'Goa',             'Sun, sand, and seafood! India''s beach paradise with Portuguese heritage, vibrant nightlife, and laid-back vibes.', 'goa.jpg'),
(10, 'India',        'Kerala',           'God''s Own Country with serene backwaters, lush hill stations, Ayurvedic wellness retreats, and spice plantations.', 'kerala.jpg'),
(11, 'India',        'Manali',           'A stunning hill station in Himachal Pradesh with snow-capped peaks, adventure sports, and the Rohtang Pass.', 'manali.jpg'),
(12, 'India',        'Jaipur & Udaipur', 'The Pink City and the City of Lakes! Royal palaces, majestic forts, vibrant bazaars, and rich Rajasthani culture.', 'rajasthan.jpg');

-- -----------------------------------------------------------
-- HOTELS (one per destination)
-- -----------------------------------------------------------
INSERT INTO hotels (id, name, star_rating, room_type, destination_id) VALUES
(1,  'Centara Grand Island Resort',     5, 'Overwater Villa',   1),
(2,  'Hotel & Spa Zurich',              4, 'Deluxe Suite',      2),
(3,  'JW Marriott Marquis Dubai',       5, 'Premium Room',      3),
(4,  'Shangri-La Bangkok',              5, 'Deluxe Room',       4),
(5,  'Marina Bay Sands',                5, 'Premier Room',      5),
(6,  'The Prince Gallery Tokyo',        5, 'Grand Deluxe',      6),
(7,  'Pullman Paris Tour Eiffel',       4, 'Superior Room',     7),
(8,  'The Mulia Resort Bali',           5, 'Garden Villa',      8),
(9,  'Taj Fort Aguada Resort',          5, 'Premium Sea View',  9),
(10, 'Kumarakom Lake Resort',           5, 'Heritage Villa',    10),
(11, 'The Himalayan Manali',            4, 'Valley View Room',  11),
(12, 'Taj Lake Palace Udaipur',         5, 'Royal Suite',       12);

-- -----------------------------------------------------------
-- PACKAGES (12 packages: 8 International + 4 Domestic)
-- Prices in INR, duration 3-8 days
-- -----------------------------------------------------------

-- 1. Maldives Beach Paradise (International)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(1, 'Maldives Beach Paradise', 1, 1, 5, 4,
 'All Inclusive (Breakfast, Lunch, Dinner)',
 'Flight',
 'Round-trip flights from Delhi/Mumbai, Speedboat transfers from Male Airport to resort, Complimentary airport lounge access',
 85000.00,
 'Male City, Centara Grand Island, Coral Reef Snorkeling Point, Sunset Dolphin Cruise, Underwater Restaurant Experience',
 'Round-trip airfare|4 nights in Overwater Villa|All meals included|Snorkeling and diving equipment|Sunset dolphin cruise|Speedboat airport transfers|Travel insurance|24/7 concierge',
 'Visa fees|Personal expenses|Spa treatments|Premium alcoholic beverages|Water sports (jet ski, parasailing)',
 'Day 1: Arrival at Male Airport, Speedboat transfer to resort, Welcome drink and check-in, Evening beach dinner|Day 2: Sunrise yoga, Full day snorkeling at coral reef, Underwater restaurant lunch, Sunset cruise|Day 3: Island hopping tour, Visit local Maldivian village, Water sports activities, BBQ dinner on the beach|Day 4: Free day for relaxation, Spa session (optional), Dolphin watching cruise, Farewell gala dinner|Day 5: Breakfast, Check-out, Speedboat transfer to airport, Departure',
 'Free cancellation up to 30 days before travel. 50% refund for 15-29 days. No refund within 14 days.',
 'INTERNATIONAL');

-- 2. Swiss Alps Adventure (International)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(2, 'Swiss Alps Adventure', 2, 2, 7, 6,
 'Breakfast and Dinner',
 'Flight',
 'Round-trip flights from Delhi, Swiss Travel Pass for trains and buses, Airport transfers in private vehicle',
 145000.00,
 'Zurich, Lucerne, Interlaken, Jungfraujoch (Top of Europe), Lake Geneva, Bern, Rhine Falls',
 'Round-trip airfare|6 nights accommodation|Daily breakfast and dinner|Swiss Travel Pass (unlimited trains)|Jungfraujoch excursion ticket|Guided city tours|Travel insurance|Airport transfers',
 'Visa fees|Lunch|Personal shopping|Adventure sports|Tips and gratuities',
 'Day 1: Arrival in Zurich, City tour (Bahnhofstrasse, Old Town, Lake Zurich), Welcome dinner|Day 2: Train to Lucerne, Lion Monument, Chapel Bridge, Lake Lucerne cruise|Day 3: Excursion to Interlaken, Paragliding (optional), Explore Unterseen village|Day 4: Jungfraujoch - Top of Europe experience, Ice Palace, Sphinx Observatory|Day 5: Visit Bern (capital), Bear Park, Zytglogge Clock Tower, Cathedral|Day 6: Lake Geneva, Chillon Castle, Lavaux Vineyards, Montreux Jazz cafe|Day 7: Rhine Falls visit, Last-minute shopping, Airport transfer, Departure',
 'Free cancellation up to 45 days before travel. 50% refund for 21-44 days. No refund within 20 days.',
 'INTERNATIONAL');

-- 3. Dubai Dazzle (International)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(3, 'Dubai Dazzle', 3, 3, 5, 4,
 'Breakfast and Dinner',
 'Flight',
 'Round-trip flights, Private airport transfers, Air-conditioned luxury coach for sightseeing, Desert safari 4x4 vehicles',
 72000.00,
 'Burj Khalifa (124th floor), Dubai Mall, Palm Jumeirah, Dubai Marina, Desert Safari, Gold Souk, Dubai Creek, Miracle Garden',
 'Round-trip airfare|4 nights in 5-star hotel|Daily breakfast and dinner|Burj Khalifa entry ticket|Desert safari with BBQ dinner|Dubai city tour|Dhow cruise dinner|Airport transfers|Travel insurance',
 'Visa fees (can be arranged at extra cost)|Lunch|Shopping expenses|Optional activities|Tips',
 'Day 1: Arrival in Dubai, Airport transfer, Dubai Marina walk, Welcome dinner at hotel|Day 2: Full-day city tour - Burj Khalifa, Dubai Mall, Aquarium, Dubai Fountain show|Day 3: Desert Safari - Dune bashing, Camel ride, Sand boarding, BBQ dinner under stars|Day 4: Palm Jumeirah, Atlantis visit, Gold Souk, Spice Souk, Dhow cruise dinner|Day 5: Miracle Garden visit, Last-minute shopping at Mall of Emirates, Airport transfer, Departure',
 'Free cancellation up to 21 days before travel. 50% refund for 10-20 days. No refund within 9 days.',
 'INTERNATIONAL');

-- 4. Thailand Explorer (International)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(4, 'Thailand Explorer', 4, 4, 6, 5,
 'Breakfast and Dinner',
 'Flight',
 'Round-trip flights from Delhi/Mumbai, Internal transfers by air-conditioned coach, Longtail boat rides, Tuk-tuk city tour',
 55000.00,
 'Bangkok Grand Palace, Wat Pho, Chatuchak Market, Pattaya Beach, Coral Island, Floating Market, Chiang Mai temples, Night Bazaar',
 'Round-trip airfare|5 nights accommodation|Daily breakfast and dinner|All sightseeing as per itinerary|Coral Island tour with lunch|Floating market visit|Thai massage session|Airport transfers|Travel insurance',
 'Visa on arrival fees|Lunch (except Coral Island)|Personal expenses|Optional shows|Tips',
 'Day 1: Arrival in Bangkok, Hotel check-in, Evening visit to Khao San Road and street food tour|Day 2: Grand Palace, Wat Pho (Reclining Buddha), Wat Arun, Evening Chao Phraya dinner cruise|Day 3: Transfer to Pattaya, Coral Island snorkeling, Beach activities, Alcazar show|Day 4: Floating Market, Nong Nooch Tropical Garden, Return to Bangkok|Day 5: Chatuchak Weekend Market, Jim Thompson House, Thai cooking class, Siam Paragon shopping|Day 6: Thai massage, Last-minute shopping, Airport transfer, Departure',
 'Free cancellation up to 21 days before travel. 50% refund for 10-20 days. No refund within 9 days.',
 'INTERNATIONAL');

-- 5. Singapore Splendor (International)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(5, 'Singapore Splendor', 5, 5, 5, 4,
 'Breakfast Only',
 'Flight',
 'Round-trip flights, Private airport transfers, MRT day passes for local travel, Sentosa Island monorail',
 78000.00,
 'Marina Bay Sands, Gardens by the Bay, Sentosa Island, Universal Studios, Merlion Park, Chinatown, Little India, Orchard Road',
 'Round-trip airfare|4 nights at Marina Bay Sands|Daily breakfast|Gardens by the Bay entry|Sentosa Island pass|Universal Studios ticket|Night Safari ticket|Airport transfers|MRT passes|Travel insurance',
 'Visa fees|Lunch and dinner|Personal shopping|Additional theme park tickets|Tips',
 'Day 1: Arrival in Singapore, Check-in at Marina Bay Sands, Infinity Pool, Gardens by the Bay light show|Day 2: Full day at Sentosa Island - Universal Studios Singapore, S.E.A. Aquarium|Day 3: City tour - Merlion Park, Chinatown, Little India, Orchard Road shopping|Day 4: Singapore Zoo and Night Safari, Riverside dining at Clarke Quay|Day 5: Free morning for shopping, Check-out, Airport transfer, Departure',
 'Free cancellation up to 21 days before travel. 50% refund for 10-20 days. No refund within 9 days.',
 'INTERNATIONAL');

-- 6. Japan Discovery (International)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(6, 'Japan Discovery', 6, 6, 8, 7,
 'Breakfast and Dinner',
 'Flight',
 'Round-trip flights from Delhi, Japan Rail Pass (7 days), Bullet train (Shinkansen) rides, Airport limousine bus',
 165000.00,
 'Tokyo Tower, Shibuya Crossing, Senso-ji Temple, Akihabara, Mount Fuji, Kyoto Temples, Fushimi Inari Shrine, Osaka Castle, Nara Deer Park',
 'Round-trip airfare|7 nights accommodation|Daily breakfast and dinner|7-day Japan Rail Pass|Mount Fuji excursion|Guided tours in English|Traditional tea ceremony|Travel insurance|Pocket WiFi rental',
 'Visa fees|Lunch|Personal shopping|Optional activities|Tips|Travel insurance upgrade',
 'Day 1: Arrival at Narita/Haneda, Transfer to hotel, Evening walk in Shinjuku|Day 2: Tokyo city tour - Senso-ji Temple, Tokyo Skytree, Akihabara, Shibuya Crossing|Day 3: Day trip to Mount Fuji and Hakone, Lake Ashi cruise, Owakudani Valley|Day 4: Tsukiji Outer Market, Imperial Palace Gardens, Harajuku, Roppongi Hills|Day 5: Bullet train to Kyoto, Fushimi Inari Shrine (10,000 gates), Gion district walk|Day 6: Kyoto temples - Kinkaku-ji (Golden Pavilion), Arashiyama Bamboo Grove, Tea ceremony|Day 7: Day trip to Nara - Deer Park, Todai-ji Temple, then Osaka - Dotonbori, Street food tour|Day 8: Morning shopping, Airport transfer, Departure from Osaka (Kansai Airport)',
 'Free cancellation up to 45 days before travel. 50% refund for 21-44 days. No refund within 20 days.',
 'INTERNATIONAL');

-- 7. Paris Romance (International)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(7, 'Paris Romance', 7, 7, 6, 5,
 'Breakfast and Dinner',
 'Flight',
 'Round-trip flights from Delhi/Mumbai, Private airport transfers, Paris Metro passes, Seine River cruise boat',
 135000.00,
 'Eiffel Tower, Louvre Museum, Notre-Dame, Champs-Elysees, Arc de Triomphe, Montmartre, Versailles Palace, Seine River Cruise',
 'Round-trip airfare|5 nights accommodation|Daily breakfast and dinner|Eiffel Tower skip-the-line ticket|Louvre Museum entry|Versailles Palace day trip|Seine River dinner cruise|Paris Metro passes|Travel insurance',
 'Visa fees|Lunch|Personal shopping|Optional shows (Moulin Rouge)|Tips',
 'Day 1: Arrival at Charles de Gaulle, Transfer to hotel near Champs-Elysees, Evening Eiffel Tower visit with champagne|Day 2: Louvre Museum (half day), Tuileries Garden, Place de la Concorde, Champs-Elysees walk, Arc de Triomphe|Day 3: Montmartre and Sacre-Coeur, Artists Square, Latin Quarter, Luxembourg Gardens|Day 4: Day trip to Palace of Versailles, Hall of Mirrors, Royal Gardens|Day 5: Notre-Dame area, Ile de la Cite, Shakespeare & Co bookstore, Seine River dinner cruise|Day 6: Morning at Galleries Lafayette for shopping, Check-out, Airport transfer, Departure',
 'Free cancellation up to 45 days before travel. 50% refund for 21-44 days. No refund within 20 days.',
 'INTERNATIONAL');

-- 8. Bali Bliss (International)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(8, 'Bali Bliss', 8, 8, 6, 5,
 'All Inclusive (Breakfast, Lunch, Dinner)',
 'Flight',
 'Round-trip flights from Delhi/Mumbai, Private car with driver for all days, Airport transfers',
 68000.00,
 'Ubud Rice Terraces, Tanah Lot Temple, Uluwatu Temple, Kuta Beach, Seminyak, Nusa Dua, Tegallalang, Monkey Forest',
 'Round-trip airfare|5 nights in luxury villa|All meals included|Private car with driver|Ubud art village tour|Tanah Lot sunset|Kecak fire dance show|Spa treatment (1 session)|Airport transfers|Travel insurance',
 'Visa on arrival fees|Personal shopping|Water sports|Tips|Additional spa sessions',
 'Day 1: Arrival at Ngurah Rai Airport, Transfer to resort in Nusa Dua, Beach sunset dinner|Day 2: Full-day Ubud tour - Monkey Forest, Tegallalang Rice Terraces, Art villages, Ubud Market|Day 3: Tanah Lot Temple at sunset, Jatiluwih Rice Terraces (UNESCO), Coffee plantation visit|Day 4: Water sports at Tanjung Benoa, Afternoon spa session, Evening Kecak dance at Uluwatu Temple|Day 5: Free day - Seminyak beach and shopping, Kuta area exploration, Farewell dinner at Jimbaran Bay|Day 6: Breakfast, Check-out, Airport transfer, Departure',
 'Free cancellation up to 21 days before travel. 50% refund for 10-20 days. No refund within 9 days.',
 'INTERNATIONAL');

-- 9. Goa Beach Carnival (Domestic)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(9, 'Goa Beach Carnival', 9, 9, 4, 3,
 'Breakfast and Dinner',
 'Flight',
 'Round-trip flights from metro cities, Airport transfers by private cab, Sightseeing by air-conditioned vehicle',
 25000.00,
 'Baga Beach, Calangute Beach, Fort Aguada, Basilica of Bom Jesus, Se Cathedral, Dudhsagar Falls viewpoint, Anjuna Flea Market, Panjim City',
 'Round-trip airfare|3 nights in 5-star beach resort|Daily breakfast and dinner|North Goa tour|South Goa tour|Spice plantation visit with lunch|Cruise on Mandovi River|Airport transfers|Travel insurance',
 'Lunch (except spice plantation)|Water sports|Personal shopping|Nightlife expenses|Tips',
 'Day 1: Arrival at Dabolim Airport, Transfer to Fort Aguada resort, Evening at Baga Beach, Tito''s Lane visit|Day 2: North Goa tour - Calangute Beach, Anjuna Flea Market, Chapora Fort (Dil Chahta Hai point), Vagator Beach|Day 3: South Goa and Heritage tour - Basilica of Bom Jesus, Se Cathedral, Mangueshi Temple, Spice plantation, Mandovi River cruise|Day 4: Morning beach time, Check-out, Airport transfer, Departure',
 'Free cancellation up to 14 days before travel. 50% refund for 7-13 days. No refund within 6 days.',
 'DOMESTIC');

-- 10. Kerala Backwaters (Domestic)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(10, 'Kerala Backwaters Retreat', 10, 10, 5, 4,
 'All Inclusive (Breakfast, Lunch, Dinner)',
 'Flight',
 'Round-trip flights to Cochin, Private air-conditioned vehicle for all transfers and sightseeing, Houseboat for 1 night',
 32000.00,
 'Cochin (Fort Kochi, Chinese Fishing Nets), Munnar (Tea Gardens, Eravikulam National Park), Thekkady (Periyar Wildlife Sanctuary), Alleppey (Houseboat on backwaters), Kumarakom',
 'Round-trip airfare|3 nights in heritage resort + 1 night houseboat|All meals included|Munnar tea garden visit|Periyar boat ride|Alleppey houseboat cruise|Kathakali dance show|Ayurvedic massage (1 session)|All transfers|Travel insurance',
 'Personal shopping|Trekking guide fees|Tips|Camera charges at parks|Additional spa sessions',
 'Day 1: Arrival at Cochin Airport, Fort Kochi tour - Chinese Fishing Nets, St. Francis Church, Jewish Synagogue, Evening Kathakali show|Day 2: Drive to Munnar, En-route waterfalls, Tea museum visit, Eravikulam National Park (Nilgiri Tahr), Evening at leisure|Day 3: Drive to Thekkady, Spice garden tour, Periyar Wildlife Sanctuary boat ride, Evening cultural show|Day 4: Drive to Alleppey, Board luxury houseboat, Backwater cruise through canals and lagoons, Sunset dinner on houseboat|Day 5: Morning at Kumarakom, Ayurvedic massage, Check-out, Transfer to Cochin Airport, Departure',
 'Free cancellation up to 14 days before travel. 50% refund for 7-13 days. No refund within 6 days.',
 'DOMESTIC');

-- 11. Manali Snow Adventure (Domestic)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(11, 'Manali Snow Adventure', 11, 11, 5, 4,
 'Breakfast and Dinner',
 'Flight',
 'Round-trip flights to Chandigarh/Kullu, Private Innova/Tempo Traveler for all hill transfers, Rohtang Pass permit vehicle',
 22000.00,
 'Hadimba Temple, Solang Valley, Rohtang Pass, Old Manali, Vashisht Hot Springs, Jogini Waterfall, Mall Road, Naggar Castle, Kullu Valley',
 'Round-trip airfare to Kullu|4 nights in valley-view hotel|Daily breakfast and dinner|Solang Valley adventure activities (1 each)|Rohtang Pass excursion (subject to permit)|Old Manali walking tour|All transfers|Travel insurance',
 'Lunch|Extra adventure sports|Personal shopping|Rohtang permit fees (if applicable)|Tips|Skiing/snowboarding equipment rental',
 'Day 1: Arrival at Kullu Airport, Drive to Manali, Check-in, Evening walk at Mall Road, Hot chocolate at a cafe|Day 2: Solang Valley - Zorbing, Paragliding spot, Snow activities (seasonal), Atal Tunnel visit|Day 3: Rohtang Pass excursion (subject to weather/permit) - Snow point, Photo stops, Return via Gulaba|Day 4: Hadimba Temple, Vashisht Hot Springs, Old Manali exploration, Jogini Waterfall trek, Club House|Day 5: Naggar Castle, Roerich Art Gallery, Kullu shawl factory, Airport transfer, Departure',
 'Free cancellation up to 14 days before travel. 50% refund for 7-13 days. No refund within 6 days.',
 'DOMESTIC');

-- 12. Royal Rajasthan (Domestic)
INSERT INTO packages (id, name, destination_id, hotel_id, days, nights, meal_plan, transport_type, transport_details, price_per_person, places_covered, inclusions, exclusions, itinerary, cancellation_policy, package_type) VALUES
(12, 'Royal Rajasthan', 12, 12, 6, 5,
 'Breakfast and Dinner',
 'Flight',
 'Round-trip flights to Jaipur, Private air-conditioned sedan/SUV, Jaipur-Udaipur intercity transfer, Elephant/Jeep ride at Amber Fort',
 28000.00,
 'Jaipur (Amber Fort, Hawa Mahal, City Palace, Jantar Mantar), Udaipur (City Palace, Lake Pichola, Jagdish Temple, Saheliyon Ki Bari), Chittorgarh Fort (en route)',
 'Round-trip airfare|3 nights in Jaipur palace hotel + 2 nights in Udaipur lake-view hotel|Daily breakfast and dinner|All monument entry tickets|Elephant/Jeep ride at Amber Fort|Lake Pichola boat ride|Rajasthani folk dinner|Light and sound show|All transfers|Travel insurance',
 'Lunch|Personal shopping|Camera fees at monuments|Tips|Optional camel safari',
 'Day 1: Arrival at Jaipur Airport, Check-in at heritage hotel, Evening visit to Birla Mandir and Chokhi Dhani (Rajasthani village dinner)|Day 2: Full-day Jaipur - Amber Fort (elephant ride), Jal Mahal (photo stop), Nahargarh Fort, Hawa Mahal|Day 3: Jaipur City Palace, Jantar Mantar, Albert Hall Museum, Johari Bazaar shopping, Evening light & sound show at Amber Fort|Day 4: Drive to Udaipur via Chittorgarh Fort, Rana Kumbha Palace, Vijay Stambh, Arrive Udaipur evening|Day 5: Udaipur City Palace, Jagdish Temple, Saheliyon Ki Bari, Fateh Sagar Lake, Evening Lake Pichola boat ride and sunset|Day 6: Morning at Sajjangarh (Monsoon Palace), Last shopping at Hathi Pol Bazaar, Airport transfer, Departure',
 'Free cancellation up to 14 days before travel. 50% refund for 7-13 days. No refund within 6 days.',
 'DOMESTIC');

-- -----------------------------------------------------------
-- DEMO USER
-- Password: "demo123" (hashed with SHA-256 + salt)
-- Salt: a1b2c3d4e5f6a7b8
-- SHA-256("a1b2c3d4e5f6a7b8demo123") = pre-computed hash below
-- -----------------------------------------------------------
-- NOTE: The application's PasswordUtil generates the hash.
-- For the demo user, we insert a known salt and hash.
-- The hash is SHA-256 of "a1b2c3d4e5f6a7b8" + "demo123"
-- You can regenerate this by running: PasswordUtil.hashPassword("demo123", "a1b2c3d4e5f6a7b8")

INSERT INTO users (id, name, email, password, salt, phone, address, city, country, member_since) VALUES
(1, 'Demo User', 'demo@travel.com',
 'ba21f3636e23c2ce7d92185f38753b8b348b5dedc497fc3f1d522674d7aee0bf',
 'a1b2c3d4e5f6a7b8',
 '9876543210', '123 Demo Street, MG Road', 'Mumbai', 'India',
 '2026-01-15');

-- ============================================================
-- END OF SCHEMA
-- ============================================================

-- To verify, run:
-- SELECT COUNT(*) AS total_destinations FROM destinations;  -- Should be 12
-- SELECT COUNT(*) AS total_hotels FROM hotels;              -- Should be 12
-- SELECT COUNT(*) AS total_packages FROM packages;          -- Should be 12
-- SELECT COUNT(*) AS total_users FROM users;                -- Should be 1 (demo user)
