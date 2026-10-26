ALTER TABLE user_profile ADD COLUMN birth_date DATE;
ALTER TABLE user_profile ADD COLUMN player_id VARCHAR(100);

UPDATE user_profile SET first_name='Mario', last_name='Rossi', birth_date=DATE '1995-04-10' WHERE username='mario92';
UPDATE user_profile SET first_name='Luigi', last_name='Verdi', birth_date=DATE '1997-08-22' WHERE username='luigT';
UPDATE user_profile SET first_name='Anna', last_name='Bianchi', birth_date=DATE '1999-01-15' WHERE username='anna_x';
