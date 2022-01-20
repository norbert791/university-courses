DELIMITER $$
CREATE PROCEDURE REGISTER(
email VARCHAR(320),
password VARCHAR(50),
nickname VARCHAR(30))
    BEGIN
        SET AUTOCOMMIT = 0;
        START TRANSACTION;
        CREATE USER IF NOT EXISTS nickname;
        IDENTIFIED BY PASSWORD password
        COMMIT ;
    END $$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE ReadBoard()
    BEGIN
        SELECT id, name, timestamp FROM board;
    END $$
DELIMITER ;

DELIMITER $$

CREATE PROCEDURE readPost(BoardId INTEGER)
    BEGIN
        SELECT posts.user_id, posts.id, profiles.nickname, posts.title, posts.title, posts.content FROM posts
        INNER JOIN profiles ON posts.user_id = profiles.id WHERE posts.board_id = BoardId;
    END $$
DELIMITER ;

DELIMITER $$

CREATE PROCEDURE readComment(PostId INTEGER)
    BEGIN
        SELECT comments.user_id, profiles.nickname, comments.content, comments.timestamp
        FROM comments INNER JOIN profiles ON comments.user_id = profiles.id WHERE comments.post_id = PostId AND comments.status = 'open' ;
    END $$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE readProfile(profileId INTEGER)
    BEGIN
       SELECT birth_date, name, last_name, nickname, description FROM profiles WHERE profileId = id;
    END $$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE createPost(userTitle VARCHAR (50), userContent VARCHAR(500), boardId INT )
    BEGIN
        SET AUTOCOMMIT = 0;
        START TRANSACTION;
            INSERT INTO posts VALUE (
                @user_id,
                boardId,
                userTitle,
                userContent,
                CURRENT_TIMESTAMP,
                'open'
                );
        COMMIT;
    END $$
DELIMITER ;

DELIMITER $$
CREATE PROCEDURE createComment(userContent VARCHAR(500), postId INT )
    BEGIN
        SET AUTOCOMMIT = 0;
        START TRANSACTION;
            INSERT INTO comments VALUE (
                @user_id,
                postId,
                userContent,
                CURRENT_TIMESTAMP,
                'open'
                );
        COMMIT;
    END $$

