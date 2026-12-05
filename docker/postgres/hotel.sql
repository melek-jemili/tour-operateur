WITH nouveaux AS MATERIALIZED (
    SELECT nextval('hotel_id_seq') AS hotel_id, v.chambre, v.capacity, v.nombreChambres
    FROM (VALUES
        ('SIMPLE', 1, 20),
        ('DOUBLE', 2, 35),
        ('SUITE',  4, 5),
        ('SIMPLE', 1, 12),
        ('DOUBLE', 2, 48),
        ('SUITE',  3, 8),
        ('SIMPLE', 1, 30),
        ('DOUBLE', 2, 22),
        ('SUITE',  4, 10),
        ('DOUBLE', 3, 16),
        ('SIMPLE', 1, 15),
        ('SUITE',  6, 3),
        ('DOUBLE', 2, 40),
        ('SIMPLE', 1, 25),
        ('SUITE',  4, 7)
    ) AS v(chambre, capacity, nombreChambres)
)
INSERT INTO hotel_db (hotel_id, reference, chambre, capacity, nombreChambres)
SELECT hotel_id, 'HOTEL-' || hotel_id, chambre, capacity, nombreChambres
FROM nouveaux;