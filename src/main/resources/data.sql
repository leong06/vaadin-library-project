-- Insert Categories
INSERT INTO category (name, description) VALUES
('Fiction', 'Literary works of fiction including novels and short stories'),
('Science Fiction', 'Speculative fiction with futuristic or scientific themes'),
('Mystery', 'Crime and detective fiction'),
('Fantasy', 'Magical and mythical fiction'),
('Non-Fiction', 'Factual books and documentaries'),
('Biography', 'Life stories of real people'),
('Science', 'Scientific literature and research'),
('History', 'Historical accounts and analyses');

-- Insert Authors
INSERT INTO author (name, biography) VALUES
('George Orwell', 'English novelist and essayist, known for his works on social injustice and totalitarianism'),
('J.K. Rowling', 'British author best known for the Harry Potter fantasy series'),
('Agatha Christie', 'English writer known for detective novels featuring Hercule Poirot and Miss Marple'),
('Isaac Asimov', 'American writer and professor of biochemistry, prolific science fiction author'),
('J.R.R. Tolkien', 'English writer and philologist, author of The Hobbit and The Lord of the Rings'),
('Stephen King', 'American author of horror, supernatural fiction, suspense, and fantasy novels'),
('Arthur Conan Doyle', 'British writer best known for his detective fiction featuring Sherlock Holmes'),
('Frank Herbert', 'American science fiction author best known for the novel Dune'),
('C.S. Lewis', 'British writer and theologian, known for The Chronicles of Narnia'),
('Neil Gaiman', 'English author of short fiction, novels, comic books, and films');

-- Insert Members
INSERT INTO member (name, email, membership_date) VALUES
('John Smith', 'john.smith@example.com', '2024-01-15'),
('Emma Johnson', 'emma.johnson@example.com', '2024-02-20'),
('Michael Brown', 'michael.brown@example.com', '2024-03-10'),
('Sarah Davis', 'sarah.davis@example.com', '2024-04-05'),
('David Wilson', 'david.wilson@example.com', '2024-05-12'),
('Lisa Anderson', 'lisa.anderson@example.com', '2024-06-18'),
('James Taylor', 'james.taylor@example.com', '2024-07-22'),
('Mary Martinez', 'mary.martinez@example.com', '2024-08-30');

-- Insert Books
INSERT INTO book (title, isbn, publish_year, total_copies, category_id) VALUES
('1984', '978-0451524935', 1949, 5, 1),
('Animal Farm', '978-0451526342', 1945, 3, 1),
('Harry Potter and the Philosopher''s Stone', '978-0439708180', 1997, 10, 4),
('Harry Potter and the Chamber of Secrets', '978-0439064873', 1998, 8, 4),
('Murder on the Orient Express', '978-0062693662', 1934, 4, 3),
('The ABC Murders', '978-0062879592', 1936, 3, 3),
('Foundation', '978-0553293357', 1951, 5, 2),
('I, Robot', '978-0553382563', 1950, 4, 2),
('The Hobbit', '978-0547928227', 1937, 6, 4),
('The Lord of the Rings', '978-0544003415', 1954, 7, 4),
('The Shining', '978-0307743657', 1977, 5, 1),
('It', '978-1501142970', 1986, 4, 1),
('A Study in Scarlet', '978-1505355567', 1887, 3, 3),
('The Hound of the Baskervilles', '978-0486282145', 1902, 4, 3),
('Dune', '978-0441172719', 1965, 6, 2),
('The Chronicles of Narnia', '978-0066238500', 1950, 5, 4),
('American Gods', '978-0062572233', 2001, 3, 4),
('Good Omens', '978-0060853983', 1990, 4, 4);

-- Link Books to Authors (Many-to-Many relationship)
INSERT INTO book_author (book_id, author_id) VALUES
(1, 1),   -- 1984 by George Orwell
(2, 1),   -- Animal Farm by George Orwell
(3, 2),   -- Harry Potter 1 by J.K. Rowling
(4, 2),   -- Harry Potter 2 by J.K. Rowling
(5, 3),   -- Murder on the Orient Express by Agatha Christie
(6, 3),   -- The ABC Murders by Agatha Christie
(7, 4),   -- Foundation by Isaac Asimov
(8, 4),   -- I, Robot by Isaac Asimov
(9, 5),   -- The Hobbit by J.R.R. Tolkien
(10, 5),  -- The Lord of the Rings by J.R.R. Tolkien
(11, 6),  -- The Shining by Stephen King
(12, 6),  -- It by Stephen King
(13, 7),  -- A Study in Scarlet by Arthur Conan Doyle
(14, 7),  -- The Hound of the Baskervilles by Arthur Conan Doyle
(15, 8),  -- Dune by Frank Herbert
(16, 9),  -- The Chronicles of Narnia by C.S. Lewis
(17, 10), -- American Gods by Neil Gaiman
(18, 10); -- Good Omens by Neil Gaiman

-- Insert some Borrowings (some active, some returned, some overdue)
INSERT INTO borrowing (book_id, member_id, borrow_date, due_date, return_date, status) VALUES
-- Active borrowings
(1, 1, '2024-11-01', '2024-11-29', NULL, 'ACTIVE'),
(3, 2, '2024-11-10', '2024-12-08', NULL, 'ACTIVE'),
(7, 3, '2024-11-15', '2024-12-13', NULL, 'ACTIVE'),
(15, 4, '2024-11-20', '2024-12-18', NULL, 'ACTIVE'),

-- Overdue borrowings (due date in the past, not returned)
(5, 5, '2024-10-01', '2024-10-29', NULL, 'ACTIVE'),
(9, 6, '2024-10-15', '2024-11-12', NULL, 'ACTIVE'),

-- Returned borrowings
(11, 7, '2024-09-01', '2024-09-29', '2024-09-25', 'RETURNED'),
(13, 8, '2024-09-10', '2024-10-08', '2024-10-05', 'RETURNED'),
(2, 1, '2024-08-01', '2024-08-29', '2024-08-28', 'RETURNED'),
(4, 2, '2024-08-15', '2024-09-12', '2024-09-10', 'RETURNED');
