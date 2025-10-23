-- === POSTS ===
INSERT INTO posts (title, text, tags, comment_count, likes_count, picture_url)
VALUES
    ('First Post', 'This is the first post', ARRAY['spring', 'java'], 2, 10, 'https://example.com/pic1.jpg'),
    ('Second Post', 'This is the second post', ARRAY['kubernetes', 'devops'], 1, 5, 'https://example.com/pic2.jpg'),
    ('Third Post', 'This is the third post', ARRAY['postgres', 'database'], 0, 0, NULL);

-- === COMMENTS ===
INSERT INTO comments (post_id, text)
VALUES
    (1, 'Nice article!'),
    (1, 'Very helpful, thanks!'),
    (2, 'Interesting read.');
