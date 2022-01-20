CREATE TABLE IF NOT EXISTS users(
    id INT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(320) NOT NULL UNIQUE ,
    password VARCHAR(40) NOT NULL,
    timestamp DATETIME NOT NULL ,
    user_type ENUM('normal', 'administrator'),
    status ENUM('active', 'banned')
);

CREATE TABLE IF NOT EXISTS board(
    id INT PRIMARY KEY AUTO_INCREMENT,
    admin_id INT NOT NULL REFERENCES users(id),
    name VARCHAR(50) NOT NULL UNIQUE ,
    timestamp DATETIME
);

CREATE TABLE IF NOT EXISTS posts(
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL REFERENCES users(id),
    board_id INT NOT NULL REFERENCES board(id),
    title VARCHAR(50) NOT NULL ,
    content VARCHAR(500) NOT NULL ,
    timestamp DATETIME NOT NULL ,
    status ENUM('open', 'closed', 'deleted') NOT NULL
);

CREATE TABLE IF NOT EXISTS comments(
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL REFERENCES users(id),
    post_id INT NOT NULL REFERENCES posts(id) ,
    content VARCHAR(500),
    timestamp DATETIME,
    status ENUM('open', 'deleted')
);

CREATE TABLE IF NOT EXISTS profiles(
    id INT PRIMARY KEY REFERENCES users(id),
    birth_date DATE,
    name VARCHAR(30),
    last_name VARCHAR(30),
    nickname VARCHAR(30) NOT NULL UNIQUE ,
    description VARCHAR(100)
)