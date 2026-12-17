-- Upgrade a 1.x database to 1.7.0 (keeps your data). The avatar uses the existing user.pic column.
USE cakeshop;

-- 1.7.0: favourites (the heart on cake cards)
CREATE TABLE favourite (
    user_id     INT      NOT NULL,
    cake_id     INT      NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, cake_id),
    FOREIGN KEY (user_id) REFERENCES `user`(user_id),
    FOREIGN KEY (cake_id) REFERENCES cake(cake_id)
) ENGINE=InnoDB;
